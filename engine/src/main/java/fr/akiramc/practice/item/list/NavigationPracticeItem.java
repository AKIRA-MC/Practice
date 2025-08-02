package fr.akiramc.practice.item.list;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.server.ServerHandler;
import fr.akiramc.bukkit.server.menu.ServerSelectorMenu;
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
public class NavigationPracticeItem implements PracticeItem {
    private final PracticeEngine practiceEngine;

    @Override
    public Material getMaterial() {
        return Material.COMPASS;
    }

    @Override
    public String getName(PracticeProfile profile, Player player) {
        return CC.translateOrDefault(player, "navigation_item_name", "§6§lNavigation");
    }

    @Override
    public boolean hasGlow() {
        return true;
    }

    @Override
    public void onClick(PracticeProfile profile, Player player) {
        BukkitEngine bukkitEngine = BukkitEngine.getInstance();
        ServerHandler serverHandler = bukkitEngine.getServerHandler();
        BukkitAPI.getMenuHandler().openMenu(player, new ServerSelectorMenu(bukkitEngine, serverHandler));
    }

    @Override
    public int getSlot(PracticeProfile profile, Player player) {
        return 22;
    }

    @Override
    public Collection<ItemState> getStates() {
        return List.of(ItemState.PARTY, ItemState.NORMAL);
    }
}
