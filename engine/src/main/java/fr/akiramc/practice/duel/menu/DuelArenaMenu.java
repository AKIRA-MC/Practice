package fr.akiramc.practice.duel.menu;

import fr.akiramc.bukkit.BukkitAPI;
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
    public void onClick(PracticeProfile profile, Player player, Arena arena, int bestOf) {
        DuelHandler duelHandler = practiceEngine.getDuelHandler();
        Player target = targetProfile.getPlayer();
        boolean randomArena = arena == null;

        if (randomArena) {
            arena = practiceEngine.getArenaHandler().getRandomArena(kit);
        }

        if (bestOf == -1) {
            if (profile.hasPrime(player)) {
                BukkitAPI.getMenuHandler().openMenu(player, new BestOfMatchMenu(practiceEngine, targetProfile, arena, this, randomArena));
                return;
            } else {
                bestOf = 1;
            }
        }

        if (target == null) {
            player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "duel_player_offline", "§cCe joueur n'est plus en ligne."));
            return;
        }

        if (!duelHandler.isValid(player, target, true)) {
            return;
        }

        player.closeInventory();
        duelHandler.sendDuelRequest(player, target, kit, arena, bestOf, randomArena);
    }
}
