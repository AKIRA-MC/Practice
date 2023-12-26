package fr.akiramc.practice.item.list;

import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.item.Item;
import fr.akiramc.practice.item.ItemState;
import fr.akiramc.practice.profile.PracticeProfile;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.List;

@RequiredArgsConstructor
public class CreatePartyItem implements Item {
    private final PracticeEngine practiceEngine;

    @Override
    public Material getMaterial() {
        return Material.FIREWORK;
    }

    @Override
    public String getName() {
        return "§a§lCréer une Party";
    }

    @Override
    public void onClick(PracticeProfile profile, Player player) {
        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());
        if (practiceProfile.getParty() != null) {
            player.sendMessage(CC.error("Vous êtes déjà dans une party."));
            return;
        }

        practiceEngine.getPartyHandler().createParty(player);
    }

    @Override
    public int getSlot(PracticeProfile profile, Player player) {
        return 4;
    }

    @Override
    public Collection<ItemState> getStates() {
        return List.of(ItemState.NORMAL);
    }
}
