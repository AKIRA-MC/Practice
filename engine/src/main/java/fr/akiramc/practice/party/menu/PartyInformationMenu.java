package fr.akiramc.practice.party.menu;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.pagination.reduced.ReducedPaginatedMenu;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.practice.party.Party;
import fr.akiramc.practice.party.PartyMember;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
public class PartyInformationMenu extends ReducedPaginatedMenu {
    private final Party party;

    @Override
    public String getPrePaginatedTitle(Player player) {
        return "Informations sur la party";
    }

    @Override
    public int getGlassColor() {
        return 4;
    }

    @Override
    public boolean hasHeader() {
        return false;
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        for (PartyMember member : party.getMembers()) {
            Player partyPlayer = member.getPlayer();
            if (partyPlayer != null) {
                buttons.put(buttons.size(), new PartyMemberButton(member, partyPlayer));
            }
        }

        return buttons;
    }

    @RequiredArgsConstructor
    private class PartyMemberButton extends Button {
        private final PartyMember member;
        private final Player target;

        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.SKULL_ITEM).setName("§6§l" + target.getName()).setDurability(3).setSkullOwner(target.getName()).setLore(
                    " ",
                    "§8┃ Informations:",
                    " §8» §7Rôle: §e" + (member.isLeader() ? "§cLeader" : "§7Membre"),
                    " "
            ).toItemStack();
        }
    }
}
