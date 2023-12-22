package fr.akiramc.practice.duel.menu;

import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.practice.Practice;
import fr.akiramc.practice.arena.Arena;
import fr.akiramc.practice.arena.menu.AbstractArenaMenu;
import fr.akiramc.practice.duel.DuelHandler;
import fr.akiramc.practice.kit.Kit;
import org.bukkit.entity.Player;

public class DuelArenaMenu extends AbstractArenaMenu {
    private final Player target;

    public DuelArenaMenu(Player target, Kit kit, Menu oldMenu) {
        super(kit, oldMenu);
        this.target = target;
    }

    @Override
    public boolean isValid(Arena arena) {
        return true;
    }

    @Override
    public void onClick(Player player, Arena arena) {
        DuelHandler duelHandler = Practice.getDuelHandler();

        if (!duelHandler.isValid(player, target, true)) {
            return;
        }

        player.closeInventory();
        duelHandler.sendDuelRequest(player, target, kit, arena);
    }
}
