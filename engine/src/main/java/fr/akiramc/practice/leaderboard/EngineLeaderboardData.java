package fr.akiramc.practice.leaderboard;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

@Getter
@RequiredArgsConstructor
public class EngineLeaderboardData implements LeaderboardData {
    private final UUID uniqueId;
    private final String username;
    private final String prefix;
    private final int elo;
}
