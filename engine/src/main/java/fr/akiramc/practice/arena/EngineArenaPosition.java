package fr.akiramc.practice.arena;

import fr.akiramc.bukkit.util.Cuboid;
import fr.akiramc.bukkit.util.block.BlockLocation;
import fr.akiramc.practice.PracticeEngine;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Location;

import java.util.Collection;
import java.util.List;

@Getter
@Setter
public class EngineArenaPosition implements ArenaPosition {
    private transient final PracticeEngine practiceEngine;

    private Location corner1;
    private Location corner2;
    private Location center;
    private Location spawn1;
    private Location spawn2;
    private Location pasteLocation;

    private transient Cuboid cuboid;
    private transient List<Location> walls;

    public EngineArenaPosition() {
        this.practiceEngine = PracticeEngine.getInstance();
    }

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

        return practiceEngine.getMatchHandler().getMatches().stream().noneMatch(match -> match.getPosition().equals(this));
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
            walls = cuboid.getBlockList(true).stream()
                    .filter(blockLocation -> !blockLocation.getBlock().getType().isSolid())
                    .map(BlockLocation::getLocation).toList();
        }
        return walls;
    }
}
