package fr.akiramc.practice.profile;

import com.google.common.collect.Lists;
import fr.akiramc.bukkit.player.BukkitPlayer;
import fr.akiramc.practice.duel.DuelRequest;
import fr.akiramc.practice.kit.Kit;
import fr.akiramc.practice.match.Match;
import fr.akiramc.practice.party.Party;
import fr.akiramc.practice.profile.data.statistics.EloRank;
import fr.akiramc.practice.profile.queue.ProfileQueue;
import fr.akiramc.shared.profile.Profile;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface PracticeProfile {
    UUID getUniqueId();

    String getName();

    Player getPlayer();

    BukkitPlayer getBukkitPlayer();

    void refreshInventory();

    Match getMatch();

    void setMatch(Match match);

    boolean isPlaying();

    Party getParty();

    void setParty(Party party);

    boolean isInParty();

    boolean hasDuelRequest(UUID uuid);

    DuelRequest getDuelRequest(UUID uuid);

    void removeDuelRequest(UUID uuid);

    void addDuelRequest(DuelRequest request);

    Match getSpectatingMatch();

    void setSpectatingMatch(Match match);

    boolean isSpectating();

    void teleportToSpawn();

    boolean isInLobby();

    String getDisplayName();

    Collection<ProfileQueue> getQueues();

    ProfileQueue getQueue(Kit kit);

    void addQueue(ProfileQueue queue);

    void removeQueue(ProfileQueue queue);

    void clearQueues();

    void createUpRankAnimation(EloRank eloRank, Player player);

    void showLeaderboard();

    List<Location> getClientSideBlocks();

    int getClicksPerSecond();

    int getPing();
}
