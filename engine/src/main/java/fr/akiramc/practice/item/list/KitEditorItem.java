package fr.akiramc.practice.item.list;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.item.Item;
import fr.akiramc.practice.item.ItemState;
import fr.akiramc.practice.kit.Kit;
import fr.akiramc.practice.kit.menu.AbstractKitMenu;
import fr.akiramc.practice.kit.menu.EditKitMenu;
import fr.akiramc.practice.profile.PracticeProfile;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.List;

@Getter
@RequiredArgsConstructor
public class KitEditorItem implements Item {
    private final PracticeEngine practiceEngine;

    @Override
    public Material getMaterial() {
        return Material.BOOK;
    }

    @Override
    public String getName() {
        return "§f§lÉditeur de Kits";
    }

    @Override
    public void onClick(PracticeProfile profile, Player player) {
        BukkitAPI.getMenuHandler().openMenu(player, new AbstractKitMenu(practiceEngine, null) {
            @Override
            public boolean isShowKitPlayers() {
                return false;
            }

            @Override
            public boolean isValid(PracticeProfile profile, Player player, Kit kit) {
                return kit.getItems().length > 0;
            }

            @Override
            public void onClick(Player player, Kit kit) {
                BukkitAPI.getMenuHandler().openMenu(player, new EditKitMenu(practiceEngine, this, kit));
            }
        });
    }

    @Override
    public int getSlot(PracticeProfile profile, Player player) {
        return 7;
    }

    @Override
    public Collection<ItemState> getStates() {
        return List.of(ItemState.NORMAL, ItemState.PARTY);
    }
}
