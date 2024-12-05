package fr.akiramc.practice.match.menu;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.button.AnvilButton;
import fr.akiramc.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.kit.Kit;
import fr.akiramc.practice.kit.menu.SimpleKitMenu;
import fr.akiramc.practice.match.EngineMatch;
import fr.akiramc.practice.match.Match;
import fr.akiramc.practice.match.MatchPlayer;
import fr.akiramc.practice.profile.PracticeProfile;
import fr.akiramc.practice.profile.data.ProfileData;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.rank.RankWeight;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;

@RequiredArgsConstructor
public class MatchHistoryMenu extends PaginatedMenu {
    private final PracticeEngine practiceEngine;

    private final Menu oldMenu;
    private final Profile profile;

    private Queue<UUID> playedMatches = null;
    private final Map<UUID, EngineMatch> loadedMatches = new HashMap<>();
    private boolean requesting = false;

    private Kit onlyKit = null;
    private boolean reversed = true;
    private boolean onlyCompetition = false;
    private String targetSearch = null;

    public MatchHistoryMenu(Menu oldMenu, Profile profile) {
        this.oldMenu = oldMenu;
        this.profile = profile;
        this.practiceEngine = PracticeEngine.getInstance();
    }

    public MatchHistoryMenu(Menu oldMenu, Profile profile, Kit onlyKit, boolean reversed, boolean onlyCompetition, String targetSearch) {
        this(oldMenu, profile);
        this.onlyKit = onlyKit;
        this.reversed = reversed;
        this.onlyCompetition = onlyCompetition;
        this.targetSearch = targetSearch;
    }

    public MatchHistoryMenu(Menu oldMenu, Profile profile, Kit onlyKit, boolean reversed, boolean onlyCompetition, String targetSearch,
                            Queue<UUID> playedMatches, Map<UUID, EngineMatch> loadedMatches) {
        this(oldMenu, profile);
        this.onlyKit = onlyKit;
        this.reversed = reversed;
        this.onlyCompetition = onlyCompetition;
        this.targetSearch = targetSearch;
        this.playedMatches = playedMatches;
        this.loadedMatches.putAll(loadedMatches);
        this.alreadyRequested = true;
    }

    @Override
    public Menu getOldMenu() {
        return oldMenu;
    }

    @Override
    public String getPrePaginatedTitle(Player player) {
        return "Historique de " + profile.getName();
    }

    @Override
    public boolean isAutoUpdate() {
        return false;
    }

    @Override
    public void onOpen(Player player) {
        if (alreadyRequested) {
            return;
        }

        alreadyRequested = true;
        practiceEngine.getExecutorService().execute(() -> {
            ProfileData profileData = practiceEngine.getProfileHandler().loadProfileData(profile.getUniqueId());
            if (profileData == null) {
                this.playedMatches = new ConcurrentLinkedQueue<>();
                manualUpdate(player);
                return;
            }

            List<UUID> loadedMatches = new ArrayList<>(profileData.getPlayedMatches());
            if (reversed) {
                Collections.reverse(loadedMatches);
            }
            this.playedMatches = new ConcurrentLinkedQueue<>(loadedMatches);
            manualUpdate(player);

            int i = 0;
            requesting = true;
            for (UUID id : playedMatches) {
                if (!isOnPage(i)) {
                    i++;
                    continue;
                }

                Match match = practiceEngine.getMatchHandler().getMatch(id);
                if (!isValid(match)) {
                    playedMatches.remove(id);
                    continue;
                }

                this.loadedMatches.put(id, (EngineMatch) match);
                i++;
            }
            requesting = false;
            manualUpdate(player);
        });
    }

    @Override
    public void onPostChangePage(Player player, int newPage) {
        practiceEngine.getExecutorService().execute(() -> {
            int i = 0;
            requesting = true;
            for (UUID id : new ArrayList<>(playedMatches)) {
                if (!isOnPage(i)) {
                    i++;
                    continue;
                }

                if (loadedMatches.containsKey(id)) {
                    i++;
                    continue;
                }

                Match match = practiceEngine.getMatchHandler().getMatch(id);
                if (!isValid(match)) {
                    playedMatches.remove(id);
                    continue;
                }

                loadedMatches.put(id, (EngineMatch) match);
                i++;
            }
            requesting = false;
            manualUpdate(player);
        });
    }

    @Override
    public boolean onChangePage(Player player, int newPage) {
        return !requesting;
    }

    private boolean isValid(Match match) {
        if (onlyCompetition && !match.isRanked()) {
            return false;
        }

        if (onlyKit != null && !match.getKit().equals(onlyKit)) {
            return false;
        }

        if (targetSearch != null) {
            for (MatchPlayer matchPlayer : match.getLosingTeam().getMatchPlayers()) {
                if (matchPlayer.getName().equalsIgnoreCase(targetSearch)) {
                    return true;
                }
            }
            for (MatchPlayer matchPlayer : match.getWinningTeam().getMatchPlayers()) {
                if (matchPlayer.getName().equalsIgnoreCase(targetSearch)) {
                    return true;
                }
            }
            return false;
        }

        return true;
    }

    @Override
    public Map<Integer, Button> getGlobalButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(3, new ReverseOrderButton());
        buttons.put(4, new OnlyCompetitiveButton());
        buttons.put(5, new OnlyKitButton());

        buttons.put(8, new SearchPlayerButton());

        if (playedMatches == null) {
            return buttons;
        }

