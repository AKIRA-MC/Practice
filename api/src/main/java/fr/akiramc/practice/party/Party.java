package fr.akiramc.practice.party;

import fr.akiramc.practice.profile.PracticeProfile;
import org.bukkit.Sound;

import java.util.Collection;
import java.util.List;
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
    
    /**
     * Sends a translated message to all party members
     * 
     * @param prefix The message prefix
     * @param translationKey The translation key
     * @param defaultMessage The default message
     * @param args Arguments to format into the message
     */
    default void sendTranslatedMessage(String prefix, String translationKey, String defaultMessage, Object... args) {
        // Implemented in EngineParty
    }

    void refreshInvites();

    List<PracticeProfile> getValidPlayers();

    void playSound(Sound sound, float volume, float pitch);

    int getMaxSize();
}
