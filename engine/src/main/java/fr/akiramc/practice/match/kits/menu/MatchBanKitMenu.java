package fr.akiramc.practice.match.kits.menu;

import com.google.common.base.Strings;
import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.button.DisplayButton;
import fr.akiramc.bukkit.menu.button.GlassButton;
import fr.akiramc.bukkit.menu.pagination.small.SmallPaginatedMenu;
import fr.akiramc.bukkit.util.chat.CC;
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

import java.util.*;

@RequiredArgsConstructor
public class MatchBanKitMenu extends SmallPaginatedMenu {
    private final EngineMatch engineMatch;
    private final EngineMatchPlayer matchPlayer;

    @Override
    public String getPrePaginatedTitle(Player player) {
        return CC.translateOrDefault(player, "match_ban_kit_menu_title", "Banissements de kits");
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        for (MatchKit value : engineMatch.getKit().getKits()) {
            buttons.put(buttons.size(), new MatchKitButton(value));
        }

        return buttons;
    }

    @Override
    public int getGlassColor() {
        return 14;
    }

    @Override
    public Map<Integer, Button> getGlobalButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        for (int i : new int[] {2, 3, 5, 6, 10, 16, 20, 21, 22, 23, 24}) {
            buttons.put(i, new GlassButton(7));
        }

        buttons.put(4, new DisplayButton(new ItemBuilder(Material.INK_SACK).setDurability(1).setLore(
                CC.translateOrDefault(player, "match_ban_kit_menu_desc_line1", "§7Choississez un kit à §cbannir§7"),
                CC.translateOrDefault(player, "match_ban_kit_menu_desc_line2", "§7pour le match.")
        ).setName(CC.translateOrDefault(player, "match_ban_kit_menu_phase_title", "§c§lPhase de ban"))
         .setAmount(Math.min(5, engineMatch.getStartTimer() + 1)).toItemStack()));

        return buttons;
    }

    @Override
    public boolean isAutoUpdate() {
        return true;
    }

    @Override
    public void onClose(Player player) {
        Bukkit.getScheduler().runTaskLater(engineMatch.getPracticeEngine(), () -> {
            if (!engineMatch.isSelectedBans()) {
                BukkitAPI.getMenuHandler().openMenu(player, MatchBanKitMenu.this);
            }
        }, 1);
    }

    @RequiredArgsConstructor
    private class MatchKitButton extends Button {
        private final MatchKit value;

        @Override
        public ItemStack getItem(Player player) {
            boolean selected = matchPlayer.getBannedKit() == value;

            List<String> lore = new ArrayList<>();
            List<String> format = Arrays.stream(formatLine(CC.translate(player, "kit_kit_" + value.name() + "_description"), 30, 30, 0)
                    .split("\n")).toList();
            for (String s : format) {
                lore.add("§7" + s);
            }
            lore.addAll(List.of(
                    " ",
                    selected ? 
                        CC.translateOrDefault(player, "match_ban_kit_menu_selected", "§4§l» §c§mClique pour bannir") : 
                        CC.translateOrDefault(player, "match_ban_kit_menu_click", "§4§l» §cClique pour bannir")
            ));

            ItemBuilder itemBuilder = new ItemBuilder(value.getItemStack(player).clone()).setLore(lore)
                    .setName(value.getColor() + "§l" + value.getName() + 
                        (selected ? CC.translateOrDefault(player, "match_ban_kit_menu_selected_suffix", " §8(§aSélectionné§8)") : ""));
            if (selected) {
                itemBuilder.addEnchant(Enchantment.DURABILITY, 1);
            }

            return itemBuilder.hideItemFlags().toItemStack();
        }

        private String formatLine(String line, int maxChar, int firstMaxChar, int margin) {
            StringBuilder formattedLine = new StringBuilder();
            String[] words = line.split(" ");
            int currentChar = 0;

            boolean firstLine = true;
            for (String word : words) {
                int length = word.replaceAll("§.", "").length();

                if (currentChar + length > (firstLine ? firstMaxChar : maxChar)) {
                    firstLine = false;
                    formattedLine.append("\n");
                    formattedLine.append(Strings.repeat(" ", Math.max(0, margin)));
                    currentChar = 0;
                }
                formattedLine.append(word).append(" ");
                currentChar += length + 1;
            }

            return formattedLine.toString();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            if (engineMatch.isSelectedBans()) {
                return;
            }

            matchPlayer.setBannedKit(value);
            player.playSound(player.getLocation(), Sound.ORB_PICKUP, 1f, 1f);

            boolean match = false;
            for (MatchPlayer otherMatchPlayer : engineMatch.getMatchPlayers()) {
                if (((EngineMatchPlayer) otherMatchPlayer).getBannedKit() == null) {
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
