package fr.akiramc.practice.leaderboard;

import java.util.UUID;

public interface LeaderboardData {
    UUID getUniqueId();

    String getUsername();

    String getPrefix();

    int getElo();

    int getHighestElo();

    int getMatches();

    int getWins();

    int getWinStreak();

    int getHighestWinStreak();

    long getPlayedTime();
}
