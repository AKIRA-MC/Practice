package fr.akiramc.practice.match;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

@Getter
@Setter
public class EngineMatchTeam implements MatchTeam {
    private final EngineMatch match;
    private final String name;
    private final List<EngineMatchPlayer> matchPlayers;

    public EngineMatchTeam(EngineMatch match, String name, List<EngineMatchPlayer> matchPlayers) {
        this.match = match;
        this.name = name;
        this.matchPlayers = matchPlayers;
    }

    @Override
    public Collection<MatchPlayer> getMatchPlayers() {
        return Collections.unmodifiableCollection(matchPlayers);
    }
}
