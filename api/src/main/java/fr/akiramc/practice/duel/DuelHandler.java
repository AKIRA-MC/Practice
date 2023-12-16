package fr.akiramc.practice.duel;

import fr.akiramc.practice.arena.Arena;
import fr.akiramc.practice.kit.Kit;
import org.bukkit.entity.Player;

public interface DuelHandler {
    void sendDuelRequest(Player player, Player target, Kit kit, Arena arena);

    boolean isValid(Player sender, Player target);
}
