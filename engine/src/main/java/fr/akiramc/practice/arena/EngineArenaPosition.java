package fr.akiramc.practice.arena;

import com.github.retrooper.packetevents.util.Vector3i;
import fr.akiramc.bukkit.util.Cuboid;
import fr.akiramc.bukkit.util.block.BlockLocation;
import fr.akiramc.practice.PracticeEngine;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Location;
import org.bukkit.Material;
import org.imanity.imanityspigot.arena.v2.snapshot.ArenaInstance;
import org.imanity.imanityspigot.arena.v2.snapshot.ArenaSnapshot;

import java.util.*;

@Getter
@Setter
public class EngineArenaPosition implements ArenaPosition {
    private final PracticeEngine practiceEngine;

    private Location corner1;
    private Location corner2;
    private Location center;
    private Location spawn1;
    private Location spawn2;
    private Location pasteLocation;

    private Map<BlockLocation, Integer> highestY = new HashMap<>();

    private Cuboid cuboid;
    private List<Location> walls;
    private boolean free = true;

    private List<Vector3i> chunkPositions = new ArrayList<>();

    private ArenaSnapshot snapshot;

    private ArenaInstance arenaInstance;

    private Location schematicSpawn;

    public EngineArenaPosition(PracticeEngine practiceEngine, Location location) {
        this.center = location;
        this.corner1 = location;
        this.corner2 = location;
        this.practiceEngine = practiceEngine;
    }

    @Override
    public boolean isValid() {
        return corner1 != null && corner2 != null && spawn1 != null && spawn2 != null;
    }

    @Override
    public boolean isFree() {
        if (!isValid()) {
            return false;
        }

        return free;
    }

    @Override
    public Cuboid getCuboid() {
        if (cuboid == null) {
            cuboid = new Cuboid(corner1, corner2);
        }
        return cuboid;
    }

    @Override
    public Collection<Location> getWalls() {
        if (walls == null) {
            Cuboid cuboid = new Cuboid(corner1, corner2);
            walls = cuboid.getBlockList(true).stream().map(BlockLocation::getLocation).toList();
        }
        return walls;
    }

    @Override
    public int getHighestY(Location location) {
        BlockLocation blockLocation = new BlockLocation(location);
        if (highestY.containsKey(blockLocation)) {
            return highestY.get(blockLocation);
        }

        int highestY = getHighestYAt(location.getBlockX(), location.getBlockZ());
        this.highestY.put(blockLocation, highestY);
        return highestY;
    }

    private int getHighestYAt(int x, int y) {
        int defaultY = this.center.getBlockY();

        for (int i = defaultY + 15; i > defaultY - 25; i--) {
            Location location = new Location(this.center.getWorld(), x, i, y);
            if (location.getBlock().getType().isSolid() && location.getBlock().getType() != Material.BARRIER) {
                return i;
            }
        }
        return defaultY;
    }
}
