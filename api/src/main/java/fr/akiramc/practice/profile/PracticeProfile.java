package fr.akiramc.practice.profile;

import fr.akiramc.bukkit.player.BukkitPlayer;
import fr.akiramc.practice.duel.DuelRequest;
import fr.akiramc.practice.match.Match;
import fr.akiramc.practice.party.Party;
import fr.akiramc.practice.profile.data.ProfileData;
import org.bukkit.entity.Player;

import java.util.UUID;

public interface PracticeProfile {
    UUID getUniqueId();

    String getName();

    Player getPlayer();

    BukkitPlayer getBukkitPlayer();

    ProfileData getData();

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
}
