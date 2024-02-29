package fr.akiramc.practice.leaderboard;

import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.kit.Kit;
import fr.akiramc.practice.profile.EngineProfileHandler;
import fr.akiramc.practice.profile.elo.EloRanking;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;

import java.util.*;
import java.util.concurrent.TimeUnit;

public class EngineLeaderboardHandler implements LeaderboardHandler {
    private final PracticeEngine practiceEngine;

    private final List<EngineLeaderboardData> globalLeaderboard = new ArrayList<>();
    private final Map<Kit, List<EngineLeaderboardData>> kitLeaderboards = new HashMap<>();

    public EngineLeaderboardHandler(PracticeEngine practiceEngine) {
        this.practiceEngine = practiceEngine;

        API.getExecutorService().scheduleAtFixedRate(this::updateGlobalLeaderboard, 0, 25, TimeUnit.SECONDS);
    }

    @Override
    public void updateLeaderboards() {
        this.updateGlobalLeaderboard();
        this.updateKitLeaderboards();
    }

    private void updateGlobalLeaderboard() {
        EngineProfileHandler profileHandler = practiceEngine.getProfileHandler();

        for (int i = 1; i <= 100; i++) {
            EloRanking.RankingData rankingData = profileHandler.getGlobalRanking().getRankingData(i);
            if (rankingData == null) {
                break;
            }

            UUID uniqueId = rankingData.getUniqueId();
            Profile profile = API.getProfileHandler().loadProfile(uniqueId);
            if (profile == null) {
                continue;
            }

            String prefix = profile.getRanks().getActiveGrant().getRank().getPrefix().substring(0, 2);
            EngineLeaderboardData leaderboardData = new EngineLeaderboardData(uniqueId, profile.getName(), prefix, rankingData.getElo());
            this.globalLeaderboard.add(leaderboardData);
        }
    }

    private void updateKitLeaderboards() {
        EngineProfileHandler profileHandler = practiceEngine.getProfileHandler();

        for (Kit kit : practiceEngine.getSeasonHandler().getCurrentSeason().getKits()) {
            List<EngineLeaderboardData> leaderboardDataList = new ArrayList<>();
            for (int i = 1; i <= 100; i++) {
                EloRanking.RankingData rankingData = profileHandler.getEloRankings().get(kit).getRankingData(i);
                if (rankingData == null) {
                    break;
                }

                UUID uniqueId = rankingData.getUniqueId();
                Profile profile = API.getProfileHandler().loadProfile(uniqueId);
                if (profile == null) {
                    continue;
                }

                String prefix = profile.getRanks().getActiveGrant().getRank().getPrefix().substring(0, 2);
                EngineLeaderboardData leaderboardData = new EngineLeaderboardData(uniqueId, profile.getName(), prefix, rankingData.getElo());
                leaderboardDataList.add(leaderboardData);
            }
            this.kitLeaderboards.put(kit, leaderboardDataList);
        }
    }

    @Override
    public Collection<LeaderboardData> getGlobalLeaderboard() {
        return Collections.unmodifiableCollection(this.globalLeaderboard);
    }

    @Override
    public Collection<LeaderboardData> getKitLeaderboard(Kit kit) {
        return Collections.unmodifiableCollection(this.kitLeaderboards.get(kit));
    }
}
