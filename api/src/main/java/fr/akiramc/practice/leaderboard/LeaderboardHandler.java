package fr.akiramc.practice.leaderboard;

import fr.akiramc.practice.kit.Kit;

import java.util.Collection;

public interface LeaderboardHandler {
    void updateLeaderboards();

    Collection<LeaderboardData> getGlobalLeaderboard();

    Collection<LeaderboardData> getKitLeaderboard(Kit kit);
}
