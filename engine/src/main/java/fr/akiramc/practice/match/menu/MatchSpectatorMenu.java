package fr.akiramc.practice.match.menu;

import fr.akiramc.bukkit.effect.entity.defaults.EngineHumanFakeEntity;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.pagination.small.SmallPaginatedMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.match.EngineMatch;
import fr.akiramc.practice.match.MatchPlayer;
import lombok.RequiredArgsConstructor;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.entity.Player;
import org.bukkit.entity.Zombie;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
public class MatchSpectatorMenu extends SmallPaginatedMenu {
    private final PracticeEngine practiceEngine;
    private final EngineMatch match;

    @Override
    public String getPrePaginatedTitle(Player player) {
        return CC.translateOrDefault(player, "match_spectator_menu_title", "Téléporteur");
    }

    @Override
    public boolean isAutoUpdate() {
        return true;
    }

    @Override
    public Map<Integer, Button> getGlobalButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        boolean nonePlayers = match.getReplayProcess() != null && match.getReplayProcess().getFakeEntities().values().stream().noneMatch(entity -> entity.getHealth() > 0);

        if (nonePlayers) {
            buttons.put(13, new Button() {
                @Override
                public ItemStack getItem(Player player) {
                    return new ItemBuilder(Material.INK_SACK).setDurability(1)
                            .setName(CC.translateOrDefault(player, "match_spectator_menu_no_player_title", "§c§lAucun Joueur"))
                            .setLore(
                                CC.translateOrDefault(player, "match_spectator_menu_no_player_line1", "§7Il n'y a aucun joueur"),
                                CC.translateOrDefault(player, "match_spectator_menu_no_player_line2", "§7à afficher")
                            ).toItemStack();
                }
            });
        }

        return buttons;
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        if (match.getReplayProcess() != null) {
            for (EngineHumanFakeEntity entity : match.getReplayProcess().getFakeEntities().values()) {
                if (entity.getHealth() > 0) {
                    buttons.put(buttons.size(), new SpectatorOfflineButton(entity));
                }
            }
        } else {
            for (MatchPlayer matchPlayer : match.getMatchPlayers()) {
                if (!matchPlayer.isDead()) {
                    buttons.put(buttons.size(), new SpectatorButton(matchPlayer));
                }
            }
        }
        return buttons;
    }

    @RequiredArgsConstructor
    private class SpectatorButton extends Button {
        private final MatchPlayer matchPlayer;

        @Override
        public ItemStack getItem(Player player) {
            MatchPlayer nullableMatchPlayer = match.getMatchPlayer(player.getUniqueId());
            ChatColor chatColor;
            if (nullableMatchPlayer != null && matchPlayer.getTeam().equals(nullableMatchPlayer.getTeam())) {
                chatColor = ChatColor.GREEN;
            } else if (nullableMatchPlayer != null) {
                chatColor = ChatColor.RED;
            } else if (matchPlayer.getTeam().equals(match.getTeamA())) {
                chatColor = ChatColor.GREEN;
            } else {
                chatColor = ChatColor.RED;
            }
            return new ItemBuilder(Material.SKULL_ITEM).setDurability(SkullType.PLAYER.ordinal()).setSkullOwner(matchPlayer.getName())
                    .setName(chatColor + matchPlayer.getName())
                    .setLore(
                            CC.translateOrDefault(player, "match_spectator_menu_teleport_line1", "§7Permet de te §btéléporter"),
                            CC.translateOrDefault(player, "match_spectator_menu_teleport_line2", "§7sur ce joueur"),
                            " ",
                            CC.translateOrDefault(player, "match_spectator_menu_teleport_click", "§6§l»§r §eClique pour te téléporter")
                    ).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            Player targetPlayer = matchPlayer.getPlayer();
            if (targetPlayer == null) {
                Zombie zombie = matchPlayer.getOfflinePlayerData().getZombie();
                if (zombie != null) {
                    player.teleport(zombie);
                }
            } else {
                player.teleport(targetPlayer);
            }
            player.closeInventory();
        }
    }

    @RequiredArgsConstructor
    private class SpectatorOfflineButton extends Button {
        private final EngineHumanFakeEntity entity;

        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.SKULL_ITEM).setDurability(SkullType.PLAYER.ordinal()).setSkullOwner(entity.getGameProfile().getName())
                    .setName(entity.getTeamPrefix() + entity.getGameProfile().getName())
                    .setLore(
                            CC.translateOrDefault(player, "match_spectator_menu_teleport_line1", "§7Permet de te §btéléporter"),
                            CC.translateOrDefault(player, "match_spectator_menu_teleport_line2", "§7sur ce joueur"),
                            " ",
                            CC.translateOrDefault(player, "match_spectator_menu_teleport_click", "§6§l»§r §eClique pour te téléporter")
                    ).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            player.teleport(entity.getLocation());
            player.closeInventory();
        }
    }
}
