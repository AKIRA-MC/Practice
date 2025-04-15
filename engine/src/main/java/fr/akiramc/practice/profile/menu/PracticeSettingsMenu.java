package fr.akiramc.practice.profile.menu;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.pagination.small.SmallPaginatedMenu;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.profile.data.ProfileData;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
public class PracticeSettingsMenu extends SmallPaginatedMenu {
    private final PracticeEngine practiceEngine;
    private final Menu oldMenu;

    @Override
    public String getPrePaginatedTitle(Player player) {
        return "Paramètres";
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(0, new EloTabButton());
        buttons.put(1, new RankedOnlyButton());
        buttons.put(2, new DuelRequestsButton());

        return buttons;
    }

    @Override
    public Menu getOldMenu() {
        return oldMenu;
    }

    private class EloTabButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            ProfileData profileData = practiceEngine.getProfileHandler().getProfileData(player.getUniqueId());
            boolean eloTab = profileData.getSettings().isEloTab();
            return new ItemBuilder(Material.EYE_OF_ENDER).setName("§6§lDisposition du Tab").setLore(
                    "§7Permet de modifier la disposition",
                    "§7de l'affichage du tab.",
                    " ",
                    " " + (eloTab ? "§8" : "§2") + "▪" + (eloTab ? "§7" : "§a") + " Affichage vanilla",
                    " " + (!eloTab ? "§8" : "§2") + "▪" + (!eloTab ? "§7" : "§a") + " Affichage des elos",
                    " ",
                    "§6§l»§r §eClique ici pour changer"
            ).toItemStack();
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            ProfileData profileData = practiceEngine.getProfileHandler().getProfileData(player.getUniqueId());
            profileData.getSettings().setEloTab(!profileData.getSettings().isEloTab());
            practiceEngine.getProfileHandler().saveProfileData(profileData);
            player.playSound(player.getLocation(), Sound.ORB_PICKUP, 1f, 1f);
        }
    }

    private class RankedOnlyButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            ProfileData profileData = practiceEngine.getProfileHandler().getProfileData(player.getUniqueId());
            boolean ranked = profileData.getSettings().isOnlyRanked();
            return new ItemBuilder(Material.DIAMOND_AXE).setName("§6§lMatchmaking").setLore(
                    "§7Permet de modifier votre",
                    "§7type de matchmaking.",
                    " ",
                    " " + (ranked ? "§8" : "§2") + "▪" + (ranked ? "§7" : "§a") + " Unranked Only",
                    " " + (!ranked ? "§8" : "§4") + "▪" + (!ranked ? "§7" : "§c") + " Ranked only",
                    " ",
                    "§6§l»§r §eClique ici pour changer"
            ).toItemStack();
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            ProfileData profileData = practiceEngine.getProfileHandler().getProfileData(player.getUniqueId());
            profileData.getSettings().setOnlyRanked(!profileData.getSettings().isOnlyRanked());
            practiceEngine.getProfileHandler().saveProfileData(profileData);
            player.playSound(player.getLocation(), Sound.ORB_PICKUP, 1f, 1f);
        }
    }

    private class DuelRequestsButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            ProfileData profileData = practiceEngine.getProfileHandler().getProfileData(player.getUniqueId());
            boolean duels = profileData.getSettings().isDuelRequests();
            return new ItemBuilder(Material.BOOK_AND_QUILL).setName("§6§lDuel Requests").setLore(
                    "§7Permet de modifier vos",
                    "§7demandes de duel.",
                    " ",
                    " " + (!duels ? "§8" : "§2") + "▪" + (!duels ? "§7" : "§a") + " Activés",
                    " " + (duels ? "§8" : "§4") + "▪" + (duels ? "§7" : "§c") + " Désactivés",
                    " ",
                    "§6§l»§r §eClique ici pour changer"
            ).toItemStack();
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            ProfileData profileData = practiceEngine.getProfileHandler().getProfileData(player.getUniqueId());
            profileData.getSettings().setDuelRequests(!profileData.getSettings().isDuelRequests());
            practiceEngine.getProfileHandler().saveProfileData(profileData);
            player.playSound(player.getLocation(), Sound.ORB_PICKUP, 1f, 1f);
        }
    }
}
