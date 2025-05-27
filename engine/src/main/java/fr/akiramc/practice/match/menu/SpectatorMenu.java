package fr.akiramc.practice.match.menu;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.button.GlassButton;
import fr.akiramc.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.kit.Kit;
import fr.akiramc.practice.kit.menu.SimpleKitMenu;
import fr.akiramc.practice.match.Match;
import fr.akiramc.practice.profile.PracticeProfile;
import fr.akiramc.shared.util.TimeUtil;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
public class SpectatorMenu extends PaginatedMenu {
    private final PracticeEngine practiceEngine;

    private Kit onlyKit = null;
    private boolean onlyCompetition = false;

    @Override
    public String getPrePaginatedTitle(Player player) {
        return CC.translateOrDefault(player, "spectator_menu_title", "Matches en cours");
    }

    @Override
    public boolean isAutoUpdate() {
        return true;
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        for (Match match : practiceEngine.getMatchHandler().getMatches()) {
            if (onlyCompetition && !match.isRanked()) {
                continue;
            }

            if (onlyKit != null && !match.getKit().equals(onlyKit)) {
                continue;
            }

            buttons.put(buttons.size(), new SpectatorButton(match));
        }

        return buttons;
    }

    @Override
    public Map<Integer, Button> getGlobalButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        boolean matchFound = false;
        for (Match match : practiceEngine.getMatchHandler().getMatches()) {
            if (onlyCompetition && !match.isRanked()) {
                continue;
            }

            if (onlyKit != null && !match.getKit().equals(onlyKit)) {
                continue;
            }

            matchFound = true;
            break;
        }

        if (!matchFound) {
            buttons.put(22, new Button() {
                @Override
                public ItemStack getItem(Player player) {
                    return new ItemBuilder(Material.INK_SACK).setDurability(1)
                            .setName(CC.translateOrDefault(player, "spectator_menu_no_match_title", "§c§lAucun Match"))
                            .setLore(
                                CC.translateOrDefault(player, "spectator_menu_no_match_line1", "§7Il n'y a aucun match"),
                                CC.translateOrDefault(player, "spectator_menu_no_match_line2", "§7à afficher")
                            ).toItemStack();
                }
            });
        }

        buttons.put(3, new OnlyCompetitiveButton());
        buttons.put(4, new GlassButton());
        buttons.put(5, new OnlyKitButton());

