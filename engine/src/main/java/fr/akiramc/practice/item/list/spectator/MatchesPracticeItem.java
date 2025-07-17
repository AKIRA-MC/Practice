package fr.akiramc.practice.item.list.spectator;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.item.ItemState;
import fr.akiramc.practice.item.PracticeItem;
import fr.akiramc.practice.match.menu.SpectatorMenu;
import fr.akiramc.practice.profile.PracticeProfile;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.List;

@RequiredArgsConstructor
public class MatchesPracticeItem implements PracticeItem {
    private final PracticeEngine practiceEngine;

    @Override
    public Material getMaterial() {
        return Material.LEASH;
    }

    @Override
    public String getName(PracticeProfile profile, Player player) {
        return CC.translateOrDefault(player, "spectate_item_name", "§3§lSpectateur");
    }

    @Override
    public void onClick(PracticeProfile profile, Player player) {
        BukkitAPI.getMenuHandler().openMenu(player, new SpectatorMenu(practiceEngine));
    }

    @Override
    public int getSlot(PracticeProfile profile, Player player) {
        return profile.isSpectating() ? 4 : 5;
    }

    @Override
    public Collection<ItemState> getStates() {
        return List.of(ItemState.NORMAL, ItemState.SPEC);
    }
}
