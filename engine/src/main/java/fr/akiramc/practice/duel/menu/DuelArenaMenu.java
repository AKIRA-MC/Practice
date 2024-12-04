package fr.akiramc.practice.duel.menu;

import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.arena.Arena;
import fr.akiramc.practice.arena.menu.AbstractArenaMenu;
import fr.akiramc.practice.duel.DuelHandler;
import fr.akiramc.practice.kit.Kit;
import fr.akiramc.practice.profile.PracticeProfile;
import org.bukkit.entity.Player;

public class DuelArenaMenu extends AbstractArenaMenu {
    private final PracticeProfile targetProfile;

    public DuelArenaMenu(PracticeEngine practiceEngine, PracticeProfile targetProfile, Kit kit, Menu oldMenu) {
        super(practiceEngine, kit, oldMenu);
        this.targetProfile = targetProfile;
    }

    @Override
    public boolean isValid(Arena arena) {
        return true;
    }

    @Override
    public void onClick(PracticeProfile profile, Player player, Arena arena) {
        DuelHandler duelHandler = practiceEngine.getDuelHandler();
        Player target = targetProfile.getPlayer();

        if (target == null) {
            player.sendMessage(CC.prefix("§cCe joueur n'est plus en ligne.", CC.AKIRA_PREFIX));
            return;
        }

        if (!duelHandler.isValid(player, target, true)) {
            return;
        }

        player.closeInventory();
        duelHandler.sendDuelRequest(player, target, kit, arena);
    }
}
