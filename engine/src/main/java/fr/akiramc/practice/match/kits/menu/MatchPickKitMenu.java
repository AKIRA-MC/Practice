package fr.akiramc.practice.match.kits.menu;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.button.DisplayButton;
import fr.akiramc.bukkit.menu.button.GlassButton;
import fr.akiramc.bukkit.menu.pagination.small.SmallPaginatedMenu;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.practice.match.EngineMatch;
import fr.akiramc.practice.match.EngineMatchPlayer;
import fr.akiramc.practice.match.MatchPlayer;
import fr.akiramc.practice.match.kits.MatchKit;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
public class MatchPickKitMenu extends SmallPaginatedMenu {
    private final EngineMatch engineMatch;
    private final EngineMatchPlayer matchPlayer;

    @Override
    public String getPrePaginatedTitle(Player player) {
        return "Sélection de kit";
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        for (MatchKit value : MatchKit.values()) {
            buttons.put(buttons.size(), new KitButton(value));
        }

        return buttons;
    }

    @Override
    public Map<Integer, Button> getGlobalButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        for (int i : new int[]{2, 3, 5, 6, 10, 16, 20, 21, 22, 23, 24}) {
            buttons.put(i, new GlassButton(7));
        }

        buttons.put(4, new DisplayButton(new ItemBuilder(Material.COMPASS).setLore(
                "§7Choisissez un kit pour",
                "§7le match."
        ).setName("§a§lSélection de kit").setAmount(engineMatch.getStartTimer() + 1).toItemStack()));

        return buttons;
    }

    @Override
    public boolean isAutoUpdate() {
        return true;
    }

    @Override
    public void onClose(Player player) {
        Bukkit.getScheduler().runTaskLater(engineMatch.getPracticeEngine(), () -> {
            if (!engineMatch.isSelectedPicks()) {
                BukkitAPI.getMenuHandler().openMenu(player, MatchPickKitMenu.this);
            }
        }, 1);
    }

    @RequiredArgsConstructor
    private class KitButton extends Button {
        private final MatchKit value;

        @Override
        public ItemStack getItem(Player player) {
            boolean selected = matchPlayer.getSelectedKit() == value;
            boolean banned = engineMatch.getBannedKits().contains(value);

            ItemBuilder itemBuilder = new ItemBuilder(!banned ? value.getItemStack().clone() : new ItemStack(Material.INK_SACK, 1, (byte) 1)).setLore(
                    "§7Permet de §achoisir§7 le",
                    "§7kit " + value.getColor() + value.getName() + "§7.",
                    " ",
                    banned ? "§c§l» §cKit banni" : (selected ? "§a§l» §aKit sélectionné" : "§e§l» §eCliquez pour sélectionner")
            ).setName(value.getColor() + "§l" + value.getName() + (selected ? " §8(§aSélectionné§8)" : ""));

            if (selected) {
                itemBuilder.addEnchant(Enchantment.DURABILITY, 1);
            }

            return itemBuilder.hideItemFlags().toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            if (engineMatch.isSelectedPicks()) {
                return;
            }

            boolean banned = engineMatch.getBannedKits().contains(value);

            if (!banned) {
                matchPlayer.setSelectedKit(value);
                player.playSound(player.getLocation(), Sound.ORB_PICKUP, 1f, 1f);
            } else {
                player.playSound(player.getLocation(), Sound.NOTE_BASS, 1f, 1f);
            }

            boolean match = false;
            for (MatchPlayer otherMatchPlayer : engineMatch.getMatchPlayers()) {
                if (((EngineMatchPlayer) otherMatchPlayer).getSelectedKit() == null) {
                    match = true;
                    break;
                }
            }

            if (!match) {
                engineMatch.setStartTimer(0);
                engineMatch.getMatchTask().setTicksLeft(0);
            }
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }
}