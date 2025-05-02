package fr.akiramc.practice.profile.elo.function;

public interface EloFunction<T> {
    int getElo(T data);

    int getHighestElo(T data);

    int getMatches(T data);

    int getWins(T data);

    int getWinStreak(T data);

    int getHighestWinStreak(T data);

    long getPlayTime(T data);
}
