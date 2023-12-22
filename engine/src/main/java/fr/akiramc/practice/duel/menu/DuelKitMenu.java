package fr.akiramc.practice.duel.menu;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.practice.Practice;
import fr.akiramc.practice.kit.Kit;
import fr.akiramc.practice.kit.menu.AbstractKitMenu;
import fr.akiramc.practice.profile.PracticeProfile;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;

public class DuelKitMenu extends AbstractKitMenu {
    private final Player target;

    public DuelKitMenu(Menu oldMenu, Player target) {
        super(oldMenu);
        this.target = target;
    }

    @Override
    public boolean isShowKitPlayers() {
        return false;
    }

    @Override
    public boolean isValid(Kit kit) {
        return true;
    }

    @Override
    public void onClick(Player player, Kit kit) {
        if (!target.isOnline()) {
            player.sendMessage(CC.error("Ce joueur n'est plus en ligne."));
            return;
        }

        PracticeProfile profile = Practice.getProfileHandler().getProfile(target);
        if (profile.getMatch() != null || profile.getSpectatingMatch() != null) {
            player.sendMessage(CC.error("Ce joueur est déjà en match."));
            return;
        }

        BukkitAPI.getMenuHandler().openMenu(player, new DuelArenaMenu(target, kit, DuelKitMenu.this));
    }
}
