package fr.akiramc.practice.match.menu;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.button.BackButton;
import fr.akiramc.bukkit.menu.button.DisplayButton;
import fr.akiramc.bukkit.menu.button.GlassButton;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.arena.EngineArenaPosition;
import fr.akiramc.practice.match.EngineMatch;
import fr.akiramc.practice.match.Match;
import fr.akiramc.practice.match.MatchPlayer;
import fr.akiramc.practice.match.MatchTeam;
import fr.akiramc.practice.profile.PracticeProfile;
import fr.akiramc.practice.replay.MatchReplay;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
public class MatchOverviewMenu extends Menu {
    private final PracticeEngine practiceEngine;

    private final Match match;
    private final Menu oldMenu;

    @Override
    public String getTitle(Player player) {
        return "Match " + match.getId();
    }

    @Override
    public Map<Integer, Button> getButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(4, new MatchInformationButton());

        buttons.put(8, new ReplayButton());

        MatchTeam winningTeam = match.getWinningTeam();
        for (int i = 0, j = 10; i < winningTeam.getMatchPlayers().size(); i++, j++) {
            j = createSemiPaginated(buttons, winningTeam, i, j);
        }

        MatchTeam losingTeam = match.getLosingTeam();
        for (int i = 0, j = 14; i < losingTeam.getMatchPlayers().size(); i++, j++) {
            j = createSemiPaginated(buttons, losingTeam, i, j);
        }

        buttons.put(2, new DisplayButton(new ItemBuilder(Material.INK_SACK).setDurability(10).setName("§aGagnant").toItemStack()));
        buttons.put(6, new DisplayButton(new ItemBuilder(Material.INK_SACK).setDurability(8).setName("§cPerdant").toItemStack()));

        for (int i = 0; i < size(buttons); i++) {
            if (!buttons.containsKey(i)) {
                buttons.put(i, new GlassButton(7));
            }
        }

        if (oldMenu != null) {
            buttons.put(0, new BackButton(oldMenu));
        }

        return buttons;
    }

    private int createSemiPaginated(Map<Integer, Button> buttons, MatchTeam winningTeam, int i, int j) {
        if (i != 0 && i % 3 == 0) {
            j += 6;
            buttons.put(j + 1, new GlassButton(8));
            buttons.put(j + 2, new GlassButton(8));
        } else if (winningTeam.getMatchPlayers().size() == 1) {
            j++;
            buttons.put(j - 1, new GlassButton(8));
            buttons.put(j + 1, new GlassButton(8));
        }

        buttons.put(j, new MatchPlayerButton(winningTeam.getMatchPlayers().get(i)));

        return j;
    }

    public class MatchInformationButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return practiceEngine.getMatchHandler().getMatchOverviewItem(player, match);
        }
    }

    @RequiredArgsConstructor
    private class MatchPlayerButton extends Button {
        private final MatchPlayer matchPlayer;

        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.SKULL_ITEM).setDurability(SkullType.PLAYER.ordinal()).setLore(
                    "§7Permet d'afficher les",
                    "§7détails de ce joueur.",
                    " ",
                    "§6§l»§r §eVoir les détails"
            ).setName("§6§l" + matchPlayer.getName()).setSkullOwner(matchPlayer.getName()).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            BukkitAPI.getMenuHandler().openMenu(player, new MatchOverviewPlayerMenu(match, matchPlayer, MatchOverviewMenu.this));
        }
    }

    private class ReplayButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.GREEN_RECORD).setName("§6§lReplay").setLore(
                    "§7Permet de regarder le replay",
                    "§7de ce match.",
                    " ",
                    "§6§l»§r §eCliquez-ici pour y accéder"
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            player.closeInventory();

            PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());
            if (!practiceProfile.isInLobby()) {
                player.sendMessage(CC.prefix("§cVous ne pouvez pas spectate un match en dehors du lobby.", CC.AKIRA_PREFIX));
                return;
            }

            practiceEngine.getReplayHandler().exists(match.getUniqueId(), exists -> {
                if (!exists) {
                    player.sendMessage(CC.prefix("§cLe replay de ce match n'existe pas.", CC.AKIRA_PREFIX));
                    return;
                }

                practiceEngine.getReplayHandler().loadReplay(match.getUniqueId(), replay -> {
                    if (match.getArena() == null) {
                        player.sendMessage(CC.prefix("§cL'arène de ce match n'existe pas.", CC.AKIRA_PREFIX));
                        return;
                    }

                    EngineArenaPosition position = (EngineArenaPosition) match.getArena().getFreePosition();
                    if (position == null) {
                        player.sendMessage(CC.prefix("§cIl n'y a pas de position libre pour regarder le replay.", CC.AKIRA_PREFIX));
                        return;
                    }

                    Bukkit.getScheduler().runTask(practiceEngine, () -> {
                        if (!practiceProfile.isInLobby()) {
                            player.sendMessage(CC.prefix("§cVous ne pouvez pas spectate un match en dehors du lobby.", CC.AKIRA_PREFIX));
                            return;
                        }

                        practiceProfile.setLastDuelKit(null);
                        practiceProfile.setLastDuelUniqueId(null);
                        practiceProfile.clearQueues();

                        new MatchReplay(practiceEngine, (EngineMatch) match, position, replay, player);
                    });
                });
            });
        }
    }
}
