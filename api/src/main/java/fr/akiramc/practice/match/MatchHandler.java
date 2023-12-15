package fr.akiramc.practice.match;

import org.bukkit.entity.Player;

import java.util.Collection;

public interface MatchHandler {
    Collection<Match> getMatches();

    void addMatch(Match match);

    void removeMatch(Match match);
}
