package fr.akiramc.practice.server.navigation.servers;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.utils.HostPriority;
import fr.akiramc.shared.API;
import fr.akiramc.shared.server.ServerData;
import fr.akiramc.shared.server.ServerType;
import fr.akiramc.shared.server.bukkit.impl.uhc.UHCServerData;
import fr.akiramc.shared.util.TimeUtil;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

@RequiredArgsConstructor
public class GameServersMenu extends PaginatedMenu {
    private final PracticeEngine practiceEngine;

    private final Menu oldMenu;
    private final Predicate<UHCServerData> filter;
    private final String name;

    @Override
    public String getPrePaginatedTitle(Player player) {
        return name;
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        List<UHCServerData> list = new ArrayList<>();
        for (ServerData serverData : API.getServerHandler().getServers(ServerType.BUKKIT)) {
            if (serverData instanceof UHCServerData uhcServerData) {
                if (uhcServerData.getHostUniqueId() == null) {
                    continue;
                }

                if (filter.test(uhcServerData)) {
                    list.add(uhcServerData);
                }
            }
        }

        List<UHCServerData> uhcServers = HostPriority.getOrderedServers(list);
        if (uhcServers.isEmpty()) {
            buttons.put(10, new Button() {
                @Override
                public ItemStack getItem(Player player) {
                    return new ItemBuilder(Material.INK_SACK).setDurability(1).setName("§c§lAucun Serveur").setLore(
                            "§7Il n'y a actuellement aucun",
                            "§7serveur lancé."
                    ).toItemStack();
                }
            });
        } else {
            for (UHCServerData uhcServer : uhcServers) {
                buttons.put(buttons.size(), new GameServerButton(uhcServer));
            }
        }

        return buttons;
    }

    @Override
    public Menu getOldMenu() {
        return oldMenu;
    }

    @Override
    public boolean isAutoUpdate() {
        return true;
    }

    @RequiredArgsConstructor
    private class GameServerButton extends Button {
        private final UHCServerData uhcServer;

        @Override
        public ItemStack getItem(Player player) {
            HostPriority priority = HostPriority.getPriority(uhcServer);

            List<String> lore = new ArrayList<>();
            if (uhcServer.isPrivateServer()) {
                lore.add("§8Ce serveur est §cPrivé");
            }
            lore.add("§8Mode de jeu: §6" + uhcServer.getGameMode().getCustomName());
            lore.add(" ");
            lore.add("§8┃ Informations:");
            lore.add(" §8» §7Host: §e§l" + uhcServer.getHostName());
            lore.add(" §8» §7Nom: §6" + uhcServer.getCustomName());
            lore.add(" §8» §7État : " + priority.getName());
            lore.add(" §8» §7Joueurs: §a§l" + uhcServer.getOnlinePlayers() + "§a/§l" + uhcServer.getMaxPlayers());
            lore.add(" ");
            lore.add("§8┃ Game:");
            if (uhcServer.getGameDuration() > 0) {
                lore.add(" §8» §7Durée: §e" + TimeUtil.niceTime(uhcServer.getGameDuration()));
            }
            lore.add(" §8» §7PvP: §e" + TimeUtil.niceTime(uhcServer.getTimeUntilPvP()));
            lore.add(" §8» §7Bordure: §e" + TimeUtil.niceTime(uhcServer.getTimeUntilBorder()));
            lore.add(" §8» §7Taille: §a±" + uhcServer.getBorderSize());
            lore.add(" ");
            lore.add("§8┃ Scénarios:");
            if (uhcServer.getScenarios().isEmpty()) {
                lore.add(" §8» §7§oAucun scénario activé");
            } else {
                uhcServer.getScenarios().stream()
                        .limit(4)
                        .forEach(scenario -> lore.add(" §8» §7" + scenario));
                if (uhcServer.getScenarios().size() > 4) {
                    lore.add(" §8» §7§oet " + (uhcServer.getScenarios().size() - 4) + " autres");
                }
            }
            lore.add(" ");

            lore.add("§f§l» §eCliquez-ici pour rejoindre");

            return new ItemBuilder(priority.getItem(player)).setName("§6§lHOST-" + uhcServer.getServerId().substring(0, 6))
                    .setAmount(uhcServer.getOnlinePlayers()).setLore(lore).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarSlot) {
            practiceEngine.getServerHandler().attemptGameConnection(uhcServer, player);
        }
    }
}
