package fr.akiramc.practice.item.list;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.item.ItemState;
import fr.akiramc.practice.item.PracticeItem;
import fr.akiramc.practice.profile.PracticeProfile;
import fr.akiramc.practice.server.navigation.ServerSelectorMenu;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.List;

@RequiredArgsConstructor
public class NavigationPracticeItem implements PracticeItem {
    private final PracticeEngine practiceEngine;

    @Override
    public Material getMaterial() {
        return Material.COMPASS;
    }

    @Override
    public String getName() {
        return "§6§lNavigation";
    }

    @Override
    public void onClick(PracticeProfile profile, Player player) {
        BukkitAPI.getMenuHandler().openMenu(player, new ServerSelectorMenu(practiceEngine));
    }

    @Override
    public int getSlot(PracticeProfile profile, Player player) {
        return 4;
    }

    @Override
    public Collection<ItemState> getStates() {
        return List.of(ItemState.PARTY, ItemState.NORMAL);
    }
}
