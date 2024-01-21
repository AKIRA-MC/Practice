package fr.akiramc.practice.server;

import org.bukkit.Location;
import org.bukkit.World;

public interface ServerHandler {
    World getWorld();

    World getArenasWorld();

    Location getSpawnLocation();
}
