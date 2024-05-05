package fr.akiramc.practice.match.recalculation;

import com.mongodb.client.model.Filters;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.match.EngineMatch;
import fr.akiramc.practice.match.EngineMatchHandler;
import fr.akiramc.practice.match.MatchHandler;
import fr.akiramc.practice.match.MatchPlayer;
import fr.akiramc.practice.profile.EngineProfileHandler;
import fr.akiramc.practice.profile.data.EngineProfileData;
import fr.akiramc.practice.profile.data.ProfileData;
import fr.akiramc.practice.profile.data.statistics.RankedStatisticData;
import fr.akiramc.practice.season.Season;
import fr.akiramc.shared.mongo.MongoCollection;
import lombok.SneakyThrows;
import org.bukkit.Bukkit;

import java.util.Collection;
import java.util.UUID;

public class EloRecalculation {
    private final PracticeEngine practiceEngine;

    public EloRecalculation(PracticeEngine practiceEngine) {
        this.practiceEngine = practiceEngine;
    }

    public void start() {
        MatchHandler matchHandler = practiceEngine.getMatchHandler();

        matchHandler.setEloRecalculation(true);
        Bukkit.getOnlinePlayers().forEach(player -> player.kickPlayer("Elo recalculation in progress..."));

        Bukkit.getScheduler().runTaskLater(practiceEngine, this::startFindingProfiles, 10 * 20L);
    }

    private void startFindingProfiles() {
        EngineMatchHandler matchHandler = practiceEngine.getMatchHandler();
        EngineProfileHandler profileHandler = practiceEngine.getProfileHandler();

        MongoCollection profileCollection = profileHandler.getProfileDataCollection();
        MongoCollection matchCollection = matchHandler.getMatchCollection();

        profileCollection.find(EngineProfileData.class, Filters.eq("statsReset", true)).subscribe(profile -> {
            Collection<String> matches = profile.getPlayedMatches().stream().map(UUID::toString).toList();

            profile.getRankedStatistics().forEach((kit, statistics) -> {
                statistics.setElo(1400);
                statistics.setDownRankMatch(false);
                statistics.setUpRankMatch(false);
                statistics.setWinStreak(0);
            });
            profileHandler.saveProfileData(profile);
            System.out.println("Resetting stats (temp) for " + profile.getName() + " (" + profile.getUniqueId() + ")");

            matchCollection.find(EngineMatch.class, Filters.in("_id", matches)).subscribe(match -> {
                if (!isFromSeason(match) || match.getWinningTeam().getMatchPlayers().size() != 1 ||
                        match.getLosingTeam().getMatchPlayers().size() != 1 || !match.isRanked()) {
                    return;
                }

                UUID winnerId = match.getWinningTeam().getMatchPlayers().get(0).getUniqueId();

                match.setNullified(true);
                match.setRefundLoser(winnerId.equals(profile.getUniqueId()));
                System.out.println("Nullifying match " + match.getUniqueId());
                matchHandler.saveMatch(match);
            });
        }, Throwable::printStackTrace, this::nullifyMatches);

    }

    @SneakyThrows
    private void nullifyMatches() {
        Thread.sleep(5000L);

        EngineMatchHandler matchHandler = practiceEngine.getMatchHandler();

        MongoCollection matchCollection = matchHandler.getMatchCollection();
        matchCollection.find(EngineMatch.class, Filters.eq("nullified", true)).subscribe(
                this::nullifyMatch,
                Throwable::printStackTrace,
                () -> {
                    resetEloForPlayers();

                    Bukkit.getScheduler().runTaskLater(practiceEngine, () -> {
                        System.out.println("Elo recalculation finished.");
                        Bukkit.getScheduler().runTaskLater(practiceEngine, () -> Bukkit.getServer().shutdown(), 15 * 20L);
                    }, 3 * 20);
                }
        );
    }

    private void resetEloForPlayers() {
        EngineProfileHandler profileHandler = practiceEngine.getProfileHandler();

        MongoCollection profileCollection = profileHandler.getProfileDataCollection();

        profileCollection.find(EngineProfileData.class, Filters.eq("statsReset", true)).subscribe(profile -> {
            profile.getRankedStatistics().forEach((kit, statistics) -> {
                statistics.setElo(1400);
                statistics.setDownRankMatch(false);
                statistics.setUpRankMatch(false);
                statistics.setWinStreak(0);
            });
            profile.setGlobalElo(1400);
            profile.setStatsReset(false);
            profileHandler.saveProfileData(profile);
            System.out.println("Resetting stats for " + profile.getName() + " (" + profile.getUniqueId() + ")");
        });
    }

    private void nullifyMatch(EngineMatch match) {
        if (match.getEloChanges() <= 0 || !isFromSeason(match) || match.getWinningTeam().getMatchPlayers().size() != 1 ||
                match.getLosingTeam().getMatchPlayers().size() != 1 || !match.isRanked()) {
            return;
        }

        EngineMatchHandler matchHandler = practiceEngine.getMatchHandler();
        EngineProfileHandler profileHandler = practiceEngine.getProfileHandler();

        MatchPlayer winner = match.getWinningTeam().getMatchPlayers().get(0);
        MatchPlayer loser = match.getLosingTeam().getMatchPlayers().get(0);

        ProfileData winnerData = profileHandler.loadProfileData(winner.getUniqueId());
        ProfileData loserData = profileHandler.loadProfileData(loser.getUniqueId());

        int loserElo = match.getLoserElo();
        int winnerCurrentElo = winnerData.getElo(match.getKit());

        int newEloChanges = matchHandler.getEloChanges(winnerCurrentElo, loserElo);

        RankedStatisticData loserStats = loserData.getStatistics(match.getKit());
        RankedStatisticData winnerStats = loserData.getStatistics(match.getKit());

        if (loserStats.getMatches() > 0) {
            loserStats.setMatches(loserStats.getMatches() - 1);
        }
        if (winnerStats.getMatches() > 0) {
            winnerStats.setMatches(winnerStats.getMatches() - 1);
        }
        if (winnerStats.getWins() > 0) {
            winnerStats.setWins(winnerStats.getWins() - 1);
        }

        if (match.isRefundLoser()) {
            loserData.onWin(match, newEloChanges, true);
        } else {
            loserData.onLose(match, newEloChanges, true);
        }
        winnerData.onLose(match, match.getEloChanges(), true);
        profileHandler.saveProfileData(winnerData);
        profileHandler.saveProfileData(loserData);

        match.setEloChanges(0);
        matchHandler.saveMatch(match);

        System.out.println("Nullified match " + match.getUniqueId());
    }

    private boolean isFromSeason(EngineMatch match) {
        Season currentSeason = practiceEngine.getSeasonHandler().getCurrentSeason();
        long startDate = currentSeason.getStartDate();
        long endDate = currentSeason.getEndDate();
        long matchTime = match.getStartTime();

        return matchTime >= startDate && matchTime <= endDate;
    }
}
