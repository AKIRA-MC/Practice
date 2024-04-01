package fr.akiramc.practice.server.navigation;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.defaults.GlassMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.profile.PracticeProfile;
import fr.akiramc.practice.server.navigation.servers.GameServersMenu;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.rank.RankWeight;
import fr.akiramc.shared.server.ServerData;
import fr.akiramc.shared.server.ServerType;
import fr.akiramc.shared.server.bukkit.impl.practice.PracticeServerData;
import fr.akiramc.shared.server.bukkit.impl.uhc.UHCGameMode;
import fr.akiramc.shared.server.bukkit.impl.uhc.UHCServerData;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
public class ServerSelectorMenu extends GlassMenu {
    private final PracticeEngine practiceEngine;

    @Override
    public String getTitle(Player player) {
        return "Navigation";
    }

    @Override
    public Map<Integer, Button> getAllButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(12, new JJKButton());
        buttons.put(13, new PracticeButton());
        buttons.put(14, new SoonButton());

        buttons.put(21, new TargetButton());
        buttons.put(22, new WanoButton());
        buttons.put(23, new SoonButton());

        buttons.put(18, new HostCreationButton());

        buttons.put(39, new ReturnToCenterButton());
        buttons.put(40, new GameServersButton());
        buttons.put(41, new QuitButton());

