package fr.akiramc.practice.match.recalculation;

import com.mongodb.client.model.Filters;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.match.EngineMatch;
import fr.akiramc.practice.match.EngineMatchHandler;
import fr.akiramc.practice.match.MatchHandler;
import fr.akiramc.practice.profile.EngineProfileHandler;
import fr.akiramc.practice.profile.data.EngineProfileData;
import fr.akiramc.practice.profile.data.ProfileData;
import fr.akiramc.shared.mongo.MongoCollection;
import fr.akiramc.shared.profile.practice.PracticeSeason;
import fr.akiramc.shared.profile.practice.statistics.WrapperPracticeStatisticData;
import org.bukkit.Bukkit;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

public class EloRecalculation {
    private final PracticeEngine practiceEngine;

    public EloRecalculation(PracticeEngine practiceEngine) {
        this.practiceEngine = practiceEngine;
    }

    public void start() {
        MatchHandler matchHandler = practiceEngine.getMatchHandler();

        matchHandler.setEloRecalculation(true);
        Bukkit.getOnlinePlayers().forEach(player -> {
            ProfileData profile = practiceEngine.getProfileHandler().getProfileData(player.getUniqueId());
            if (profile != null) {
                practiceEngine.getProfileHandler().savePersistentProfileDataSync(profile);
            }

            Bukkit.getScheduler().runTask(practiceEngine, () -> player.kickPlayer("Elo recalculation in progress..."));
        });

        practiceEngine.getExecutorService().schedule(() -> {
            try {
                List<Long> performedResets = new ArrayList<>();

                long startTime = System.currentTimeMillis();
                System.out.println("Elo recalculation started...");
                this.startFindingProfiles();
                System.out.println("Finished finding profiles in " + (System.currentTimeMillis() - startTime) + "ms");
                this.resetEveryProfileElo();
                System.out.println("Finished resetting every profile elo in " + (System.currentTimeMillis() - startTime) + "ms");
                this.calculateAllMatchesElo(performedResets);
                System.out.println("Finished calculating all matches elo in " + (System.currentTimeMillis() - startTime) + "ms");
                this.performLeftStatsResets(performedResets);
                System.out.println("Putting every username correctly in the database...");

                Bukkit.getScheduler().runTaskLater(practiceEngine, Bukkit::shutdown, 5 * 20L);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }, 5, TimeUnit.SECONDS);
    }

    private void performLeftStatsResets(List<Long> performedResets) {
        EngineProfileHandler profileHandler = practiceEngine.getProfileHandler();

        MongoCollection profileCollection = profileHandler.getProfileDataCollection();
        List<EngineProfileData> profiles = profileCollection.findAll(EngineProfileData.class).collectList().block();
        if (profiles == null) {
            return;
        }

        for (EngineProfileData profile : profiles) {
            List<Long> resets = profile.getStatsResets().stream().filter(time -> !performedResets.contains(time)).toList();
            if (!resets.isEmpty()) {
                profile.resetStats();
                System.out.println("Forgot to reset stats for " + profile.getName() + " (" + profile.getUniqueId() + ")");
                profileHandler.savePersistentProfileDataSync(profile);
            }
        }
    }

    private void calculateAllMatchesElo(List<Long> performedResets) {
        EngineMatchHandler matchHandler = practiceEngine.getMatchHandler();
        EngineProfileHandler profileHandler = practiceEngine.getProfileHandler();

        MongoCollection profileCollection = profileHandler.getProfileDataCollection();
        MongoCollection matchCollection = matchHandler.getMatchCollection();

        List<EngineMatch> matches = matchCollection.find(EngineMatch.class, Filters.eq("ranked", true))
                .sort(Comparator.comparingInt(EngineMatch::getStartTimer)).collectList().block();
        if (matches == null) {
            return;
        }

        for (EngineMatch match : matches) {
            if (!isFromSeason(match) || match.getWinningTeam().getMatchPlayers().size() != 1 ||
                    match.getLosingTeam().getMatchPlayers().size() != 1) {
                continue;
            }

            if (match.isNullified()) {
                match.setEloChanges(0);
                matchHandler.forceSaveMatchSync(match);
                continue;
            }

            UUID winner = match.getWinningTeam().getMatchPlayers().get(0).getUniqueId();
            UUID loser = match.getLosingTeam().getMatchPlayers().get(0).getUniqueId();

            EngineProfileData winnerProfile = profileCollection.findOne(EngineProfileData.class, Filters.eq("_id", winner.toString())).block();
            EngineProfileData loserProfile = profileCollection.findOne(EngineProfileData.class, Filters.eq("_id", loser.toString())).block();
            if (winnerProfile == null || loserProfile == null) {
                continue;
            }

            List<Long> winnerResets = winnerProfile.getStatsResets().stream().filter(time -> !performedResets.contains(time)).toList();
            if (!winnerResets.isEmpty() && winnerResets.get(0) < match.getStartTime()) {
                winnerProfile.resetStats();
                performedResets.add(winnerResets.get(0));
            }

            List<Long> loserResets = loserProfile.getStatsResets().stream().filter(time -> !performedResets.contains(time)).toList();
            if (!loserResets.isEmpty() && loserResets.get(0) < match.getStartTime()) {
                loserProfile.resetStats();
                performedResets.add(loserResets.get(0));
            }

            WrapperPracticeStatisticData winnerStats = winnerProfile.getRankedStatistics().getOrDefault(match.getKit().getName(), new WrapperPracticeStatisticData());
            WrapperPracticeStatisticData loserStats = loserProfile.getRankedStatistics().getOrDefault(match.getKit().getName(), new WrapperPracticeStatisticData());

            int winnerElo = winnerStats.getElo();
            int loserElo = loserStats.getElo();
            int eloChanges = matchHandler.getEloChanges(winnerElo, loserElo);

            match.setEloChanges(eloChanges);
            winnerProfile.onWin(match, eloChanges);
            loserProfile.onLose(match, eloChanges);

            profileHandler.savePersistentProfileDataSync(winnerProfile);
            profileHandler.savePersistentProfileDataSync(loserProfile);
            matchHandler.forceSaveMatchSync(match);
        }
    }

    private void resetEveryProfileElo() {
        EngineProfileHandler profileHandler = practiceEngine.getProfileHandler();

        MongoCollection profileCollection = profileHandler.getProfileDataCollection();
        List<EngineProfileData> profiles = profileCollection.findAll(EngineProfileData.class).collectList().block();
        if (profiles == null) {
            return;
        }

        for (EngineProfileData profile : profiles) {
            profile.resetStats();
            profileHandler.savePersistentProfileDataSync(profile);
        }
    }

    private void startFindingProfiles() {
        EngineMatchHandler matchHandler = practiceEngine.getMatchHandler();
        EngineProfileHandler profileHandler = practiceEngine.getProfileHandler();

        MongoCollection profileCollection = profileHandler.getProfileDataCollection();
        MongoCollection matchCollection = matchHandler.getMatchCollection();

        List<EngineProfileData> profiles = profileCollection.find(EngineProfileData.class, Filters.or(
                Filters.eq("statsReset", true),
                Filters.eq("cancelStatsReset", true)
        )).collectList().block();
        if (profiles == null) {
            return;
        }

        for (EngineProfileData profile : profiles) {
            String uniqueId = profile.getUniqueId().toString();
            List<EngineMatch> matchList = matchCollection.find(EngineMatch.class, Filters.or(
                    Filters.elemMatch("teamA.matchPlayers", Filters.eq("uniqueId", uniqueId)),
                    Filters.elemMatch("teamB.matchPlayers", Filters.eq("uniqueId", uniqueId))
            )).collectList().block();
            if (matchList == null) {
                matchList = new ArrayList<>();
            }

            long latestReset = profile.getStatsResets().stream().max(Comparator.naturalOrder()).orElse(-1L);
            for (EngineMatch match : matchList) {
                if (!isFromSeason(match) || match.getWinningTeam().getMatchPlayers().size() != 1 ||
                        match.getLosingTeam().getMatchPlayers().size() != 1 || !match.isRanked()) {
                    continue;
                }

                if (profile.isStatsReset()) {
                    if (latestReset == -1L || match.getStartTime() > latestReset) {
                        if (!match.isNullified()) {
                            match.setNullified(true);
                            match.setNullifyPlayer(profile.getUniqueId());
                            matchHandler.forceSaveMatchSync(match);
                        }
                    }
                } else if (profile.isCancelStatsReset() && latestReset != -1L) {
                    long secondLatestReset = profile.getStatsResets().stream().filter(time -> time != latestReset)
                            .max(Comparator.naturalOrder()).orElse(-1L);
                    if (secondLatestReset == -1L || match.getStartTime() > secondLatestReset) {
                        if (match.isNullified() && match.getManualNullified() == null && (match.getNullifyPlayer() == null || match.getNullifyPlayer().equals(profile.getUniqueId()))) {
                            match.setNullified(false);
                            match.setNullifyPlayer(null);
                            matchHandler.forceSaveMatchSync(match);
                        }
                    }
                }
            }

            if (profile.isStatsReset()) {
                profile.getStatsResets().add(System.currentTimeMillis());
                profile.setStatsReset(false);
            } else if (profile.isCancelStatsReset()) {
                profile.getStatsResets().remove(latestReset);
                profile.setCancelStatsReset(false);
            }
            profileHandler.savePersistentProfileDataSync(profile);
        }
    }

    private boolean isFromSeason(EngineMatch match) {
        PracticeSeason currentSeason = practiceEngine.getSeasonHandler().getCurrentSeason();
        long startDate = currentSeason.getStartDate();
        long endDate = currentSeason.getEndDate();
        long matchTime = match.getStartTime();

        return matchTime >= startDate && matchTime <= endDate;
    }
}