        if (this.playedMatches.isEmpty()) {
            buttons.put(22, new Button() {
                @Override
                public ItemStack getItem(Player player) {
                    return new ItemBuilder(Material.INK_SACK).setDurability(1).setName("§c§lAucun Match").setLore(
                            "§7Il n'y a aucun match",
                            "§7à afficher"
                    ).toItemStack();
                }
            });
        }
        return buttons;
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        if (playedMatches != null) {
            for (UUID id : playedMatches) {
                Button button = new MatchHistoryButton(id);
                if (button.getItem(player) == null) {
                    continue;
                }

                buttons.put(buttons.size(), button);
            }
        }
        return buttons;
    }

    @RequiredArgsConstructor
    private class MatchHistoryButton extends Button {
        private final UUID id;

        @Override
        public ItemStack getItem(Player player) {
            if (!loadedMatches.containsKey(id)) {
                if (onlyCompetition || onlyKit != null || targetSearch != null)
                    return null;
                return new ItemBuilder(Material.AIR).toItemStack();
            }

            Match match = loadedMatches.get(id);
            ItemBuilder itemBuilder = new ItemBuilder(practiceEngine.getMatchHandler().getMatchOverviewItem(player, match));
            itemBuilder.addLoreLine("§6§l» §eCliquez-ici pour voir les détails");
            Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
            if (profile.getRanks().hasPermission(RankWeight.RESP)) {
                itemBuilder.addLoreLine("§6§l» §eTouche-drop: §cGérer le match");
            }
            return itemBuilder.toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            if (!loadedMatches.containsKey(id)) {
                return;
            }

            Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
            if (profile.getRanks().hasPermission(RankWeight.RESP) && clickType == ClickType.DROP) {
                BukkitAPI.getMenuHandler().openMenu(player, new ManageMatchMenu(practiceEngine, loadedMatches.get(id), MatchHistoryMenu.this));
                return;
            }

            BukkitAPI.getMenuHandler().openMenu(player, new MatchOverviewMenu(practiceEngine, loadedMatches.get(id), MatchHistoryMenu.this));
        }
    }

    private class ReverseOrderButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.WATCH).setName("§6§lOrdre des matchs").setLore(
                    "§7Permet de changer l'§aordre§7",
                    "§7d'affichage des matchs",
                    " ",
                    " §8» " + (reversed ? "§a" : "§7") + "Ordre croissant",
                    " §8» " + (!reversed ? "§a" : "§7") + "Ordre décroissant",
                    " ",
                    "§6§l» §eCliquez-ici pour changer l'ordre"
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            reverseQueue(playedMatches);
            MatchHistoryMenu menu = new MatchHistoryMenu(oldMenu, profile, onlyKit, !reversed, onlyCompetition, targetSearch,
                    playedMatches, loadedMatches);
            BukkitAPI.getMenuHandler().openMenu(player, menu);
            menu.onPostChangePage(player, 1);
        }
    }

    private void reverseQueue(Queue<UUID> queue) {
        Stack<UUID> stack = new Stack<>();
        while (!queue.isEmpty()) {
            stack.push(queue.poll());
        }
        while (!stack.isEmpty()) {
            queue.add(stack.pop());
        }
    }

    private class OnlyCompetitiveButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.GOLD_AXE).setName("§6§lMatchs compétitifs").setLore(
                    "§7Permet de §afiltrer§7 les matchs",
                    "§7pour n'afficher que les matchs",
                    "§7compétitifs",
                    " ",
                    " §8» " + (onlyCompetition ? "§a" : "§7") + "Afficher les matchs compétitifs",
                    " §8» " + (!onlyCompetition ? "§a" : "§7") + "Afficher tous les matchs",
                    " ",
                    "§6§l» §eCliquez-ici pour changer le filtre"
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            BukkitAPI.getMenuHandler().openMenu(player, new MatchHistoryMenu(oldMenu, profile, onlyKit, reversed, !onlyCompetition, targetSearch));
        }
    }

    private class OnlyKitButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.HOPPER).setName("§6§lFiltrer par kit").setLore(
                    "§7Permet de §afiltrer§7 les matchs",
                    "§7pour n'afficher que les matchs",
                    "§7avec un kit spécifique",
                    " ",
                    " §8» " + (onlyKit != null ? "§a" + onlyKit.getName() : "§cAucun kit filtré"),
                    " ",
                    "§6§l» §eCliquez-ici pour changer le filtre"
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            BukkitAPI.getMenuHandler().openMenu(player, new SimpleKitMenu(practiceEngine, MatchHistoryMenu.this) {
                @Override
                public boolean isValid(PracticeProfile profile, Player player, Kit kit) {
                    return true;
                }

                @Override
                public String getPrePaginatedTitle(Player player) {
                    return "Filtrer par kit";
                }

                @Override
                public void onClick(Player player, Kit kit) {
                    BukkitAPI.getMenuHandler().openMenu(player, new MatchHistoryMenu(oldMenu, profile, kit, reversed, onlyCompetition, targetSearch));
                }
            });
        }
    }

    private class SearchPlayerButton extends AnvilButton {
        public SearchPlayerButton() {
            super(new ItemBuilder(Material.NAME_TAG).setName("§6§lRechercher un joueur").setLore(
                            "§7Permet de §afiltrer§7 les matchs",
                            "§7pour n'afficher que les matchs",
                            "§7avec un joueur spécifique",
                            " ",
                            " §8» " + (targetSearch != null ? "§a" + targetSearch : "§cAucun joueur recherché"),
                            " ",
                            "§6§l» §eCliquez-ici pour rechercher un joueur").toItemStack(),
                    "Rechercher un joueur",
                    "",
                    (player, s) ->
                            BukkitAPI.getMenuHandler().openMenu(player, new MatchHistoryMenu(oldMenu, profile, onlyKit, reversed, onlyCompetition, s))
            );
        }
    }
}
