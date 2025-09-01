package fr.akiramc.practice.match.task;

import com.github.retrooper.packetevents.util.Vector3i;
import com.google.common.util.concurrent.ListenableScheduledFuture;
import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.util.schematics.Schematic;
import fr.akiramc.bukkit.util.schematics.event.BlockInfo;
import fr.akiramc.bukkit.util.schematics.event.SchematicEvent;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.arena.Arena;
import fr.akiramc.practice.arena.EngineArena;
import fr.akiramc.practice.arena.EngineArenaHandler;
import fr.akiramc.practice.arena.EngineArenaPosition;
import fr.akiramc.shared.API;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.imanity.imanityspigot.arena.v2.api.ArenaAPI;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public class ArenaCreatorTask implements Runnable {
    private final PracticeEngine practiceEngine;

    private final ListenableScheduledFuture<?> task;

    private final List<EngineArena> validArenas;
    private final Map<EngineArena, Integer> arenaDuplicationCount = new HashMap<>();
    private final Map<EngineArena, Integer> arenaCurrentCount = new HashMap<>();
    private final List<EngineArena> queuedArenas = new ArrayList<>();
    private final Map<EngineArena, Schematic> schematics = new HashMap<>();

    private int x = 10_000;
    private int z = 10_000;
    private int totalCreated = 0;

    public ArenaCreatorTask(PracticeEngine practiceEngine, EngineArenaHandler arenaHandler) {
        this.practiceEngine = practiceEngine;
        this.validArenas = arenaHandler.getArenas().stream()
                .filter(Arena::isValid)
                .filter(arena -> !arena.getKits().isEmpty())
                .map(arena -> (EngineArena) arena)
                .toList();

        // Déterminer le nombre de duplications pour chaque arène
        for (EngineArena validArena : validArenas) {
            int duplications = 1;
            arenaDuplicationCount.put(validArena, duplications);
            arenaCurrentCount.put(validArena, 0);

            // Ajouter l'arène à la queue selon le nombre de duplications nécessaires
            for (int i = 0; i < duplications; i++) {
                queuedArenas.add(validArena);
            }
        }

        // Charger les schematics
        for (EngineArena validArena : validArenas) {
            try {
                Schematic schematic = new Schematic(new File(BukkitAPI.getPlugin().getDataFolder(), "schematics/" + validArena.getSchematicName() + ".schematic"), true, false, true);
                schematics.put(validArena, schematic);
            } catch (UnsupportedOperationException e) {
                practiceEngine.getLogger().warning("Schematic " + validArena.getSchematicName() + " not found for arena " + validArena.getName());
            }
        }

        task = API.getExecutorService().scheduleAtFixedRate(this, 0, 200, TimeUnit.MILLISECONDS);
    }

    @Override
    public void run() {
        // Vérifier si toutes les arènes ont été créées
        if (queuedArenas.isEmpty()) {
            task.cancel(false);
            practiceEngine.getLogger().info("Arena creation completed. Total arenas created: " + totalCreated);
            return;
        }

        if (x >= 1_000_000) {
            x = 10_000;
            z += 10_000;
        }
        x += 10_000;

        EngineArena arena = queuedArenas.removeFirst();
        Location pasteLocation = arena.getPasteLocation();
        Schematic schematic = schematics.get(arena);

        // Si pas de schematic, passer à la prochaine arène
        if (schematic == null) {
            return;
        }

        World world = arena.getName().contains("Nether") ? Bukkit.getWorld("arenas_nether") : practiceEngine.getServer().getWorld("world");
        Location location = new Location(world, x, pasteLocation.getBlockY(), z);
        double xDiff = location.getX() - pasteLocation.getX();
        double zDiff = location.getZ() - pasteLocation.getZ();

        EngineArenaPosition newPosition = new EngineArenaPosition(practiceEngine, location);
        if (arena.getCorner1() != null) {
            newPosition.setCorner1(arena.getCorner1().clone().add(xDiff, 0, zDiff));
            newPosition.getCorner1().setWorld(world);
        }

        if (arena.getCorner2() != null) {
            newPosition.setCorner2(arena.getCorner2().clone().add(xDiff, 0, zDiff));
            newPosition.getCorner2().setWorld(world);
        }

        if (!arena.isAutomaticPositions()) {
            newPosition.setSpawn1(arena.getSpawn1().clone().add(xDiff, 0, zDiff));
            newPosition.getSpawn1().setWorld(world);

            newPosition.setSpawn2(arena.getSpawn2().clone().add(xDiff, 0, zDiff));
            newPosition.getSpawn2().setWorld(world);

            newPosition.setCenter(arena.getCenter().clone().add(xDiff, 0, zDiff));
            newPosition.getCenter().setWorld(world);
        }

        newPosition.setPasteLocation(location);

        // Incrémenter le compteur pour cette arène
        arenaCurrentCount.put(arena, arenaCurrentCount.get(arena) + 1);
        totalCreated++;

        schematic.paste(location, true, new SchematicEvent() {
            @Override
            public void onPasteEnd(short width, short length) {
                synchronized (ArenaCreatorTask.this) {
                    arena.setArenaPosition(newPosition);

                    Location center = newPosition.getCenter();
                    if (center != null) {
                        int radius = 500;
                        int centerChunkX = center.getBlockX() >> 4;
                        int centerChunkZ = center.getBlockZ() >> 4;
                        int chunkRadius = (radius >> 4) + 1;

                        for (int x = centerChunkX - chunkRadius; x <= centerChunkX + chunkRadius; x++) {
                            for (int z = centerChunkZ - chunkRadius; z <= centerChunkZ + chunkRadius; z++) {
                                int dx = (x << 4) - center.getBlockX();
                                int dz = (z << 4) - center.getBlockZ();
                                double distance = Math.sqrt(dx * dx + dz * dz);

                                if (distance <= radius) {
                                    Vector3i chunkCoords = new Vector3i(x, 0, z);
                                    practiceEngine.getArenaHandler().getArenaChunks().put(chunkCoords, newPosition);
                                    newPosition.getChunkPositions().add(chunkCoords);
                                }
                            }
                        }
                    }

                    // Log de progression
                    practiceEngine.getLogger().info("Created arena " + arena.getName() + " (" +
                            arenaCurrentCount.get(arena) + "/" + arenaDuplicationCount.get(arena) + ")");
                }

                Location corner1 = location.clone();
                Location corner2 = location.clone().add(width, 0, length);
                corner2.setY(256);
                newPosition.setSnapshot(ArenaAPI.createSnapshot(world, corner1, corner2));
                newPosition.setSchematicSpawn(corner1);
            }

            @Override
            public BlockInfo onPaste(Location loc, BlockInfo info) {
                if (info.material == Material.STONE && info.data != 0) {
                    info.data = 0;
                }
                if (arena.isAutomaticPositions()) {
                    if (info.material == Material.EMERALD_BLOCK) {
                        newPosition.setCenter(loc.clone().add(0.5, 0, 0.5));
                        info.material = Material.AIR;
                    }
                    if (info.material == Material.GOLD_BLOCK) {
                        newPosition.setSpawn1(loc.clone().add(0.5, 0, 0.5));
                        info.material = Material.AIR;
                    }
                    if (info.material == Material.DIAMOND_BLOCK) {
                        newPosition.setSpawn2(loc.clone().add(0.5, 0, 0.5));
                        info.material = Material.AIR;
                    }
                }

                return info;
            }
        });
    }
}