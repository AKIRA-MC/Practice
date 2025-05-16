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
import fr.akiramc.shared.profile.practice.PracticeSeason;
import fr.akiramc.shared.util.TimeUtil;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.*;

@RequiredArgsConstructor
public class SpectatorMenu extends PaginatedMenu {
    private final PracticeEngine practiceEngine;

    private Kit onlyKit = null;
    private boolean onlyCompetition = false;

    @Override
    public String getPrePaginatedTitle(Player player) {
        return "Matches en cours";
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
                    return new ItemBuilder(Material.INK_SACK).setDurability(1).setName("§c§lAucun Match").setLore(
                            "§7Il n'y a aucun match",
                            "§7à afficher"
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
            return new ItemBuilder(Material.HOPPER).setName("§6§lFiltrer par kit").setLore(
                    "§7Permet de §afiltrer§7 les matchs",
                    "§7pour n'afficher que les matchs",
                    "§7avec un kit spécifique",
                    " ",
                    " §8» " + (onlyKit != null ? "§a" + onlyKit.getName() : "§cAucun kit filtré"),
                    " ",
                    "§6§l»§r §eCliquez-ici pour changer le filtre"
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
                public List<String> getCustomStartLore() {
                    return List.of(
                            "§7Permet de n'afficher que",
                            "§7ce kit dans le menu",
                            "§7spectateur."
                    );
                }

                @Override
                public String getPrePaginatedTitle(Player player) {
                    return "Filtrer par kit";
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
            return new ItemBuilder(Material.GOLD_AXE).setName("§6§lMatchs compétitifs").setLore(
                    "§7Permet de §afiltrer§7 les matchs",
                    "§7pour n'afficher que les matchs",
                    "§7compétitifs",
                    " ",
                    " §8» " + (onlyCompetition ? "§a" : "§7") + "Afficher les matchs compétitifs",
                    " §8» " + (!onlyCompetition ? "§a" : "§7") + "Afficher tous les matchs",
                    " ",
                    "§6§l»§r §eCliquez-ici pour changer le filtre"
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
            String type = match.isRanked() ? "§cRanked" : "§aUnranked";
            ItemBuilder itemBuilder = new ItemBuilder(match.getKit().getIconStack(player)).setName("§6§l" + match.getKit().getName()).hideItemFlags();
            long currentTime = System.currentTimeMillis();
            List<String> lore = new ArrayList<>(List.of(
                    " ",
                    "§6┃ §f§lInformations:",
                    " §e▪ §fType: " + type,
                    " §e▪ §fJoueurs: §e" + match.getMatchPlayers().size(),
                    " §e▪ §fDurée: §e" + TimeUtil.niceTime(match.getDuration()),
                    " §e▪ §fArène: §e" + match.getArena().getFormattedName(),
                    " "
            ));
            if (match.isFFA()) {
                lore.add("§2┃ §f§lJoueurs:");
                match.getMatchPlayers().forEach(matchPlayer -> lore.add(" §a▪ §f" + matchPlayer.getName()));
            } else {
                lore.add("§2┃ §a§lTeam A:");
                match.getTeamA().getMatchPlayers().forEach(matchPlayer -> lore.add(" §a▪ §f" + matchPlayer.getName()));
                lore.add(" ");
                lore.add("§4┃ §c§lTeam B:");
                match.getTeamB().getMatchPlayers().forEach(matchPlayer -> lore.add(" §c▪ §f" + matchPlayer.getName()));
            }
            lore.add(" ");
            lore.add(CC.CLICK_ME);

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
                player.sendMessage(CC.prefix("§cVous ne pouvez pas rejoindre un match en étant en jeu.", CC.AKIRA_PREFIX));
                return;
            }

            if (match == null) {
                player.sendMessage(CC.prefix("§cCe joueur n'est pas en jeu.", CC.AKIRA_PREFIX));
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
