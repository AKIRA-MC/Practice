package fr.akiramc.practice.party;

import fr.akiramc.practice.profile.PracticeProfile;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.UUID;

@Getter
@Setter
public class EnginePartyMember implements PartyMember {
    private final EngineParty party;
    private final UUID uniqueId;
    private final String name;
    private boolean leader;

    public EnginePartyMember(Player player, EngineParty party, boolean leader) {
        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
        this.party = party;
        this.uniqueId = player.getUniqueId();
        this.name = profile.getDisplayName();
        this.leader = leader;
    }

    @Override
    public Player getPlayer() {
        return Bukkit.getPlayer(uniqueId);
    }

    @Override
    public PracticeProfile getProfile() {
        return party.getPartyHandler().getPracticeEngine().getProfileHandler().getProfile(uniqueId);
    }
}
