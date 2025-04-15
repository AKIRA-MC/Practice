package fr.akiramc.practice.profile.menu;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.pagination.small.SmallPaginatedMenu;
import fr.akiramc.bukkit.player.menu.settings.SettingsMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.practice.PracticeEngine;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
public class GlobalSettingsMenu extends SmallPaginatedMenu {
    private final PracticeEngine practiceEngine;

    @Override
    public String getPrePaginatedTitle(Player player) {
        return "Paramètres";
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(0, new PracticeSettingsButton());
        buttons.put(1, new GlobalSettingsButton());

        return buttons;
    }

    private class PracticeSettingsButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.DIAMOND_SWORD).setName("§c§LParamètres Practice").setLore(
                    "§7Permet de modifier ses paramètres",
                    "§7du practice.",
                    " ",
                    CC.CLICK_ME
            ).addEnchant(Enchantment.DURABILITY, 1).hideItemFlags().toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            player.playSound(player.getLocation(), Sound.ORB_PICKUP, 1f, 1f);
            BukkitAPI.getMenuHandler().openMenu(player, new PracticeSettingsMenu(practiceEngine, GlobalSettingsMenu.this));
        }
    }

    private class GlobalSettingsButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.REDSTONE_COMPARATOR).setName("§6§LParamètres Globaux").setLore(
                    "§7Permet de modifier ses paramètres",
                    "§7globaux sur le serveur.",
                    " ",
                    CC.CLICK_ME
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            BukkitAPI.getMenuHandler().openMenu(player, new SettingsMenu(GlobalSettingsMenu.this));
        }
    }
}
