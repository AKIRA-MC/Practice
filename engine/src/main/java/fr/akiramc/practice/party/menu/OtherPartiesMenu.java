package fr.akiramc.practice.party.menu;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.pagination.reduced.ReducedPaginatedMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.duel.DuelHandler;
import fr.akiramc.practice.duel.menu.DuelKitMenu;
import fr.akiramc.practice.party.Party;
import fr.akiramc.practice.party.PartyMember;
import fr.akiramc.practice.profile.PracticeProfile;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
public class OtherPartiesMenu extends ReducedPaginatedMenu {
    private final PracticeEngine practiceEngine;

    @Override
    public String getPrePaginatedTitle(Player player) {
        return CC.translateOrDefault(player, "other_parties_menu_title", "Autres Parties");
    }

    @Override
    public Map<Integer, Button> getGlobalButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        if (practiceEngine.getPartyHandler().getParties().size() == 1) {
            buttons.put(13, new Button() {
                @Override
                public ItemStack getItem(Player player) {
                    return new ItemBuilder(Material.INK_SACK).setDurability(1)
                            .setName(CC.translateOrDefault(player, "other_parties_menu_none_title", "§c§lAucune Party"))
                            .setLore(
                                CC.translateOrDefault(player, "other_parties_menu_none_lore_1", "§7Il n'y a aucune party"),
                                CC.translateOrDefault(player, "other_parties_menu_none_lore_2", "§7à afficher")
                            ).toItemStack();
                }
            });
        }

        return buttons;
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());
        Party party = practiceProfile.getParty();
        if (party == null) {
            return buttons;
        }

        for (Party otherParty : practiceEngine.getPartyHandler().getParties()) {
            if (otherParty.equals(party)) {
                continue;
            }

            buttons.put(buttons.size(), new OtherPartyButton(otherParty));
        }

        return buttons;
    }

    @Override
    public int getGlassColor() {
        return 14;
    }

    @Override
    public boolean hasHeader() {
        return false;
    }

    @RequiredArgsConstructor
    private class OtherPartyButton extends Button {
        private final Party otherParty;

        @Override
        public ItemStack getItem(Player player) {
            List<String> lore = new ArrayList<>();
            lore.add(" ");
            lore.add(CC.translateOrDefault(player, "other_parties_menu_members_header", "§8┃ §eMembres:"));
            for (PartyMember member : otherParty.getMembers()) {
                lore.add(" §8» §7" + member.getName());
            }
            lore.add(" ");
            lore.add(CC.translateOrDefault(player, "other_parties_menu_click_to_duel", "§6§l»§r §eCliquez pour défier cette partie"));

            return new ItemBuilder(Material.SKULL_ITEM).setDurability(SkullType.PLAYER.ordinal())
                    .setSkullOwner(otherParty.getLeader().getName())
                    .setLore(lore)
                    .setName(CC.translateOrDefault(player, "other_parties_menu_party_item", "§6§l{0} §8(§e{1}§8)", 
                        otherParty.getLeader().getName(), 
                        String.valueOf(otherParty.getMembers().size())))
                    .toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            DuelHandler duelHandler = practiceEngine.getDuelHandler();
            Player otherPlayer = otherParty.getLeader().getPlayer();
            PracticeProfile otherProfile = practiceEngine.getProfileHandler().getProfile(otherPlayer.getUniqueId());

            if (!duelHandler.isValid(player, otherPlayer, true)) {
                return;
            }

            BukkitAPI.getMenuHandler().openMenu(player, new DuelKitMenu(practiceEngine, OtherPartiesMenu.this, otherProfile));
        }
    }
}
