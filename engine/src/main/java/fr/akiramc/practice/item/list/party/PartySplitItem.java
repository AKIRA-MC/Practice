package fr.akiramc.practice.item.list.party;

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
public class PartySplitItem implements Item {
    private final PracticeEngine practiceEngine;

    @Override
    public Material getMaterial() {
        return Material.GOLD_AXE;
    }

    @Override
    public String getName() {
        return "§e§lParty Split";
    }

    @Override
    public void onClick(PracticeProfile profile, Player player) {

    }

    @Override
    public int getSlot(PracticeProfile profile, Player player) {
        return 2;
    }

    @Override
    public Collection<ItemState> getStates() {
        return List.of(ItemState.PARTY);
    }
}
