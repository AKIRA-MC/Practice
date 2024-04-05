package fr.akiramc.practice.match.menu;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.practice.Practice;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.match.EngineMatch;
import fr.akiramc.practice.match.Match;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RequiredArgsConstructor
public class MatchHistoryMenu extends PaginatedMenu {
    private final PracticeEngine practiceEngine;

    private final Menu oldMenu;
    private final Profile profile;
    private final Map<UUID, EngineMatch> loadedMatches = new HashMap<>();
    private boolean alreadyRequested = false;
    private boolean requesting = false;
    public MatchHistoryMenu(Menu oldMenu, Profile profile) {
        this.oldMenu = oldMenu;
        this.profile = profile;
        this.practiceEngine = PracticeEngine.getInstance();
    }

    @Override
    public String getPrePaginatedTitle(Player player) {
        return "Historique de " + name;
    }

    @Override
    public void onOpen(Player player) {
        if (alreadyRequested)
            return;

        alreadyRequested = true;
        int i = 0;
        for (UUID id : playedMatches) {
            if (!isOnPage(i)) {
                i++;
                continue;
            }

            requesting = true;
            practiceEngine.getMatchHandler().loadMatch(id, match -> {
                loadedMatches.put(id, (EngineMatch) match);
                requesting = false;
                autoUpdate(player);
            });
            i++;
        }
    }

    @Override
    public boolean onChangePage(Player player, int newPage) {
        return !requesting;
    }

    @Override
    public void onPostChangePage(Player player, int newPage) {
        int i = 0;
        for (UUID id : playedMatches) {
            if (!isOnPage(i) || loadedMatches.containsKey(id)) {
                i++;
                continue;
            }

            requesting = true;
            practiceEngine.getMatchHandler().loadMatch(id, match -> {
                loadedMatches.put(id, (EngineMatch) match);
                requesting = false;
                autoUpdate(player);
            });
            i++;
        }
    }

    @Override
    public Map<Integer, Button> getGlobalButtons(Player player) {
        if (this.playedMatches.isEmpty()) {
            return new HashMap<>() {{
                this.put(22, new Button() {
                    @Override
                    public ItemStack getItem(Player player) {
                        return new ItemBuilder(Material.INK_SACK).setDurability(1).setName("§c§lAucun Match").setLore(
                                "§7Il n'y a aucun match",
                                "§7à afficher"
                        ).toItemStack();
                    }
                });
            }};
        }

        return new HashMap<>();
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        for (UUID id : playedMatches) {
            buttons.put(buttons.size(), new MatchHistoryButton(id));
        }
        return buttons;
    }

    @RequiredArgsConstructor
    private class MatchHistoryButton extends Button {
        private final UUID id;

        @Override
        public ItemStack getItem(Player player) {
            if (!loadedMatches.containsKey(id))
                return new ItemBuilder(Material.AIR).toItemStack();

            Match match = loadedMatches.get(id);
            return practiceEngine.getMatchHandler().getMatchOverviewItem(match);
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            if (!loadedMatches.containsKey(id))
                return;

            BukkitAPI.getMenuHandler().openMenu(player, new MatchOverviewMenu(practiceEngine, loadedMatches.get(id), MatchHistoryMenu.this));
        }
    }
}
