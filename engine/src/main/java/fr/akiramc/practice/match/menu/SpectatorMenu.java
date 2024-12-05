package fr.akiramc.practice.match.menu;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.practice.PracticeEngine;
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

    @Override
    public String getPrePaginatedTitle(Player player) {
        return "Matchs en cours";
    }

    @Override
    public boolean isAutoUpdate() {
        return true;
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        for (Match match : practiceEngine.getMatchHandler().getMatches()) {
            buttons.put(buttons.size(), new SpectatorButton(match));
        }

        return buttons;
    }

    @Override
    public Map<Integer, Button> getGlobalButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        if (practiceEngine.getMatchHandler().getMatches().isEmpty()) {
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

    @RequiredArgsConstructor
    private class SpectatorButton extends Button {
        private final Match match;

        @Override
        public ItemStack getItem(Player player) {
            String type = match.isRanked() ? "§cRanked" : "§aUnranked";
            ItemBuilder itemBuilder = new ItemBuilder(match.getKit().getIconStack(player)).setName("§6§l" + match.getKit().getName()).hideItemFlags();
            List<String> lore = new ArrayList<>(List.of(
                    " ",
                    "§8┃ Informations:",
                    " §8» §7Type: " + type,
                    " §8» §7Joueurs: §e" + match.getMatchPlayers().size(),
                    " §8» §7Durée: §e" + TimeUtil.niceTime(match.getDuration()),
                    " §8» §7Arène: §e" + match.getArena().getFormattedName(),
                    " "
            ));
            if (match.isFFA()) {
                lore.add("§8┃ §aJoueurs:");
                match.getMatchPlayers().forEach(matchPlayer -> lore.add(" §8» §7" + matchPlayer.getName()));
            } else {
                lore.add("§8┃ §aTeam A:");
                match.getTeamA().getMatchPlayers().forEach(matchPlayer -> lore.add(" §8» §7" + matchPlayer.getName()));
                lore.add(" ");
                lore.add("§8┃ §cTeam B:");
                match.getTeamB().getMatchPlayers().forEach(matchPlayer -> lore.add(" §8» §7" + matchPlayer.getName()));
            }
            lore.add(" ");
            lore.add(CC.CLICK_ME);

            if (match.isRanked()) {
                itemBuilder.addEnchant(Enchantment.DURABILITY, 1);
            }

            return itemBuilder.setLore(lore).toItemStack();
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
