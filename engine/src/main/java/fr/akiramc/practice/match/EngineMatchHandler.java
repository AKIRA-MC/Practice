package fr.akiramc.practice.match;

import fr.akiramc.practice.PracticeEngine;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

public class EngineMatchHandler implements MatchHandler {
    private final PracticeEngine practiceEngine;

    private final List<EngineMatch> matches = new ArrayList<>();

    public EngineMatchHandler(PracticeEngine practiceEngine) {
        this.practiceEngine = practiceEngine;
    }

    @Override
    public Collection<Match> getMatches() {
        return Collections.unmodifiableCollection(matches);
    }

    @Override
    public void addMatch(Match match) {
        this.matches.add((EngineMatch) match);
    }

    @Override
    public void removeMatch(Match match) {
        this.matches.remove((EngineMatch) match);
    }
}
