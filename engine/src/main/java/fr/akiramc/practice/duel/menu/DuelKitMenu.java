package fr.akiramc.practice.duel.menu;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.kit.Kit;
import fr.akiramc.practice.kit.menu.SimpleKitMenu;
import fr.akiramc.practice.profile.PracticeProfile;
import org.bukkit.entity.Player;

import java.util.List;

public class DuelKitMenu extends SimpleKitMenu {
    private final PracticeProfile targetProfile;

    public DuelKitMenu(PracticeEngine practiceEngine, Menu oldMenu, PracticeProfile targetProfile) {
        super(practiceEngine, oldMenu);
        this.targetProfile = targetProfile;
    }

    @Override
    public boolean isValid(PracticeProfile profile, Player player, Kit kit) {
        return true;
    }

    @Override
    public List<String> getCustomStartLore(Player player) {
        return List.of(
                CC.translateOrDefault(player, "duel_kit_lore_1", "§7Permet de choisir ce kit"),
                CC.translateOrDefault(player, "duel_kit_lore_2", "§7pour le duel.")
        );
    }

    @Override
    public void onClick(Player player, Kit kit) {
        if (targetProfile.getPlayer() == null) {
            player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "duel_player_offline", "§cCe joueur n'est plus en ligne."));
            return;
        }

        if (targetProfile.getMatch() != null || targetProfile.getSpectatingMatch() != null) {
            player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "duel_target_in_match", "§cCe joueur est déjà en match."));
            return;
        }

        BukkitAPI.getMenuHandler().openMenu(player, new DuelArenaMenu(practiceEngine, targetProfile, kit, DuelKitMenu.this));
    }

    @Override
    public String getPrePaginatedTitle(Player player) {
        return CC.translateOrDefault(player, "duel_menu_title", "Duel {0}", targetProfile.getDisplayName());
    }
}
