package fr.akiramc.practice.match;

import fr.akiramc.practice.arena.EngineArena;
import fr.akiramc.practice.arena.EngineArenaPosition;
import fr.akiramc.practice.kit.EngineKit;
import fr.akiramc.practice.kit.Kit;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.util.*;

@Getter
@Setter
public class EngineMatch implements Match {
    private final EngineKit kit;
    private final EngineArena arena;
    private final EngineArenaPosition position;
    private final EngineMatchTeam teamA;
    private final EngineMatchTeam teamB;
    private final boolean ranked;
    private final boolean isFFA;

    private int duration = 0;
    private long startTime = System.currentTimeMillis();

    private final List<MatchPlayer> matchPlayers = new ArrayList<>();

    public EngineMatch(EngineKit kit, EngineArena arena, EngineArenaPosition position, EngineMatchTeam teamA,
                       EngineMatchTeam teamB, boolean ranked, boolean isFFA) {
        this.kit = kit;
        this.arena = arena;
        this.position = position;
        this.teamA = teamA;
        this.teamB = teamB;
        this.ranked = ranked;
        this.isFFA = isFFA;

        matchPlayers.addAll(teamA.getMatchPlayers());
        matchPlayers.addAll(teamB.getMatchPlayers());
    }

    @Override
    public Collection<MatchPlayer> getMatchPlayers() {
        return Collections.unmodifiableCollection(matchPlayers);
    }

    @Override
    public boolean isStarted() {
        return this.duration < 5;
    }

    @Override
    public void start() {

    }
}
