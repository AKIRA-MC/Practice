package fr.akiramc.practice.party;

import org.bukkit.entity.Player;

import java.util.UUID;

public interface PartyMember {
    Party getParty();

    UUID getUniqueId();

    String getName();

    boolean isLeader();

    Player getPlayer();
}
