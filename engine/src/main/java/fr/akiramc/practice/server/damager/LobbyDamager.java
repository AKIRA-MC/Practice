package fr.akiramc.practice.server.damager;

import com.github.retrooper.packetevents.util.Vector3d;
import fr.akiramc.bukkit.util.Cuboid;
import fr.akiramc.practice.server.ServerHandler;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.Location;
import org.bukkit.World;

@Getter
@RequiredArgsConstructor
public enum LobbyDamager {
    EXTREME("§c§lExtreme", 9, new Vector3d(-12.5, 132, 7.5), new Vector3d(-19.5, 125, 14.5), new Vector3d(-15.5, 130, 10.5));

    private final String name;
    private final int damager;
    private final Vector3d min;
    private final Vector3d max;
    private final Vector3d spawn;

    private Cuboid cuboid;
    private Location center;

    public static void init(ServerHandler serverHandler) {
        for (LobbyDamager value : values()) {
            World world = serverHandler.getWorld();
            value.cuboid = new Cuboid(
                    new Location(world, value.min.x, value.min.y, value.min.z),
                    new Location(world, value.max.x, value.max.y, value.max.z)
            );
            value.center = new Location(world, value.spawn.x, value.spawn.y, value.spawn.z);
        }
    }
}
