package fr.akiramc.practice.profile.menu;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.button.BackButton;
import fr.akiramc.bukkit.menu.button.GlassButton;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.kit.Kit;
import fr.akiramc.practice.match.menu.MatchHistoryMenu;
import fr.akiramc.practice.profile.data.ProfileData;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.practice.EloRank;
import fr.akiramc.shared.profile.practice.PracticeSeason;
import fr.akiramc.shared.profile.practice.PracticeStatisticData;
import fr.akiramc.shared.util.chat.SharedColor;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.List;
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
    private final PracticeSeason season;

    public PracticeStatsMenu(Menu oldMenu, UUID playerId, String playerName) {
        this.oldMenu = oldMenu;
        this.playerId = playerId;
        this.playerName = playerName;
        this.practiceEngine = PracticeEngine.getInstance();
        this.season = practiceEngine.getSeasonHandler().getCurrentSeason();
    }

    public PracticeStatsMenu(Menu oldMenu, UUID playerId, String playerName, PracticeSeason season) {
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
        return CC.translateOrDefault(player, "stats_menu_title", "Stats {0}", playerName);
    }

    @Override
    public Map<Integer, Button> getButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        List<Kit> kits = practiceEngine.getSeasonHandler().getCurrentSeasonKits();
        boolean smallKits = kits.size() <= 7;
        int reduced = smallKits ? 9 : 0;

        for (int i = 0; i < 9 * (smallKits ? 3 : 4); i++) {
            buttons.put(i, new GlassButton(7));
        }

        for (int i : new int[]{0, 1, 7, 8, 9, 17, 18 - reduced, 26 - reduced, 27 - reduced, 28 - reduced, 34 - reduced, 35 - reduced}) {
            buttons.put(i, new GlassButton(15));
        }

        if (profileData != null) {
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

            SharedColor rankColor = globalRank.getColor() == SharedColor.GRAY ? SharedColor.DARK_GRAY : globalRank.getColor();
            SharedColor highestRankColor = highestRank.getColor() == SharedColor.GRAY ? SharedColor.DARK_GRAY : highestRank.getColor();

            return new ItemBuilder(Material.BOOK_AND_QUILL)
                    .setName(CC.translateOrDefault(player, "stats_global_title", "§6§lGlobal"))
                    .setLore(
                        CC.translateOrDefault(player, "stats_ranking", "§8▪ §7Ranking: §f{0}", String.valueOf(profileData.getGlobalRanking())),
                        CC.translateOrDefault(player, "stats_elo", "{0}▪ §7ELO: {1}{2}", 
                            rankColor.toString(), globalRank.getColor().toString(), String.valueOf(globalElo)),
                        CC.translateOrDefault(player, "stats_highest_elo", "{0}§8▪ §7Highest: {1}{2}",
                            highestRankColor.toString(), highestRank.getColor().toString(), String.valueOf(highestElo)),
                        " ",
                        CC.translateOrDefault(player, "stats_matches", "§e▪ §7Matches: §e{0}", String.valueOf(profileData.getGlobalMatches())),
                        CC.translateOrDefault(player, "stats_wins", "§e▪ §7Victoires: §e{0} §8({1}x{2}§8)", 
                            String.valueOf(profileData.getGlobalWins()), winColor.toString(), DECIMAL_FORMAT.format(winRate)),
                        " ",
                        CC.translateOrDefault(player, "stats_winstreak", "§b▪ §7Winstreak: §b{0}", String.valueOf(profileData.getGlobalWinStreak())),
                        CC.translateOrDefault(player, "stats_highest_winstreak", "§b▪ §7Highest: §b{0}", String.valueOf(profileData.getGlobalHighestWinStreak())),
                        CC.translateOrDefault(player, "stats_playtime", "§a▪ §7Playtime: §a{0}", profileData.getPlayTimeFormatted()),
                        " ",
                        CC.translateOrDefault(player, "stats_match_history", "§6§l»§r §eHistorique de parties")
                    ).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            API.getProfileHandler().loadProfile(profileData.getUniqueId(), profile -> BukkitAPI.getMenuHandler().openMenu(player,
                    new MatchHistoryMenu(PracticeStatsMenu.this, profile, null, true, true, null, season)));
        }
    }

    @RequiredArgsConstructor
    private class KitButton extends Button {
        private final Kit kit;

        @Override
        public ItemStack getItem(Player player) {
            PracticeStatisticData stats = profileData.getStatistics(kit);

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

            SharedColor rankColor = rank.getColor() == SharedColor.GRAY ? SharedColor.DARK_GRAY : rank.getColor();
            SharedColor highestRankColor = highestRank.getColor() == SharedColor.GRAY ? SharedColor.DARK_GRAY : highestRank.getColor();

            return new ItemBuilder(kit.getIconStack(player))
                    .setName(CC.translateOrDefault(player, "stats_kit_title", "§6§l{0}", kit.getName()))
                    .setLore(
                        CC.translateOrDefault(player, "stats_ranking", "§8▪ §7Ranking: §f{0}", String.valueOf(profileData.getRanking(kit))),
                        CC.translateOrDefault(player, "stats_elo", "{0}▪ §7ELO: {1}{2}", 
                            rankColor.toString(), rank.getColor().toString(), String.valueOf(elo)),
                        CC.translateOrDefault(player, "stats_highest_elo", "{0}§8▪ §7Highest: {1}{2}",
                            highestRankColor.toString(), highestRank.getColor().toString(), String.valueOf(highestElo)),
                        " ",
                        CC.translateOrDefault(player, "stats_matches", "§e▪ §7Matches: §e{0}", String.valueOf(stats.getMatches())),
                        CC.translateOrDefault(player, "stats_wins", "§e▪ §7Victoires: §e{0} §8({1}x{2}§8)", 
                            String.valueOf(stats.getWins()), winColor.toString(), DECIMAL_FORMAT.format(winRate)),
                        " ",
                        CC.translateOrDefault(player, "stats_winstreak", "§b▪ §7Winstreak: §b{0}", String.valueOf(stats.getWinStreak())),
                        CC.translateOrDefault(player, "stats_highest_winstreak", "§b▪ §7Highest: §b{0}", String.valueOf(stats.getHighestWinStreak())),
                        " ",
                        CC.translateOrDefault(player, "stats_match_history", "§6§l»§r §eHistorique de parties")
                    ).hideItemFlags().toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            API.getProfileHandler().loadProfile(profileData.getUniqueId(), profile -> BukkitAPI.getMenuHandler().openMenu(player,
                    new MatchHistoryMenu(PracticeStatsMenu.this, profile, kit, true, true, null, season)));
        }
    }
}
