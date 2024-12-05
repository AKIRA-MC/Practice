package fr.akiramc.practice.leaderboard.menu;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.button.DisplayButton;
import fr.akiramc.bukkit.menu.button.GlassButton;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.kit.Kit;
import fr.akiramc.practice.leaderboard.EngineLeaderboardHandler;
import fr.akiramc.practice.profile.EnginePracticeProfile;
import fr.akiramc.practice.profile.PracticeProfile;
import fr.akiramc.practice.season.Season;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
public class LeaderboardsMenu extends Menu {
    private final PracticeEngine practiceEngine;
    private final Season season;
    private final EngineLeaderboardHandler leaderboardHandler;
    private final boolean onlyHologram;

    @Override
    public String getTitle(Player player) {
        return "Leaderboards";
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

        return buttons;
    }

    private class GlobalButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.ITEM_FRAME).setName("§6§lGlobal").setLore(CC.CLICK_ME).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            if (onlyHologram) {
                EnginePracticeProfile profile = practiceEngine.getProfileHandler().getProfile(player);
                profile.setLeaderboardKit(null);
                profile.showLeaderboard();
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
            return new ItemBuilder(kit.getIconStack(player)).setName("§6§l" + kit.getName()).setLore(CC.CLICK_ME).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            if (onlyHologram) {
                EnginePracticeProfile profile = practiceEngine.getProfileHandler().getProfile(player);
                profile.setLeaderboardKit(kit);
                profile.showLeaderboard();
                player.teleport(practiceEngine.getLeaderboardHandler().getTeleportLeaderboardsLocation());
                return;
            }

            BukkitAPI.getMenuHandler().openMenu(player, new ListLeaderboardMenu(practiceEngine, season,
                    leaderboardHandler.getKitLeaderboard(kit), kit.getName(), LeaderboardsMenu.this));
        }
    }
}
