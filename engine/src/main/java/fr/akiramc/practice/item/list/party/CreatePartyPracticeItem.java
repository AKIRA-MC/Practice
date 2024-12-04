package fr.akiramc.practice.item.list.party;

import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.item.PracticeItem;
import fr.akiramc.practice.item.ItemState;
import fr.akiramc.practice.profile.PracticeProfile;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.List;

@RequiredArgsConstructor
public class CreatePartyPracticeItem implements PracticeItem {
    private final PracticeEngine practiceEngine;

    @Override
    public Material getMaterial() {
        return Material.NAME_TAG;
    }

    @Override
    public String getName(PracticeProfile profile, Player player) {
        return "§a§lCréer une Party";
    }

    @Override
    public void onClick(PracticeProfile profile, Player player) {
        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());
        if (practiceProfile.getParty() != null) {
            player.sendMessage(CC.prefix("§cVous êtes déjà dans une party.", CC.AKIRA_PREFIX));
            return;
        }

        practiceEngine.getPartyHandler().createParty(player);
    }

    @Override
    public int getSlot(PracticeProfile profile, Player player) {
        return 3;
    }

    @Override
    public Collection<ItemState> getStates() {
        return List.of(ItemState.NORMAL);
    }
}
