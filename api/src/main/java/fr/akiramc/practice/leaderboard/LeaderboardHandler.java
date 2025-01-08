package fr.akiramc.practice.leaderboard;

import fr.akiramc.practice.kit.Kit;

import java.util.Collection;
import java.util.List;

public interface LeaderboardHandler {
    void updateLeaderboards();

    List<LeaderboardData> getGlobalLeaderboard();

    List<LeaderboardData> getKitLeaderboard(Kit kit);
}
