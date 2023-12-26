package fr.akiramc.practice.party;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;

public interface Party {
    Collection<PartyMember> getMembers();

    void addPlayer(PartyMember member);

    void removePlayer(PartyMember member);

    PartyMember getPartyMember(UUID uuid);

    PartyMember getLeader();

    Map<UUID, Long> getInvites();

    void addInvite(UUID uuid);

    void removeInvite(UUID uuid);

    void disband();

    void sendMessage(String message);

    void refreshInvites();
}
