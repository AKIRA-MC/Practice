package fr.akiramc.practice.match;

import fr.akiramc.bukkit.util.SitUtil;
import fr.akiramc.practice.arena.EngineArena;
import fr.akiramc.practice.arena.EngineArenaPosition;
import fr.akiramc.practice.kit.EngineKit;
import fr.akiramc.practice.kit.Kit;
import fr.akiramc.practice.match.task.MatchTask;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.bukkit.entity.Player;

import java.util.*;

@Getter
@Setter
public class EngineMatch implements Match {
    private final EngineKit kit;
    private final EngineArena arena;
    private final EngineArenaPosition position;
    private EngineMatchTeam teamA;
    private EngineMatchTeam teamB;
    private final boolean ranked;
    private final boolean isFFA;

    private int startTimer = 5;
    private int duration = 0;
    private long startTime = System.currentTimeMillis();

    private final MatchTask matchTask = new MatchTask(this);
    private final List<MatchPlayer> matchPlayers = new ArrayList<>();

    public EngineMatch(EngineKit kit, EngineArena arena, EngineArenaPosition position, boolean ranked, boolean isFFA) {
        this.kit = kit;
        this.arena = arena;
        this.position = position;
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
        return this.startTimer == 0;
    }

    @Override
    public void start() {
        EngineMatchTeam teamA = getTeamA();
        EngineMatchTeam teamB = getTeamB();

        for (MatchPlayer matchPlayer : teamA.getMatchPlayers()) {
            Player player = matchPlayer.getPlayer();

            if (player != null) {
                SitUtil.sit(player, false);
            }
        }

        for (MatchPlayer matchPlayer : teamB.getMatchPlayers()) {
            Player player = matchPlayer.getPlayer();

            if (player != null) {
                SitUtil.sit(player, false);
            }
        }
    }

    public void createStartTask() {
        this.matchTask.start();
    }
}
