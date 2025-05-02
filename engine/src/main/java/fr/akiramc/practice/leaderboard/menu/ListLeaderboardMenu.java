package fr.akiramc.practice.leaderboard.menu;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.button.DisplayButton;
import fr.akiramc.bukkit.menu.button.GlassButton;
import fr.akiramc.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.leaderboard.LeaderboardData;
import fr.akiramc.practice.profile.menu.PracticeStatsMenu;
import fr.akiramc.shared.profile.practice.EloRank;
import fr.akiramc.shared.profile.practice.PracticeSeason;
import fr.akiramc.shared.util.chat.SharedColor;
import lombok.RequiredArgsConstructor;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.text.DecimalFormat;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RequiredArgsConstructor
public class ListLeaderboardMenu extends PaginatedMenu {
    public static final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("0.##");

    private final PracticeEngine practiceEngine;
    private final PracticeSeason season;
    private final Collection<LeaderboardData> globalLeaderboard;
    private final String title;
    private final Menu oldMenu;

    @Override
    public String getPrePaginatedTitle(Player player) {
        return "Classement " + title;
    }

    @Override
    public Map<Integer, Button> getGlobalButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        for (int i : new int[]{3, 5}) {
            buttons.put(i, new GlassButton(0));
        }

        buttons.put(4, new DisplayButton(new ItemBuilder(Material.COMPASS).setName("§8» §7Saison: §e" + season.getName()).toItemStack()));

        return buttons;
    }

    @Override
    public Menu getOldMenu() {
        return oldMenu;
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        int i = 1;
        for (LeaderboardData leaderboardData : globalLeaderboard) {
            buttons.put(buttons.size(), new LeaderboardButton(leaderboardData, i));
            i++;
        }

        return buttons;
    }

    @RequiredArgsConstructor
    private class LeaderboardButton extends Button {
        private final LeaderboardData leaderboardData;
        private final int i;

        @Override
        public ItemStack getItem(Player player) {
            EloRank eloRank = EloRank.getRank(leaderboardData.getElo());
            EloRank highestRank = EloRank.getRank(leaderboardData.getHighestElo());
            int losses = leaderboardData.getMatches() - leaderboardData.getWins();
            if (losses <= 0) {
                losses = 1;
            }
            double winRate = leaderboardData.getWins() / (double) (losses);
            ChatColor winColor = winRate >= 1 ? ChatColor.GREEN : ChatColor.RED;

            SharedColor rankColor = eloRank.getColor() == SharedColor.GRAY ? SharedColor.DARK_GRAY : eloRank.getColor();
            SharedColor highestRankColor = highestRank.getColor() == SharedColor.GRAY ? SharedColor.DARK_GRAY : highestRank.getColor();

            return new ItemBuilder(Material.SKULL_ITEM).setSkullOwner(leaderboardData.getUsername()).setDurability(SkullType.PLAYER.ordinal())
                    .setName(leaderboardData.getPrefix() + leaderboardData.getUsername()).setLore(
                            "§8▪ §7Ranking: §f" + i,
                            rankColor + "▪ §7ELO: " + eloRank.getColor() + leaderboardData.getElo(),
                            highestRankColor + "▪ §7Highest: " + highestRank.getColor() + leaderboardData.getHighestElo(),
                            " ",
                            "§e▪ §7Matches: §e" + leaderboardData.getMatches(),
                            "§e▪ §7Victoires: §e" + leaderboardData.getWins() + " §8(" + winColor + "x" + DECIMAL_FORMAT.format(winRate) + "§8)",
                            " ",
                            "§b▪ §7Winstreak: §b" + leaderboardData.getWinStreak(),
                            "§b▪ §7Highest: §b" + leaderboardData.getHighestWinStreak(),
                            " ",
                            "§6§l»§r §eOuvrir les stats"
                    ).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            String name = leaderboardData.getUsername();
            UUID uniqueId = leaderboardData.getUniqueId();
            BukkitAPI.getMenuHandler().openMenu(player, new PracticeStatsMenu(ListLeaderboardMenu.this, uniqueId, name, season));
        }
    }
}
