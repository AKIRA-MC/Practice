package fr.akiramc.practice.item.list;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.item.ItemState;
import fr.akiramc.practice.item.PracticeItem;
import fr.akiramc.practice.kit.Kit;
import fr.akiramc.practice.kit.menu.EditKitMenu;
import fr.akiramc.practice.kit.menu.SimpleKitMenu;
import fr.akiramc.practice.profile.PracticeProfile;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.List;

@Getter
@RequiredArgsConstructor
public class KitEditorPracticeItem implements PracticeItem {
    private final PracticeEngine practiceEngine;

    @Override
    public Material getMaterial() {
        return Material.BOOK;
    }

    @Override
    public String getName(PracticeProfile profile, Player player) {
        return "§c§lÉditeur de Kits";
    }

    @Override
    public void onClick(PracticeProfile profile, Player player) {
        BukkitAPI.getMenuHandler().openMenu(player, new SimpleKitMenu(practiceEngine, null) {
            @Override
            public String getPrePaginatedTitle(Player player) {
                return "Éditeur de Kits";
            }

            @Override
            public List<String> getCustomStartLore() {
                return List.of(
                        "§7Permet de modifier ton",
                        "§7inventaire pour ce kit"
                );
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
        return profile.isInParty() ? 7 : 1;
    }

    @Override
    public Collection<ItemState> getStates() {
        return List.of(ItemState.NORMAL, ItemState.PARTY);
    }
}
