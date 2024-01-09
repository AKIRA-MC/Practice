package fr.akiramc.practice.party;

import fr.akiramc.practice.profile.PracticeProfile;
import org.bukkit.entity.Player;

import java.util.UUID;

public interface PartyMember {
    Party getParty();

    UUID getUniqueId();

    String getName();

    boolean isLeader();

    Player getPlayer();

    PracticeProfile getProfile();
}
