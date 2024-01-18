package fr.akiramc.practice.profile.data.statistics;

public interface RankedStatisticData {
    int getElo();

    void setElo(int elo);

    int getHighestElo();

    void setHighestElo(int highestElo);

    int getWins();

    void setWins(int wins);

    int getMatches();

    void setMatches(int matches);

    long getWinStreak();

    void setWinStreak(long winStreak);

    long getHighestWinStreak();

    void setHighestWinStreak(long highestWinStreak);

    int getUpRankElo();

    void setUpRankElo(int upRankElo);

    int getDownRankElo();

    void setDownRankElo(int downRankElo);

    boolean isUpRankMatch();

    void setUpRankMatch(boolean upRankMatch);

    boolean isDownRankMatch();

    void setDownRankMatch(boolean downRankMatch);

    int getRanking();

    void setRanking(int place);
}
