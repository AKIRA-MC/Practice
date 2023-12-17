package fr.akiramc.practice.match;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

@Getter
@Setter
public class EngineMatchTeam implements MatchTeam {
    private final EngineMatch match;
    private final String name;
    private final List<EngineMatchPlayer> matchPlayers;

    public EngineMatchTeam(EngineMatch match, String name) {
        this.match = match;
        this.name = name;
        this.matchPlayers = new ArrayList<>();
    }

    @Override
    public Collection<MatchPlayer> getMatchPlayers() {
        return Collections.unmodifiableCollection(matchPlayers);
    }

    @Override
    public MatchPlayer getLeader() {
        return this.matchPlayers.get(0);
    }

    @Override
    public void addMatchPlayer(MatchPlayer matchPlayer) {
        this.matchPlayers.add((EngineMatchPlayer) matchPlayer);
    }

    @Override
    public Collection<MatchPlayer> getAlivePlayers() {
        List<MatchPlayer> alivePlayers = new ArrayList<>();
        for (MatchPlayer matchPlayer : this.matchPlayers) {
            if (!matchPlayer.isDead()) {
                alivePlayers.add(matchPlayer);
            }
        }
        return alivePlayers;
    }
}