        return buttons;
    }

    @Override
    public int getGlassColor() {
        return 3;
    }

    private class OnlyKitButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.HOPPER)
                    .setName(CC.translateOrDefault(player, "spectator_menu_filter_kit_title", "§6§lFiltrer par kit"))
                    .setLore(
                        CC.translateOrDefault(player, "spectator_menu_filter_kit_line1", "§7Permet de §afiltrer§7 les matchs"),
                        CC.translateOrDefault(player, "spectator_menu_filter_kit_line2", "§7pour n'afficher que les matchs"),
                        CC.translateOrDefault(player, "spectator_menu_filter_kit_line3", "§7avec un kit spécifique"),
                        " ",
                        " §8» " + (onlyKit != null ? "§a" + onlyKit.getName() : CC.translateOrDefault(player, "spectator_menu_filter_kit_none", "§cAucun kit filtré")),
                        " ",
                        CC.translateOrDefault(player, "spectator_menu_filter_kit_click", "§6§l»§r §eCliquez-ici pour changer le filtre")
                    ).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            BukkitAPI.getMenuHandler().openMenu(player, new SimpleKitMenu(practiceEngine, SpectatorMenu.this) {
                @Override
                public boolean isValid(PracticeProfile profile, Player player, Kit kit) {
                    return true;
                }

                @Override
                public List<String> getCustomStartLore(Player player) {
                    return List.of(
                            CC.translateOrDefault(player, "spectator_menu_filter_kit_custom_line1", "§7Permet de n'afficher que"),
                            CC.translateOrDefault(player, "spectator_menu_filter_kit_custom_line2", "§7ce kit dans le menu"),
                            CC.translateOrDefault(player, "spectator_menu_filter_kit_custom_line3", "§7spectateur.")
                    );
                }

                @Override
                public String getPrePaginatedTitle(Player player) {
                    return CC.translateOrDefault(player, "spectator_menu_filter_kit_menu_title", "Filtrer par kit");
                }

                @Override
                public void onClick(Player player, Kit kit) {
                    onlyKit = kit;

                    BukkitAPI.getMenuHandler().openMenu(player, SpectatorMenu.this);
                }
            });
        }
    }

    private class OnlyCompetitiveButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.GOLD_AXE)
                    .setName(CC.translateOrDefault(player, "spectator_menu_filter_competitive_title", "§6§lMatchs compétitifs"))
                    .setLore(
                        CC.translateOrDefault(player, "spectator_menu_filter_competitive_line1", "§7Permet de §afiltrer§7 les matchs"),
                        CC.translateOrDefault(player, "spectator_menu_filter_competitive_line2", "§7pour n'afficher que les matchs"),
                        CC.translateOrDefault(player, "spectator_menu_filter_competitive_line3", "§7compétitifs"),
                        " ",
                        " §8» " + (onlyCompetition ? "§a" : "§7") + CC.translateOrDefault(player, "spectator_menu_filter_competitive_show", "Afficher les matchs compétitifs"),
                        " §8» " + (!onlyCompetition ? "§a" : "§7") + CC.translateOrDefault(player, "spectator_menu_filter_competitive_show_all", "Afficher tous les matchs"),
                        " ",
                        CC.translateOrDefault(player, "spectator_menu_filter_competitive_click", "§6§l»§r §eCliquez-ici pour changer le filtre")
                    ).hideItemFlags().toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            onlyCompetition = !onlyCompetition;
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }

    @RequiredArgsConstructor
    private class SpectatorButton extends Button {
        private final Match match;

        @Override
        public ItemStack getItem(Player player) {
            String type = match.isRanked() ? 
                CC.translateOrDefault(player, "spectator_menu_match_ranked", "§cRanked") : 
                CC.translateOrDefault(player, "spectator_menu_match_unranked", "§aUnranked");
            ItemBuilder itemBuilder = new ItemBuilder(match.getKit().getIconStack(player)).setName("§6§l" + match.getKit().getName()).hideItemFlags();
            List<String> lore = new ArrayList<>(List.of(
                    " ",
                    CC.translateOrDefault(player, "spectator_menu_match_info_header", "§6┃ §f§lInformations:"),
                    " §e▪ §f" + CC.translateOrDefault(player, "spectator_menu_match_type", "Type: {0}", type),
                    " §e▪ §f" + CC.translateOrDefault(player, "spectator_menu_match_players", "Joueurs: §e{0}", String.valueOf(match.getMatchPlayers().size())),
                    " §e▪ §f" + CC.translateOrDefault(player, "spectator_menu_match_duration", "Durée: §e{0}", TimeUtil.niceTime(match.getDuration())),
                    " §e▪ §f" + CC.translateOrDefault(player, "spectator_menu_match_arena", "Arène: §e{0}", match.getArena().getFormattedName()),
                    " "
            ));
            if (match.isFFA()) {
                lore.add(CC.translateOrDefault(player, "spectator_menu_match_players_header", "§2┃ §f§lJoueurs:"));
                match.getMatchPlayers().forEach(matchPlayer -> lore.add(" §a▪ §f" + matchPlayer.getName()));
            } else {
                lore.add(CC.translateOrDefault(player, "spectator_menu_match_team_a_header", "§2┃ §a§lTeam A:"));
                match.getTeamA().getMatchPlayers().forEach(matchPlayer -> lore.add(" §a▪ §f" + matchPlayer.getName()));
                lore.add(" ");
                lore.add(CC.translateOrDefault(player, "spectator_menu_match_team_b_header", "§4┃ §c§lTeam B:"));
                match.getTeamB().getMatchPlayers().forEach(matchPlayer -> lore.add(" §c▪ §f" + matchPlayer.getName()));
            }
            lore.add(" ");
            lore.add(CC.translate(player, "click_me"));

            if (match.isRanked()) {
                itemBuilder.addEnchant(Enchantment.DURABILITY, 1);
            }

            ItemStack itemStack = itemBuilder.setLore(lore).toItemStack();
            if (itemStack.getType() == Material.GOLDEN_APPLE && match.isRanked()) {
                itemStack.removeEnchantment(Enchantment.DURABILITY);
                itemStack.setDurability((short) 1);
            }
            return itemStack;
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());
            if (!practiceProfile.isInLobby() && !practiceProfile.isSpectating()) {
                player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "spectator_menu_cannot_join_ingame", "§cVous ne pouvez pas rejoindre un match en étant en jeu."));
                return;
            }

            if (match == null) {
                player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "spectator_menu_player_not_ingame", "§cCe joueur n'est pas en jeu."));
                return;
            }

            if (practiceProfile.isSpectating()) {
                Match spectatingMatch = practiceProfile.getSpectatingMatch();
                spectatingMatch.removeSpectator(practiceProfile, true);
            }

            match.addSpectator(practiceProfile);
        }
    }
}
