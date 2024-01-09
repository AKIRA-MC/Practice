package fr.akiramc.practice.party;

import fr.akiramc.practice.profile.PracticeProfile;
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
        this.party = party;
        this.uniqueId = player.getUniqueId();
        this.name = player.getName();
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
