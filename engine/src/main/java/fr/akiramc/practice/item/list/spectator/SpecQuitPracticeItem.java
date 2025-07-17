package fr.akiramc.practice.item.list.spectator;

import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.item.ItemState;
import fr.akiramc.practice.item.PracticeItem;
import fr.akiramc.practice.profile.PracticeProfile;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.List;

@RequiredArgsConstructor
public class SpecQuitPracticeItem implements PracticeItem {
    private final PracticeEngine practiceEngine;

    @Override
    public Material getMaterial() {
        return Material.INK_SACK;
    }

    @Override
    public int getData() {
        return 1;
    }

    @Override
    public String getName(PracticeProfile profile, Player player) {
        return CC.translateOrDefault(player, "spectate_item_name_quit", "§c§lQuitter");
    }

    @Override
    public void onClick(PracticeProfile profile, Player player) {
        if (profile.isSpectating()) {
            profile.getSpectatingMatch().removeSpectator(profile, false);
        }
    }

    @Override
    public int getSlot(PracticeProfile profile, Player player) {
        return 8;
    }

    @Override
    public Collection<ItemState> getStates() {
        return List.of(ItemState.SPEC, ItemState.REPLAY);
    }
}
