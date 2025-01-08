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
    public List<String> getCustomStartLore() {
        return List.of(
                "§7Permet de choisir ce kit",
                "§7pour le duel."
        );
    }

    @Override
    public void onClick(Player player, Kit kit) {
        if (targetProfile.getPlayer() == null) {
            player.sendMessage(CC.prefix("§cCe joueur n'est plus en ligne.", CC.AKIRA_PREFIX));
            return;
        }

        if (targetProfile.getMatch() != null || targetProfile.getSpectatingMatch() != null) {
            player.sendMessage(CC.prefix("§cCe joueur est déjà en match.", CC.AKIRA_PREFIX));
            return;
        }

        BukkitAPI.getMenuHandler().openMenu(player, new DuelArenaMenu(practiceEngine, targetProfile, kit, DuelKitMenu.this));
    }

    @Override
    public String getPrePaginatedTitle(Player player) {
        return "Duel " + targetProfile.getDisplayName();
    }
}
