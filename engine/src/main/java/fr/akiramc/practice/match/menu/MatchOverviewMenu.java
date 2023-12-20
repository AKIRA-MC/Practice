package fr.akiramc.practice.match.menu;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.button.BackButton;
import fr.akiramc.bukkit.menu.button.DisplayButton;
import fr.akiramc.bukkit.menu.button.GlassButton;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.practice.match.Match;
import fr.akiramc.practice.match.MatchPlayer;
import fr.akiramc.practice.match.MatchTeam;
import fr.akiramc.shared.util.TimeUtil;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.*;

@RequiredArgsConstructor
public class MatchOverviewMenu extends Menu {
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

        int size = buttons.size() + (oldMenu == null ? 9 : 18);
        for (int i = 0; i < size; i++) {
            if (!buttons.containsKey(i)) {
                buttons.put(i, new GlassButton(7));
            }
        }

        if (oldMenu != null) {
            buttons.put(buttons.size() - 5, new BackButton(oldMenu));
        }

        return buttons;
    }

    private int createSemiPaginated(Map<Integer, Button> buttons, MatchTeam winningTeam, int i, int j) {
        if (i != 0 && i % 3 == 0) {
            j += 7;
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

    private class MatchInformationButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            List<String> lore = new ArrayList<>(Arrays.asList(
                    " ",
                    "§8┃ §7Informations :",
                    " §8» §7Date : §e" + TimeUtil.formatDate(match.getStartTime()),
                    " §8» §7Kit : §e" + match.getKit().getName(),
                    " §8» §7Arène : §e" + match.getArena().getName(),
                    " §8» §7Durée : §e" + TimeUtil.niceTimeOM(match.getDuration()),
                    " ",
                    "§8┃ §aGagnant :"
            ));
            match.getWinningTeam().getMatchPlayers().forEach(matchPlayer -> lore.add(" §8» §7" + matchPlayer.getName()));

            lore.add(" ");
            lore.add("§8┃ §cPerdant :");
            match.getLosingTeam().getMatchPlayers().forEach(matchPlayer -> lore.add(" §8» §7" + matchPlayer.getName()));
            lore.add(" ");

            return new ItemBuilder(match.getKit().getIconStack()).setName("§e§lMatch " + match.getId()).setLore(lore).toItemStack();
        }
    }

    @RequiredArgsConstructor
    private class MatchPlayerButton extends Button {
        private final MatchPlayer matchPlayer;

        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.SKULL_ITEM).setDurability(SkullType.PLAYER.ordinal()).setLore(
                    " ",
                    "§8┃ §7Dégâts :",
                    "§8» §7Dégâts infligés : §c" + matchPlayer.getDamageDealt() + "§4❤",
                    "§8» §7Dégâts reçus : §c" + matchPlayer.getDamageTaken() + "§4❤",
                    " ",
                    "§6§l» §eVoir l'inventaire et les statistiques"
            ).setName("§6§l" + matchPlayer.getName()).setSkullOwner(matchPlayer.getName()).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            BukkitAPI.getMenuHandler().openMenu(player, new MatchOverviewPlayerMenu(match, matchPlayer, MatchOverviewMenu.this));
        }
    }
}
