package fr.akiramc.practice.match.menu;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.button.AnvilButton;
import fr.akiramc.bukkit.menu.button.GlassButton;
import fr.akiramc.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.kit.Kit;
import fr.akiramc.practice.kit.menu.SimpleKitMenu;
import fr.akiramc.practice.match.EngineMatch;
import fr.akiramc.practice.match.EngineMatchPlayer;
import fr.akiramc.practice.match.MatchPlayer;
import fr.akiramc.practice.match.collection.MatchCollection;
import fr.akiramc.practice.profile.PracticeProfile;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.practice.PracticeSeason;
import fr.akiramc.shared.rank.RankWeight;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
public class MatchHistoryMenu extends PaginatedMenu {
    private final PracticeEngine practiceEngine;

    private final Menu oldMenu;
    private final Profile profile;

    private boolean requesting = false;
    private final Map<Integer, List<EngineMatch>> loadedMatches = new HashMap<>();

    private Kit onlyKit = null;
    private boolean reversed = true;
    private boolean onlyCompetition = false;
    private String targetSearch = null;
    private PracticeSeason season = null;

    private int pages = -1;

    public MatchHistoryMenu(Menu oldMenu, Profile profile) {
        this.oldMenu = oldMenu;
        this.profile = profile;
        this.practiceEngine = PracticeEngine.getInstance();
    }

    public MatchHistoryMenu(Menu oldMenu, Profile profile, Kit onlyKit, boolean reversed, boolean onlyCompetition, String targetSearch, PracticeSeason season) {
        this(oldMenu, profile);
        this.onlyKit = onlyKit;
        this.reversed = reversed;
        this.onlyCompetition = onlyCompetition;
        this.targetSearch = targetSearch;
        this.season = season;
    }

    @Override
    public Menu getOldMenu() {
        return oldMenu;
    }

    @Override
    public int getGlassColor() {
        return 11;
    }

    @Override
    public String getPrePaginatedTitle(Player player) {
        return CC.translateOrDefault(player, "match_history_menu_title", "Match History");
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
        MatchCollection matchCollection = practiceEngine.getMatchHandler().getMatchCollection();
        matchCollection.countMatches(profile, onlyKit, onlyCompetition, targetSearch, season).subscribe(matches -> {
            pages = (int) Math.ceil((double) matches / (7 * 3));

            if (pages == 0) {
                endRequest(player);
            }
        });

        onPostChangePage(player, 1);
    }

    @Override
    public int getPages(Player player) {
        return pages <= 0 ? 1 : pages;
    }

    @Override
    public void onPostChangePage(Player player, int newPage) {
        if (loadedMatches.containsKey(newPage)) {
            return;
        }

        requesting = true;
        MatchCollection matchCollection = practiceEngine.getMatchHandler().getMatchCollection();
        matchCollection.findMatches(profile, onlyKit, onlyCompetition, targetSearch, reversed, 7 * 3, (newPage - 1) * (7 * 3), season)
                .buffer(7 * 3).subscribe(engineMatches -> {
                    for (EngineMatch engineMatch : engineMatches) {
                        for (MatchPlayer matchPlayer : engineMatch.getTeamA().getMatchPlayers()) {
                            EngineMatchPlayer engineMatchPlayer = (EngineMatchPlayer) matchPlayer;
                            String name = API.getProfileHandler().getUsername(engineMatchPlayer.getUniqueId());
                            engineMatchPlayer.setName(name);
                        }

                        for (MatchPlayer matchPlayer : engineMatch.getTeamB().getMatchPlayers()) {
                            EngineMatchPlayer engineMatchPlayer = (EngineMatchPlayer) matchPlayer;
                            String name = API.getProfileHandler().getUsername(engineMatchPlayer.getUniqueId());
                            engineMatchPlayer.setName(name);
                        }
                    }

                    loadedMatches.put(newPage, new ArrayList<>(engineMatches));
                    endRequest(player);
                });
    }

    private void endRequest(Player player) {
        requesting = false;
        Bukkit.getScheduler().runTask(practiceEngine, () -> this.manualUpdate(player));
    }

    @Override
    public boolean onChangePage(Player player, int newPage) {
        return !requesting;
    }

