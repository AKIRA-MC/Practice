package fr.akiramc.practice.arena;

import fr.akiramc.bukkit.util.Cuboid;
import org.bukkit.Location;

import java.util.Collection;

public interface ArenaPosition {
    Location getPasteLocation();

    void setPasteLocation(Location pasteLocation);

    Location getCorner1();

    void setCorner1(Location corner1);

    Location getCorner2();

    void setCorner2(Location corner2);

    Location getCenter();

    void setCenter(Location center);

    Location getSpawn1();

    void setSpawn1(Location spawn1);

    Location getSpawn2();

    void setSpawn2(Location spawn2);

    boolean isValid();

    boolean isFree();

    void setFree(boolean free);

    Cuboid getCuboid();

    Collection<Location> getWalls();

    int getHighestY(Location location);
}
