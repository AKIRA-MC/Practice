package fr.akiramc.practice.profile.menu;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.button.BackButton;
import fr.akiramc.bukkit.menu.button.GlassButton;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.kit.Kit;
import fr.akiramc.practice.match.menu.MatchHistoryMenu;
import fr.akiramc.practice.profile.data.ProfileData;
import fr.akiramc.practice.profile.data.statistics.EloRank;
import fr.akiramc.practice.profile.data.statistics.RankedStatisticData;
import fr.akiramc.practice.season.Season;
import fr.akiramc.shared.API;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static fr.akiramc.practice.leaderboard.menu.ListLeaderboardMenu.DECIMAL_FORMAT;

@RequiredArgsConstructor
public class PracticeStatsMenu extends Menu {
    private final PracticeEngine practiceEngine;

    private final Menu oldMenu;
    private final UUID playerId;
    private final String playerName;

    private ProfileData profileData = null;
    private final Season season;

    public PracticeStatsMenu(Menu oldMenu, UUID playerId, String playerName) {
        this.oldMenu = oldMenu;
        this.playerId = playerId;
        this.playerName = playerName;
        this.practiceEngine = PracticeEngine.getInstance();
        this.season = practiceEngine.getSeasonHandler().getCurrentSeason();
    }

    public PracticeStatsMenu(Menu oldMenu, UUID playerId, String playerName, Season season) {
        this.oldMenu = oldMenu;
        this.playerId = playerId;
        this.playerName = playerName;
        this.practiceEngine = PracticeEngine.getInstance();
        this.season = season;
    }

    @Override
    public void onOpen(Player player) {
        if (alreadyRequested) {
            return;
        }

        alreadyRequested = true;
        practiceEngine.getProfileHandler().loadProfileData(playerId, profileData1 -> {
            this.profileData = profileData1;
            Bukkit.getScheduler().runTask(BukkitAPI.getPlugin(), () -> this.manualUpdate(player));
        });
    }

    @Override
    public String getTitle(Player player) {
        return "Stats " + playerName;
    }

    @Override
    public Map<Integer, Button> getButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        for (int i = 0; i < 9 * 3; i++) {
            buttons.put(i, new GlassButton());
        }

        for (int i : new int[]{3, 5}) {
            buttons.put(i, new GlassButton(0));
        }

        for (int i : new int[]{0, 8}) {
            buttons.put(i, new GlassButton(15));
        }

        if (profileData != null) {
            buttons.put(4, new GlobalButton());

            int i = 10;
            for (Kit kit : season.getKits()) {
                if (kit.isRanked()) {
                    buttons.put(i, new KitButton(kit));
                    i++;
                }
            }

            buttons.put(i++, new GlassButton(8));
            for (Kit kit : season.getKits()) {
                if (!kit.isRanked()) {
                    buttons.put(i, new KitButton(kit));
                    i++;
                }
            }
        }

        if (oldMenu != null) {
            buttons.put(0, new BackButton(oldMenu));
        }

        return buttons;
    }

    private class GlobalButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            int globalElo = profileData.getGlobalElo();
            EloRank globalRank = EloRank.getRank(globalElo);

            int highestElo = profileData.getHighestGlobalElo();
            EloRank highestRank = EloRank.getRank(highestElo);
            int losses = profileData.getGlobalMatches() - profileData.getGlobalWins();
            if (losses <= 0) {
                losses = 1;
            }
            double winRate = profileData.getGlobalWins() / (double) (losses);
            ChatColor winColor = winRate >= 1 ? ChatColor.GREEN : ChatColor.RED;
            return new ItemBuilder(Material.ITEM_FRAME).setName("§6§lGlobal").setLore(
                    "§8▪ §7Ranking: §f" + profileData.getGlobalRanking(),
                    "§8▪ §7ELO: " + globalRank.getColor() + globalElo,
                    "§8▪ §7Highest: " + highestRank.getColor() + highestElo,
                    " ",
                    "§8▪ §7Matches: §e" + profileData.getGlobalMatches(),
                    "§8▪ §7Victoires: §e" + profileData.getGlobalWins() + " §8(" + winColor + "x" + DECIMAL_FORMAT.format(winRate) + "§8)",
                    " ",
                    "§8▪ §7Winstreak: §b" + profileData.getGlobalWinStreak(),
                    "§8▪ §7Highest: §b" + profileData.getGlobalHighestWinStreak(),
                    "§8▪ §7Playtime: §a" + profileData.getPlayTimeFormatted(),
                    " ",
                    "§6§l» §eHistorique de parties"
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            API.getProfileHandler().loadProfile(profileData.getUniqueId(), profile -> BukkitAPI.getMenuHandler().openMenu(player,
                    new MatchHistoryMenu(PracticeStatsMenu.this, profile, null, true, true, null)));
        }
    }

    @RequiredArgsConstructor
    private class KitButton extends Button {
        private final Kit kit;

        @Override
        public ItemStack getItem(Player player) {
            RankedStatisticData stats = profileData.getStatistics(kit);

            int elo = stats.getElo();
            EloRank rank = EloRank.getRank(elo);

            int highestElo = stats.getHighestElo();
            EloRank highestRank = EloRank.getRank(highestElo);

            int losses = stats.getMatches() - stats.getWins();
            if (losses <= 0) {
                losses = 1;
            }
            double winRate = stats.getWins() / (double) (losses);
            ChatColor winColor = winRate >= 1 ? ChatColor.GREEN : ChatColor.RED;
            return new ItemBuilder(kit.getIconStack(player)).setName("§6§l" + kit.getName()).setLore(
                    "§8▪ §7Ranking: §f" + profileData.getRanking(kit),
                    "§8▪ §7ELO: " + rank.getColor() + elo,
                    "§8▪ §7Highest: " + highestRank.getColor() + highestElo,
                    " ",
                    "§8▪ §7Matches: §e" + stats.getMatches(),
                    "§8▪ §7Victoires: §e" + stats.getWins() + " §8(" + winColor + "x" + DECIMAL_FORMAT.format(winRate) + "§8)",
                    " ",
                    "§8▪ §7Winstreak: §b" + stats.getWinStreak(),
                    "§8▪ §7Highest: §b" + stats.getHighestWinStreak(),
                    " ",
                    "§6§l» §eHistorique de parties"
            ).hideItemFlags().toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            API.getProfileHandler().loadProfile(profileData.getUniqueId(), profile -> BukkitAPI.getMenuHandler().openMenu(player,
                    new MatchHistoryMenu(PracticeStatsMenu.this, profile, kit, true, true, null)));
        }
    }
}
