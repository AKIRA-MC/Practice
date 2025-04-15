package fr.akiramc.practice.match.menu;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.pagination.small.SmallPaginatedMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.match.EngineMatch;
import fr.akiramc.shared.API;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
public class ManageMatchMenu extends SmallPaginatedMenu {
    private final PracticeEngine practiceEngine;
    private final EngineMatch match;
    private final Menu oldMenu;

    @Override
    public String getPrePaginatedTitle(Player player) {
        return "Manage " + match.getId();
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(0, new NullifyButton());

        return buttons;
    }

    private class NullifyButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            String manualNullified = match.getManualNullified() == null ? null : API.getProfileHandler().getUsername(match.getManualNullified());

            return new ItemBuilder(Material.INK_SACK).setDurability(1).setName("§c§lNullify Match").setLore(
                    "§7Permet de nullifier le match",
                    "§7et de ne pas comptabiliser",
                    "§7les statistiques des joueurs.",
                    " ",
                    " §8» §7Nullifié: " + (match.isNullified() ? "§aOui" : "§cNon"),
                    " §8» §7Nullifié Manuel: " + (manualNullified == null ? "§cNon" : "§a" + manualNullified),
                    " ",
                    "§6§l»§r §eCliquez-ici pour nullifier le match."
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            if (match.isNullified()) {
                match.setManualNullified(null);
                player.sendMessage(CC.prefix("Le match a été §cdé-nullifié§f.", CC.AKIRA_PREFIX));
            } else {
                match.setManualNullified(player.getUniqueId());
                player.sendMessage(CC.prefix("Le match a été §anullifié§f.", CC.AKIRA_PREFIX));
            }
            match.setNullified(!match.isNullified());
            practiceEngine.getMatchHandler().saveMatch(match);

            BukkitAPI.getMenuHandler().openMenu(player, oldMenu);
        }
    }
}
