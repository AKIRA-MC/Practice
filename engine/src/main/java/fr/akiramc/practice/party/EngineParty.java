package fr.akiramc.practice.party;

import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.practice.profile.PracticeProfile;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.stream.Collectors;

@Getter
@Setter
@RequiredArgsConstructor
public class EngineParty implements Party {
    private final EnginePartyHandler partyHandler;

    private final Map<UUID, PartyMember> members = new HashMap<>();
    private final Map<UUID, Long> invites = new HashMap<>();

    private final int maxSize;

    private boolean opened = false;

    private long lastBroadcast = 0;

    @Override
    public Collection<PartyMember> getMembers() {
        return this.members.values();
    }

    @Override
    public void addPlayer(PartyMember member) {
        this.members.put(member.getUniqueId(), member);
    }

    @Override
    public void removePlayer(PartyMember member) {
        this.members.remove(member.getUniqueId());
    }

    @Override
    public PartyMember getPartyMember(UUID uuid) {
        return this.members.get(uuid);
    }

    @Override
    public PartyMember getLeader() {
        return this.members.values().stream().filter(PartyMember::isLeader).findFirst().orElse(null);
    }

    @Override
    public void refreshInvites() {
        this.invites.entrySet().removeIf(entry -> entry.getValue() + 30000 < System.currentTimeMillis());
    }

    @Override
    public List<PracticeProfile> getValidPlayers() {
        return this.members.values().stream().map(PartyMember::getProfile)
                .filter(practiceProfile -> practiceProfile.isInLobby() || practiceProfile.isSpectating())
                .collect(Collectors.toList());
    }

    @Override
    public Map<UUID, Long> getInvites() {
        return Map.copyOf(this.invites);
    }

    @Override
    public void addInvite(UUID uuid) {
        this.invites.put(uuid, System.currentTimeMillis());
    }

    @Override
    public void removeInvite(UUID uuid) {
        this.invites.remove(uuid);
    }

    @Override
    public void disband() {
        this.partyHandler.removeParty(this);

        this.playSound(Sound.ANVIL_LAND, 1f, 2f);
        this.sendTranslatedMessage(CC.AKIRA_PREFIX, "party_disbanded", "§cLa partie a été supprimée.");

        this.members.forEach((_, partyMember) -> {
            Player player = partyMember.getPlayer();
            PracticeProfile practiceProfile = player == null ? null : partyHandler.getPracticeEngine().getProfileHandler().getProfile(player);
            if (practiceProfile != null) {
                practiceProfile.setParty(null);
                if (practiceProfile.isInLobby()) {
                    player.closeInventory();
                    practiceProfile.refreshInventory();
                }
            }
        });
    }

    @Override
    public void sendMessage(String message) {
        this.members.values().forEach(partyMember -> {
            Player player = partyMember.getPlayer();
            if (player != null) {
                player.sendMessage(message);
            }
        });
    }

    /**
     * Sends a translated message to all party members
     * 
     * @param prefix The message prefix
     * @param translationKey The translation key
     * @param defaultMessage The default message
     * @param args Arguments to format into the message
     */
    public void sendTranslatedMessage(String prefix, String translationKey, String defaultMessage, String... args) {
        this.members.values().forEach(partyMember -> {
            Player player = partyMember.getPlayer();
            if (player != null) {
                player.sendMessage(CC.translateOrDefault(prefix, player, translationKey, defaultMessage, args));
            }
        });
    }

    @Override
    public void playSound(Sound sound, float volume, float pitch) {
        this.members.values().forEach(partyMember -> {
            Player player = partyMember.getPlayer();
            if (player != null) {
                player.playSound(player.getLocation(), sound, volume, pitch);
            }
        });
    }
}
