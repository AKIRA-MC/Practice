package fr.akiramc.practice.profile.menu;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.button.BackButton;
import fr.akiramc.bukkit.menu.button.DisplayButton;
import fr.akiramc.bukkit.menu.button.GlassButton;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.kit.Kit;
import fr.akiramc.practice.profile.data.ProfileData;
import fr.akiramc.practice.profile.data.statistics.EloRank;
import fr.akiramc.practice.profile.data.statistics.RankedStatisticData;
import fr.akiramc.practice.season.Season;
import fr.akiramc.shared.util.TimeUtil;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
public class PracticeStatsMenu extends Menu {
    private final Menu oldMenu;
    private final PracticeEngine practiceEngine;
    private final ProfileData profileData;
    private final Season season;

    @Override
    public String getTitle(Player player) {
        return "Stats " + profileData.getName();
    }

    @Override
    public Map<Integer, Button> getButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        for (int i : new int[]{1, 2, 6, 7, 9, 18, 17, 26}) {
            buttons.put(i, new GlassButton());
        }

        for (int i : new int[]{3, 5}) {
            buttons.put(i, new GlassButton(0));
        }

        for (int i : new int[]{0, 8}) {
            buttons.put(i, new GlassButton(15));
        }

        buttons.put(10, new GlobalButton());

        buttons.put(4, new DisplayButton(new ItemBuilder(Material.COMPASS).setName("§8» §7Saison: §e" + season.getName()).toItemStack()));

        int i = 11;
        int j = 19;
        for (Kit kit : season.getKits()) {
            if (kit.isRanked()) {
                buttons.put(i, new KitButton(kit));
                i++;
            } else {
                buttons.put(j, new KitButton(kit));
                j++;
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
            int globalElo = profileData.calculateGlobalElo();
            EloRank globalRank = EloRank.getRank(globalElo);

            int highestElo = profileData.getHighestGlobalElo();
            EloRank highestRank = EloRank.getRank(highestElo);
            return new ItemBuilder(Material.ITEM_FRAME).setName("§6§lGlobal").setLore(
                    "§8» §7Ranking: §f" + profileData.getGlobalRanking(),
                    "§8» §7ELO: " + globalRank.getColor() + globalElo,
                    "§8» §7Highest ELO: " + highestRank.getColor() + highestElo,
                    " ",
                    "§8» §7Matches: §f" + profileData.getGlobalMatches(),
                    "§8» §7Victoires: §f" + profileData.getGlobalWins(),
                    " ",
                    "§8» §7Winstreak: §f" + profileData.getGlobalWinStreak(),
                    "§8» §7Best Winstreak: §f" + profileData.getGlobalHighestWinStreak(),
                    "§8» §7Playtime: §f" + TimeUtil.compactedDuration(profileData.getPlayTime())
            ).toItemStack();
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
            return new ItemBuilder(kit.getIconStack()).setName("§6§l" + kit.getName()).setLore(
                    "§8» §7Ranking: §f" + profileData.getRanking(kit),
                    "§8» §7ELO: " + rank.getColor() + elo,
                    "§8» §7Highest ELO: " + highestRank.getColor() + highestElo,
                    " ",
                    "§8» §7Matches: §f" + stats.getMatches(),
                    "§8» §7Victoires: §f" + stats.getWins(),
                    " ",
                    "§8» §7Winstreak: §f" + stats.getWinStreak(),
                    "§8» §7Best Winstreak: §f" + stats.getHighestWinStreak()
            ).hideItemFlags().toItemStack();
        }
    }
}
