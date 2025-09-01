package fr.akiramc.practice.arena;

import com.github.retrooper.packetevents.util.Vector3i;
import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.command.CommandHandler;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.arena.collection.ArenaCollection;
import fr.akiramc.practice.arena.command.ArenaCommand;
import fr.akiramc.practice.arena.command.type.ArenaType;
import fr.akiramc.practice.arena.task.ArenaPositionTask;
import fr.akiramc.practice.kit.Kit;
import fr.akiramc.practice.match.task.ArenaCreatorTask;
import lombok.Getter;
import lombok.Setter;

import java.util.*;

@Getter
public class EngineArenaHandler implements ArenaHandler {
    public static final Random RANDOM = new Random();

    private final PracticeEngine practiceEngine;

    private final ArenaCollection arenaCollection;

    private final Map<String, Arena> arenas = new HashMap<>();

    private final Map<Vector3i, EngineArenaPosition> arenaChunks = new HashMap<>();

    public EngineArenaHandler(PracticeEngine practiceEngine) {
        this.practiceEngine = practiceEngine;

        this.arenaCollection = new ArenaCollection(practiceEngine);

        this.arenaCollection.findAll(EngineArena.class).subscribe(engineArena -> this.arenas.put(engineArena.getName(), engineArena), throwable -> {
            practiceEngine.getLogger().warning("Failed to load arena an arena: " + throwable.getMessage());
        }, () -> {
            new ArenaCreatorTask(practiceEngine, this);
        });

        CommandHandler commandHandler = BukkitAPI.getCommandHandler();
        commandHandler.registerType(new ArenaType(this), Arena.class);
        commandHandler.registerCommandWithSubCommands(new ArenaCommand(practiceEngine, this));

        new ArenaPositionTask(practiceEngine, this);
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

    @Override
    public EngineArena getRandomArena(Kit kit) {
        List<Arena> validArenas = this.arenas.values().stream().filter(arena -> arena.getKits().contains(kit) && arena.getFreePosition() != null).toList();
        return validArenas.isEmpty() ? null : (EngineArena) validArenas.get(RANDOM.nextInt(validArenas.size()));
    }
}