        return buttons;
    }

    public static class SoonButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Heads.SOON.createItemStack(player)).setName("§8§lProchainement").setLore(
                    "§7Cette fonctionnalité n'est",
                    "§7pas encore disponible."
            ).toItemStack();
        }
    }

    private class ReturnToCenterButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Heads.LANTERN_2.createItemStack(player)).setName("§3§lRetour au Centre").setLore(
                    "§7Permet de retourner au",
                    "§7centre de la §acarte§f.",
                    " ",
                    CC.CLICK_ME
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player);
            if (practiceProfile.isInLobby()) {
                practiceProfile.teleportToSpawn();
            }
        }
    }

    private static class PracticeButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            int serversSize = API.getServerHandler().getServers(ServerType.BUKKIT).stream()
                    .filter(serverData -> serverData instanceof PracticeServerData)
                    .mapToInt(ServerData::getOnlinePlayers)
                    .sum();

            return new ItemBuilder(Material.BOW).setName("§c§lPractice").setLore(
                    "§7Permet de s'entraîner contre",
                    "§7d'autres §ejoueurs§7 dans des",
                    "§7combats §bPvP§7.",
                    " ",
                    "§8┃ §8Practice: §fSaison 1",
                    " §8» §7Kit Légendes (Rôles)",
                    " §8» §7Des dizaines de kits",
                    " §8» §7Des parties classés",
                    " §8» §7et bien plus...",
                    " ",
                    "§7Développé par §cRhodless",
                    " ",
                    " §8» §a" + serversSize + " §7joueurs en jeu",
                    " ",
                    "§f§l» §eCliquez-ici pour y accéder"
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            player.closeInventory();
            API.getServerHandler().sendPlayer(player.getUniqueId(), "Practice-1");
        }
    }

    private class GameServersButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            int playerCount = API.getServerHandler().getServers(ServerType.BUKKIT).stream()
                    .filter(serverData -> serverData instanceof UHCServerData)
                    .mapToInt(ServerData::getOnlinePlayers)
                    .sum();

            return new ItemBuilder(Heads.SPECIAL_CHEST.createItemStack(player)).setName("§6§lServeurs Publics").setLore(
                    "§7Permet de visualiser la liste",
                    "§7des serveurs publics.",
                    " ",
                    " §8» §a" + playerCount + " §7joueurs en jeu",
                    " ",
                    "§f§l» §eCliquez-ici pour y accéder"
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarSlot) {
            BukkitAPI.getMenuHandler().openMenu(player, new GameServersMenu(practiceEngine, ServerSelectorMenu.this,
                    uhcServerData -> true, "Serveurs Publics"));
        }
    }

    private static class HostCreationButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.COMMAND_MINECART).setName("§6§lCréer un Serveur").setLore(
                    "§8[§c?§8] §8Demande un grade §3Kyoto",
                    " ",
                    "§7Permet de créer un serveur §ahost",
                    "§7que vous pourrez §bpersonnaliser",
                    "§7de A à Z.",
                    " ",
                    CC.CLICK_ME
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarSlot) {
            Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
            if (!profile.getRanks().hasPermission(RankWeight.VIP + 1)) {
                player.sendMessage(CC.error("Vous devez être gradé pour pouvoir créer un serveur."));
                player.sendMessage(" §8» §fLien vers la §aBoutique: §bhttps://store.akiramc.fr/");
                playFail(player);
                return;
            }

            player.sendMessage(CC.error("Connectez-vous sur le §4Lobby §cpour créer un serveur."));
        }
    }

    private class JJKButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            int playerCount = API.getServerHandler().getServers(ServerType.BUKKIT).stream()
                    .filter(serverData -> serverData instanceof UHCServerData)
                    .map(serverData -> (UHCServerData) serverData)
                    .filter(uhcServerData -> uhcServerData.getGameMode() == UHCGameMode.JJK)
                    .mapToInt(ServerData::getOnlinePlayers)
                    .sum();

            return new ItemBuilder(Heads.GOJO.createItemStack(player)).setName("§6§lJujutsu Kaisen UHC").setLore(
                    "§7Rejoignez tous les §eserveurs",
                    "§7organisés par la §bcommunauté§7.",
                    " ",
                    "§8┃ §8Nouvelle version : §f2.0",
                    " §8» §7Refonte des rôles",
                    " §8» §7Novelles particularités",
                    " §8» §7Nouvelles mécaniques",
                    " §8» §7et bien plus...",
                    " ",
                    "§7Développé par §cRhodless",
                    " ",
                    " §8» §a" + playerCount + " §7joueurs en jeu",
                    " ",
                    CC.CLICK_ME
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarSlot) {
            BukkitAPI.getMenuHandler().openMenu(player, new GameServersMenu(
                    practiceEngine,
                    ServerSelectorMenu.this,
                    uhcServerData -> uhcServerData.getGameMode() == UHCGameMode.JJK,
                    "Jujutsu Kaisen UHC"
            ));
        }
    }

    private class WanoButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            int playerCount = API.getServerHandler().getServers(ServerType.BUKKIT).stream()
                    .filter(serverData -> serverData instanceof UHCServerData)
                    .map(serverData -> (UHCServerData) serverData)
                    .filter(uhcServerData -> uhcServerData.getGameMode() == UHCGameMode.WANO)
                    .mapToInt(ServerData::getOnlinePlayers)
                    .sum();

            return new ItemBuilder(Heads.LUFFY.createItemStack(player)).setName("§6§lWano UHC").setLore(
                    "§7Rejoignez tous les §eserveurs",
                    "§7organisés par la §bcommunauté§7.",
                    " ",
                    "§8┃ §8Ouverture du mode : §fWano",
                    " §8» §731 rôles et 5 empereurs",
                    " §8» §7Map custom et inédite",
                    " §8» §7Team de 5 joueurs",
                    " ",
                    "§7Développé par §cKrimKujo",
                    " ",
                    " §8» §a" + playerCount + " §7joueurs en jeu",
                    " ",
                    CC.CLICK_ME
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarSlot) {
            BukkitAPI.getMenuHandler().openMenu(player, new GameServersMenu(
                    practiceEngine,
                    ServerSelectorMenu.this,
                    uhcServerData -> uhcServerData.getGameMode() == UHCGameMode.WANO,
                    "Wano UHC"
            ));
        }
    }

    private static class QuitButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.INK_SACK).setDurability(1).setName("§c§lQuitter le Practice").setLore(
                    "§7Permet de quitter le serveur",
                    "§7et de retourner au §alobby§7.",
                    " ",
                    "§f§l» §eCliquez-ici pour y accéder"
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            player.closeInventory();
            player.kickPlayer("§cVous avez quitté le Practice avec succès.");
        }
    }

    private static class TargetButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Heads.TARGET.createItemStack(player)).setName("§6§lOne Shot").setLore(
                    "§7Combattez vous dans une arène",
                    "§7où vous one-shoterez vos",
                    "§7adversaires.",
                    " ",
                    CC.CLICK_ME
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            player.sendMessage("TODO");
        }
    }
}