    @Override
    public Map<Integer, Button> getGlobalButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        boolean nextPage = pages > 1 && getPage() < pages;
        boolean previousPage = getPage() > 1;
        for (int i : new int[]{2, 6, 18, 26, 38, 39, 40, 41, 42}) {
            if ((i == 39 && previousPage) || (i == 41 && nextPage)) {
                continue;
            }

            buttons.put(i, new GlassButton());
        }

        buttons.put(3, new ReverseOrderButton());
        buttons.put(4, new OnlyCompetitiveButton());
        buttons.put(5, new OnlyKitButton());

        buttons.put(8, new SearchPlayerButton(player));

        if (pages == 0) {
            buttons.put(22, new Button() {
                @Override
                public ItemStack getItem(Player player) {
                    return new ItemBuilder(Material.INK_SACK).setDurability(1)
                            .setName(CC.translateOrDefault(player, "match_history_menu_no_matches_title", "§c§lAucun Match"))
                            .setLore(
                                    CC.translateOrDefault(player, "match_history_menu_no_matches_line1", "§7Il n'y a aucun match"),
                                    CC.translateOrDefault(player, "match_history_menu_no_matches_line2", "§7à afficher")
                            ).toItemStack();
                }
            });
        }
        return buttons;
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        int page = getPage();
        if (!loadedMatches.containsKey(page)) {
            return buttons;
        }

        List<EngineMatch> matches = loadedMatches.get(page);
        for (int i = 0; i < matches.size(); i++) {
            int slot = (page - 1) * 21 + i;
            buttons.put(slot, new MatchHistoryButton(matches.get(i)));
        }

