package fr.akiramc.practice.arena.command.type;

import fr.akiramc.bukkit.command.parameter.PType;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.practice.arena.Arena;
import fr.akiramc.practice.arena.EngineArenaHandler;
import lombok.RequiredArgsConstructor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
public class ArenaType implements PType<Arena> {
    private final EngineArenaHandler arenaHandler;

    @Override
    public Arena transform(CommandSender sender, String string) {
        Arena arena = arenaHandler.getArena(string);

        if (arena == null) {
            if (sender instanceof Player player) {
                player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "arena_not_found", "§cCette arène n'existe pas."));
            }
            return null;
        }

        return arena;
    }

    @Override
    public List<String> complete(Player sender, String source) {
        List<String> completions = new ArrayList<>();

        for (Arena arena : arenaHandler.getArenas()) {
            if (arena.getName().toLowerCase().startsWith(source.toLowerCase())) {
                completions.add(arena.getName());
            }
        }

        return (completions);
    }
}
