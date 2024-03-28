package fr.akiramc.practice.leaderboard;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

@Getter
@RequiredArgsConstructor
public class EngineLeaderboardData implements LeaderboardData {
    private final UUID uniqueId;
    private final String username;
    private final String prefix;
    private final int elo;
    private final int highestElo;
    private final int matches;
    private final int wins;
    private final int winStreak;
    private final int highestWinStreak;
    private final long playedTime;

    @Nullable
    private final String skinValue;
    @Nullable
    private final String skinSignature;
}
