package fr.akiramc.practice.match;

import java.util.Collection;
import java.util.List;

public interface MatchTeam {
    Match getMatch();

    String getName();

    List<MatchPlayer> getMatchPlayers();

    MatchPlayer getLeader();

    void addMatchPlayer(MatchPlayer matchPlayer);

    List<MatchPlayer> getAlivePlayers();

    void removeMatchPlayer(MatchPlayer player);
}
