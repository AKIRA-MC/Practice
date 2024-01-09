package fr.akiramc.practice.arena;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.command.CommandHandler;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.arena.collection.ArenaCollection;
import fr.akiramc.practice.arena.command.ArenaCommand;
import fr.akiramc.practice.arena.command.type.ArenaType;
import fr.akiramc.practice.kit.Kit;

import java.util.*;

public class EngineArenaHandler implements ArenaHandler {
    private final PracticeEngine practiceEngine;

    private final ArenaCollection arenaCollection;

    private final Map<String, Arena> arenas = new HashMap<>();

    public EngineArenaHandler(PracticeEngine practiceEngine) {
        this.practiceEngine = practiceEngine;

        this.arenaCollection = new ArenaCollection(practiceEngine);

        CommandHandler commandHandler = BukkitAPI.getCommandHandler();
        commandHandler.registerType(new ArenaType(this), Arena.class);
        commandHandler.registerCommandWithSubCommands(new ArenaCommand(practiceEngine, this));
    }

    @Override
    public Collection<Arena> getArenas() {
        return Collections.unmodifiableCollection(this.arenas.values());
    }

    @Override
    public EngineArena getArena(String name) {
        return (EngineArena) this.arenas.get(name);
    }

    @Override
    public void addArena(Arena arena) {
        this.arenas.put(arena.getName(), arena);
    }

    @Override
    public void removeArena(Arena arena) {
        this.arenas.remove(arena.getName());

        this.arenaCollection.deleteArena((EngineArena) arena).subscribe();
    }

    @Override
    public void saveArena(Arena arena) {
        this.arenaCollection.updateArena((EngineArena) arena).subscribe();
    }

    public void loadArenas() {
        this.arenaCollection.findAll(EngineArena.class).subscribe(engineArena -> this.arenas.put(engineArena.getName(), engineArena));
    }

    @Override
    public EngineArena getRandomArena(Kit kit) {
        List<Arena> arenas = new ArrayList<>(this.arenas.values());
        arenas.removeIf(arena -> !arena.getKits().contains(kit) || arena.getFreePosition() == null);
        if (arenas.isEmpty()) {
            return null;
        }

        Collections.shuffle(arenas);
        return (EngineArena) arenas.get(0);
    }
}