        return buttons;
    }

    @RequiredArgsConstructor
    private class MatchHistoryButton extends Button {
        private final EngineMatch match;

        @Override
        public ItemStack getItem(Player player) {
            ItemBuilder itemBuilder = new ItemBuilder(practiceEngine.getMatchHandler().getMatchOverviewItem(player, match));
            itemBuilder.addLoreLine(CC.translateOrDefault(player, "match_history_menu_click_details", "§6§l»§r §eCliquez-ici pour voir les détails"));
            Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
            if (profile.getRanks().hasPermission(RankWeight.RESP)) {
                itemBuilder.addLoreLine(CC.translateOrDefault(player, "match_history_menu_drop_manage", "§6§l»§r §eTouche-drop: §cGérer le match"));
            }
            return itemBuilder.toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
            if (profile.getRanks().hasPermission(RankWeight.SENIOR_MOD) && clickType == ClickType.DROP) {
                BukkitAPI.getMenuHandler().openMenu(player, new ManageMatchMenu(practiceEngine, match, MatchHistoryMenu.this));
                return;
            }

            BukkitAPI.getMenuHandler().openMenu(player, new MatchOverviewMenu(practiceEngine, match, MatchHistoryMenu.this));
        }
    }

    private class ReverseOrderButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.WATCH)
                    .setName(CC.translateOrDefault(player, "match_history_menu_order_title", "§6§lOrdre des matchs"))
                    .setLore(
                            CC.translateOrDefault(player, "match_history_menu_order_line1", "§7Permet de changer l'§aordre§7"),
                            CC.translateOrDefault(player, "match_history_menu_order_line2", "§7d'affichage des matchs"),
                            " ",
                            CC.translateOrDefault(player, "match_history_menu_order_ascending", " §8» {0}Ordre croissant", (reversed ? "§a" : "§7")),
                            CC.translateOrDefault(player, "match_history_menu_order_descending", " §8» {0}Ordre décroissant", (!reversed ? "§a" : "§7")),
                            " ",
                            CC.translateOrDefault(player, "match_history_menu_order_click", "§6§l»§r §eCliquez-ici pour changer l'ordre")
                    ).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            loadedMatches.clear();
            BukkitAPI.getMenuHandler().openMenu(player, new MatchHistoryMenu(oldMenu, profile, onlyKit, !reversed, onlyCompetition, targetSearch, season));
        }
    }

    private class OnlyCompetitiveButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.GOLD_AXE)
                    .setName(CC.translateOrDefault(player, "match_history_menu_competitive_title", "§6§lMatchs compétitifs"))
                    .setLore(
                            CC.translateOrDefault(player, "match_history_menu_competitive_line1", "§7Permet de §afiltrer§7 les matchs"),
                            CC.translateOrDefault(player, "match_history_menu_competitive_line2", "§7pour n'afficher que les matchs"),
                            CC.translateOrDefault(player, "match_history_menu_competitive_line3", "§7compétitifs"),
                            " ",
                            CC.translateOrDefault(player, "match_history_menu_competitive_show", " §8» {0}Afficher les matchs compétitifs", (onlyCompetition ? "§a" : "§7")),
                            CC.translateOrDefault(player, "match_history_menu_competitive_show_all", " §8» {0}Afficher tous les matchs", (!onlyCompetition ? "§a" : "§7")),
                            " ",
                            CC.translateOrDefault(player, "match_history_menu_competitive_click", "§6§l»§r §eCliquez-ici pour changer le filtre")
                    ).hideItemFlags().toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            loadedMatches.clear();
            BukkitAPI.getMenuHandler().openMenu(player, new MatchHistoryMenu(oldMenu, profile, onlyKit, reversed, !onlyCompetition, targetSearch, season));
        }
    }

    private class OnlyKitButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.HOPPER)
                    .setName(CC.translateOrDefault(player, "match_history_menu_filter_kit_title", "§6§lFiltrer par kit"))
                    .setLore(
                            CC.translateOrDefault(player, "match_history_menu_filter_kit_line1", "§7Permet de §afiltrer§7 les matchs"),
                            CC.translateOrDefault(player, "match_history_menu_filter_kit_line2", "§7pour n'afficher que les matchs"),
                            CC.translateOrDefault(player, "match_history_menu_filter_kit_line3", "§7avec un kit spécifique"),
                            " ",
                            CC.translateOrDefault(player, "match_history_menu_filter_kit_current", " §8» {0}",
                                    (onlyKit != null ? "§a" + onlyKit.getName() : CC.translateOrDefault(player, "match_history_menu_filter_kit_none", "§cAucun kit filtré"))),
                            " ",
                            CC.translateOrDefault(player, "match_history_menu_filter_kit_click", "§6§l»§r §eCliquez-ici pour changer le filtre")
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
                public List<String> getCustomStartLore(Player player) {
                    return List.of(
                            CC.translateOrDefault(player, "match_history_menu_kit_select_line1", "§7Permet de n'afficher que"),
                            CC.translateOrDefault(player, "match_history_menu_kit_select_line2", "§7ce kit dans l'historique.")
                    );
                }

                @Override
                public String getPrePaginatedTitle(Player player) {
                    return CC.translateOrDefault(player, "match_history_menu_filter_kit_menu_title", "Filtrer par kit");
                }

                @Override
                public void onClick(Player player, Kit kit) {
                    loadedMatches.clear();
                    BukkitAPI.getMenuHandler().openMenu(player, new MatchHistoryMenu(oldMenu, profile, kit, reversed, onlyCompetition, targetSearch, season));
                }
            });
        }
    }

    private class SearchPlayerButton extends AnvilButton {
        public SearchPlayerButton(Player player) {
            super(new ItemBuilder(Material.NAME_TAG)
                            .setName(CC.translateOrDefault(player, "match_history_menu_search_player_title", "§6§lRechercher un joueur"))
                            .setLore(
                                    CC.translateOrDefault(player, "match_history_menu_search_player_line1", "§7Permet de §afiltrer§7 les matchs"),
                                    CC.translateOrDefault(player, "match_history_menu_search_player_line2", "§7pour n'afficher que les matchs"),
                                    CC.translateOrDefault(player, "match_history_menu_search_player_line3", "§7avec un joueur spécifique"),
                                    " ",
                                    CC.translateOrDefault(player, "match_history_menu_search_player_current", " §8» {0}",
                                            (targetSearch != null ? "§a" + targetSearch : CC.translateOrDefault(player, "match_history_menu_search_player_none", "§cAucun joueur recherché"))),
                                    " ",
                                    CC.translateOrDefault(player, "match_history_menu_search_player_click", "§6§l»§r §eCliquez-ici pour rechercher un joueur")
                            ).toItemStack(),
                    CC.translateOrDefault(player, "match_history_menu_search_player_anvil_title", "Rechercher un joueur"),
                    "",
                    (otherPlayer, s) -> {
                        loadedMatches.clear();
                        BukkitAPI.getMenuHandler().openMenu(otherPlayer, new MatchHistoryMenu(oldMenu, profile, onlyKit, reversed, onlyCompetition, s, season));
                    }
            );
        }
    }
}
