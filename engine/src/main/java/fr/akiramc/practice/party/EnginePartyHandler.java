package fr.akiramc.practice.party;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.command.CommandHandler;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.party.command.PartyCommand;
import fr.akiramc.practice.profile.PracticeProfile;
import lombok.Getter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

@Getter
public class EnginePartyHandler implements PartyHandler {
    private final PracticeEngine practiceEngine;

    public final List<Party> parties = new ArrayList<>();

    public EnginePartyHandler(PracticeEngine practiceEngine) {
        this.practiceEngine = practiceEngine;

        CommandHandler commandHandler = BukkitAPI.getCommandHandler();
        commandHandler.registerCommandWithSubCommands(new PartyCommand(practiceEngine, this));
    }

    @Override
    public Collection<Party> getParties() {
        return Collections.unmodifiableCollection(parties);
    }

    @Override
    public void addParty(Party party) {
        this.parties.add(party);
    }

    @Override
    public void removeParty(Party party) {
        this.parties.remove(party);
    }

    @Override
    public Party createParty(Player player) {
        EngineParty party = new EngineParty(this);
        party.addPlayer(new EnginePartyMember(player, party, true));

        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());
        practiceProfile.setParty(party);
        practiceProfile.refreshInventory();

        practiceProfile.clearQueues();
        this.addParty(party);

        player.sendMessage(CC.prefix("Vous venez de §acréer§f une §dparty§f.", CC.AKIRA_PREFIX));

        return party;
    }
}
