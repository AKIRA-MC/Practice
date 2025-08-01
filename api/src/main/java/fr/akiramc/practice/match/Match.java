package fr.akiramc.practice.match;

import fr.akiramc.practice.arena.Arena;
import fr.akiramc.practice.arena.ArenaPosition;
import fr.akiramc.practice.kit.Kit;
import fr.akiramc.practice.profile.PracticeProfile;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.UUID;
import java.util.function.Function;

public interface Match {
    String getId();

    Kit getKit();

    Arena getArena();

    ArenaPosition getPosition();

    int getDuration();

    void setDuration(int duration);

    long getStartTime();

    Collection<MatchPlayer> getMatchPlayers();

    MatchTeam getTeamA();

    MatchPlayer getNextMatchPlayer(MatchPlayer matchPlayer);

    void setTeamA(MatchTeam teamA);

    MatchTeam getTeamB();

    void setTeamB(MatchTeam teamB);

    Collection<PracticeProfile> getSpectators();

    boolean isRanked();

    boolean isFFA();

    boolean isStarted();

    void start();

    MatchPlayer getMatchPlayer(UUID uniqueId);

    void testEnd();

    boolean isFinished();

    void setFinished(boolean finished);

    void endMatch();

    void broadcast(Function<Player, String> consumer);

    void broadcastComponent(Function<Player, TextComponent> consumer);

    MatchTeam getWinningTeam();

    MatchTeam getLosingTeam();

    void sendDeathMessage(MatchPlayer matchPlayer, Player player, Player killer);

    int getEloChanges();

    void addSpectator(PracticeProfile spectator);

    void removeSpectator(PracticeProfile spectator, boolean newMatch);

    boolean isProRankedMatch();

    MatchTeam getOtherTeam(PracticeProfile practiceProfile);
}
