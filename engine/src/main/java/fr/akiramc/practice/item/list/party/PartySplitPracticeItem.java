package fr.akiramc.practice.item.list.party;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.item.PracticeItem;
import fr.akiramc.practice.item.ItemState;
import fr.akiramc.practice.kit.Kit;
import fr.akiramc.practice.kit.menu.AbstractKitMenu;
import fr.akiramc.practice.kit.menu.SimpleKitMenu;
import fr.akiramc.practice.party.menu.PartyEventArenaMenu;
import fr.akiramc.practice.profile.PracticeProfile;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.List;

@RequiredArgsConstructor
public class PartySplitPracticeItem implements PracticeItem {
    private final PracticeEngine practiceEngine;

    @Override
    public Material getMaterial() {
        return Material.GOLD_AXE;
    }

    @Override
    public String getName(PracticeProfile profile, Player player) {
        return CC.translateOrDefault(player, "party_split_item_name", "§6§lParty Split");
    }

    @Override
    public void onClick(PracticeProfile profile, Player player) {
        if (profile.getParty().getValidPlayers().size() < 2) {
            player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "party_event_not_enough_players", "§cIl faut au moins 2 joueurs dans votre groupe."));
            return;
        }

        BukkitAPI.getMenuHandler().openMenu(player, new SimpleKitMenu(practiceEngine, null) {
            @Override
            public String getPrePaginatedTitle(Player player) {
                return CC.translateOrDefault(player, "party_split_kit_menu_title", "Party Split");
            }

            @Override
            public List<String> getCustomStartLore(Player player) {
                return List.of(
                        CC.translateOrDefault(player, "party_kit_selection_lore_1", "§7Permet de choisir ce kit"),
                        CC.translateOrDefault(player, "party_kit_selection_lore_2", "§7pour le fight.")
                );
            }

            @Override
            public boolean isValid(PracticeProfile profile, Player player, Kit kit) {
                return true;
            }

            @Override
            public void onClick(Player player, Kit kit) {
                // old menu is the kit menu anonymous class
                BukkitAPI.getMenuHandler().openMenu(player, new PartyEventArenaMenu(practiceEngine, kit, this, true));
            }
        });
    }

    @Override
    public int getSlot(PracticeProfile profile, Player player) {
        return 1;
    }

    @Override
    public Collection<ItemState> getStates() {
        return List.of(ItemState.PARTY, ItemState.PARTY_LEADER);
    }
}
