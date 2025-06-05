package fr.akiramc.practice.party;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.command.CommandHandler;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.party.command.PartyCommand;
import fr.akiramc.practice.profile.PracticeProfile;
import lombok.Getter;
import org.bukkit.Sound;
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
        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());

        int maxSize = practiceProfile.hasPrime(player) ? Integer.MAX_VALUE : practiceProfile.hasLite(player) ? 12 : 6;
        EngineParty party = new EngineParty(this, maxSize);
        party.addPlayer(new EnginePartyMember(player, party, true));

        practiceProfile.setParty(party);
        practiceProfile.refreshInventory();

        practiceProfile.clearQueues();
        this.addParty(party);

        player.playSound(player.getLocation(), Sound.ORB_PICKUP, 1f, 1f);
        player.sendMessage(CC.translateOrDefault(player, "party_create_header", "§f§m+-------§a§m-------§2§m--------------§a§m-------§f§m-------+"));
        player.sendMessage("");
        player.sendMessage(CC.translateOrDefault(player, "party_create_success", " §8» §a§lParty créée avec succès"));
        player.sendMessage("");
        player.sendMessage(CC.translateOrDefault(player, "party_create_help1", " §f[§a§l?§f] §fUtilise la commande §6/§eparty invite§f pour"));
        player.sendMessage(CC.translateOrDefault(player, "party_create_help2", "      §finviter tes §damis§f."));
        player.sendMessage("");
        player.sendMessage(CC.translateOrDefault(player, "party_create_footer", "§f§m+-------§a§m-------§2§m--------------§a§m-------§f§m-------+"));


        return party;
    }
}
