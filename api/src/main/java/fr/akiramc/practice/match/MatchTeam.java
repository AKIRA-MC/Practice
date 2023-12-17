package fr.akiramc.practice.match;

import java.util.Collection;

public interface MatchTeam {
    Match getMatch();

    String getName();

    Collection<MatchPlayer> getMatchPlayers();

    MatchPlayer getLeader();

    void addMatchPlayer(MatchPlayer matchPlayer);

    Collection<MatchPlayer> getAlivePlayers();
}
