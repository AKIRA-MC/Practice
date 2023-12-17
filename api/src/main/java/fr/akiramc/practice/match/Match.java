package fr.akiramc.practice.match;

import fr.akiramc.practice.arena.Arena;
import fr.akiramc.practice.arena.ArenaPosition;
import fr.akiramc.practice.kit.Kit;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface Match {
    Kit getKit();

    Arena getArena();

    ArenaPosition getPosition();

    int getDuration();

    void setDuration(int duration);

    long getStartTime();

    Collection<MatchPlayer> getMatchPlayers();

    MatchTeam getTeamA();

    void setTeamA(MatchTeam teamA);

    MatchTeam getTeamB();

    void setTeamB(MatchTeam teamB);

    boolean isRanked();

    boolean isFFA();

    boolean isStarted();

    void start();

    MatchPlayer getMatchPlayer(UUID uniqueId);

    void testEnd();

    boolean isFinished();

    void setFinished(boolean finished);

    void endMatch();
}
