package fr.akiramc.practice.party;

import org.bukkit.entity.Player;

import java.util.Collection;

public interface PartyHandler {
    Collection<Party> getParties();

    void addParty(Party party);

    void removeParty(Party party);

    Party createParty(Player player);
}
