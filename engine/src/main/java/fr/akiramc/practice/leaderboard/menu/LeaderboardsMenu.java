package fr.akiramc.practice.leaderboard.menu;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.button.GlassButton;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.kit.Kit;
import fr.akiramc.practice.leaderboard.EngineLeaderboardHandler;
import fr.akiramc.practice.leaderboard.LeaderboardData;
import fr.akiramc.practice.profile.EnginePracticeProfile;
import fr.akiramc.shared.profile.practice.EloRank;
import fr.akiramc.shared.profile.practice.PracticeSeason;
import lombok.RequiredArgsConstructor;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
public class LeaderboardsMenu extends Menu {
    private final PracticeEngine practiceEngine;
    private final PracticeSeason season;
    private final EngineLeaderboardHandler leaderboardHandler;
    private final boolean onlyHologram;

    @Override
    public String getTitle(Player player) {
        return CC.translateOrDefault(player, "leaderboard_menu_title", "Leaderboards");
    }

    @Override
    public Map<Integer, Button> getButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        List<Kit> kits = practiceEngine.getSeasonHandler().getSeasonKit(season);
        boolean smallKits = kits.size() <= 7;
        int reduced = smallKits ? 9 : 0;

        for (int i = 0; i < 9 * (smallKits ? 3 : 4); i++) {
            buttons.put(i, new GlassButton(7));
        }

        for (int i : new int[]{0, 1, 7, 8, 9, 17, 18 - reduced, 26 - reduced, 27 - reduced, 28 - reduced, 34 - reduced, 35 - reduced}) {
            buttons.put(i, new GlassButton(15));
        }

        buttons.put(4, new GlobalButton());

        int i = 10;
        for (Kit kit : kits) {
            if (kit.isRanked()) {
                buttons.put(i, new KitButton(kit));
                i++;
            }
        }

        i = smallKits ? i : 19;
        for (Kit kit : kits) {
            if (!kit.isRanked()) {
                buttons.put(i, new KitButton(kit));
                i++;
            }
        }
        if (i > 19) {
            for (int j = i; j < 26; j++) {
                buttons.put(j, new GlassButton(8));
            }
        }

        return buttons;
    }

    private class GlobalButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            List<String> lore = new ArrayList<>();
            lore.add(CC.translateOrDefault(player, "leaderboard_menu_global_description_1", "§7Permet de voir le classement"));
            lore.add(CC.translateOrDefault(player, "leaderboard_menu_global_description_2", "§6Global§7 de tous les joueurs."));
            lore.add(" ");
            for (int i = 0; i < 3; i++) {
                if (leaderboardHandler.getGlobalLeaderboard().size() <= i) {
                    break;
                }

                ChatColor color = switch (i) {
                    case 0 -> ChatColor.GOLD;
                    case 1 -> ChatColor.GRAY;
                    case 2 -> ChatColor.YELLOW;
                    default -> ChatColor.WHITE;
                };

                LeaderboardData leaderboardData = leaderboardHandler.getGlobalLeaderboard().get(i);
                EloRank eloRank = EloRank.getRank(leaderboardData.getElo());
                lore.add(" " + color + (i + 1) + " §8» " + leaderboardData.getPrefix() + leaderboardData.getUsername() + " §8(" +
                        eloRank.getColor() + leaderboardData.getElo() + "§8)");
            }

            if (!leaderboardHandler.getGlobalLeaderboard().isEmpty()) {
                lore.add(" ");
            }
            lore.add(CC.translate(player, "click_me"));

            return new ItemBuilder(Material.BOOK_AND_QUILL)
                   .setName(CC.translateOrDefault(player, "leaderboard_menu_global_title", "§6§lGlobal"))
                   .setLore(lore).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            if (onlyHologram) {
                EnginePracticeProfile profile = practiceEngine.getProfileHandler().getProfile(player);
                profile.setLeaderboardKit(null);
                profile.showLeaderboard();
                player.closeInventory();
                player.teleport(leaderboardHandler.getTeleportLeaderboardsLocation());
                return;
            }

            BukkitAPI.getMenuHandler().openMenu(player, new ListLeaderboardMenu(practiceEngine, season,
                    leaderboardHandler.getGlobalLeaderboard(), "Global", LeaderboardsMenu.this));
        }
    }

    @RequiredArgsConstructor
    private class KitButton extends Button {
        private final Kit kit;

        @Override
        public ItemStack getItem(Player player) {
            List<String> lore = new ArrayList<>();
            lore.add(CC.translateOrDefault(player, "leaderboard_menu_kit_description_1", "§7Permet de voir le classement"));
            lore.add(CC.translateOrDefault(player, "leaderboard_menu_kit_description_2", "§7de tous les joueurs pour le"));
            lore.add(CC.translateOrDefault(player, "leaderboard_menu_kit_description_3", "§7kit §6{0}§7.", kit.getName()));
            lore.add(" ");

            for (int i = 0; i < 3; i++) {
                if (leaderboardHandler.getKitLeaderboard(kit).size() <= i) {
                    break;
                }

                ChatColor color = switch (i) {
                    case 0 -> ChatColor.GOLD;
                    case 1 -> ChatColor.GRAY;
                    case 2 -> ChatColor.YELLOW;
                    default -> ChatColor.WHITE;
                };

                LeaderboardData leaderboardData = leaderboardHandler.getKitLeaderboard(kit).get(i);
                EloRank eloRank = EloRank.getRank(leaderboardData.getElo());
                lore.add(" " + color + (i + 1) + " §8» " + leaderboardData.getPrefix() + leaderboardData.getUsername() + " §8(" +
                        eloRank.getColor() + leaderboardData.getElo() + "§8)");
            }

            if (!leaderboardHandler.getKitLeaderboard(kit).isEmpty()) {
                lore.add(" ");
            }
            lore.add(CC.translate(player, "click_me"));

            return new ItemBuilder(kit.getIconStack(player))
                   .setName(CC.translateOrDefault(player, "leaderboard_menu_kit_title", "§6§l{0}", kit.getName()))
                   .setLore(lore).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            if (onlyHologram) {
                EnginePracticeProfile profile = practiceEngine.getProfileHandler().getProfile(player);
                profile.setLeaderboardKit(kit);
                profile.showLeaderboard();
                player.teleport(practiceEngine.getLeaderboardHandler().getTeleportLeaderboardsLocation());
                player.closeInventory();
                return;
            }

            BukkitAPI.getMenuHandler().openMenu(player, new ListLeaderboardMenu(practiceEngine, season,
                    leaderboardHandler.getKitLeaderboard(kit), kit.getName(), LeaderboardsMenu.this));
        }
    }
}
