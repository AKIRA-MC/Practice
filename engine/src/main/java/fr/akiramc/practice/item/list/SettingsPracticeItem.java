package fr.akiramc.practice.item.list;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.item.ItemState;
import fr.akiramc.practice.item.PracticeItem;
import fr.akiramc.practice.profile.PracticeProfile;
import fr.akiramc.practice.profile.menu.settings.GlobalSettingsMenu;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.List;

@RequiredArgsConstructor
public class SettingsPracticeItem implements PracticeItem {
    private final PracticeEngine practiceEngine;

    @Override
    public Material getMaterial() {
        return Material.REDSTONE_COMPARATOR;
    }

    @Override
    public String getName(PracticeProfile profile, Player player) {
        return CC.translateOrDefault(player, "item_settings_title", "§c§lParamètres");
    }

    @Override
    public void onClick(PracticeProfile profile, Player player) {
        BukkitAPI.getMenuHandler().openMenu(player, new GlobalSettingsMenu(practiceEngine));
    }

    @Override
    public int getSlot(PracticeProfile profile, Player player) {
        return 7;
    }

    @Override
    public Collection<ItemState> getStates() {
        return List.of(ItemState.NORMAL);
    }
}
