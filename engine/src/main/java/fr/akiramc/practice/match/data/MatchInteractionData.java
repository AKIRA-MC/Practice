package fr.akiramc.practice.match.data;

import fr.akiramc.practice.match.EngineMatch;
import fr.akiramc.practice.profile.PracticeProfile;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@RequiredArgsConstructor
public class MatchInteractionData {
    private final EngineMatch match;

    private final List<Projectile> projectiles = new ArrayList<>();
    private final List<Item> droppedItems = new ArrayList<>();
    private final List<Location> placedBlocks = new ArrayList<>();

    public void endMatch() {
        this.projectiles.forEach(Projectile::remove);
        this.droppedItems.forEach(Item::remove);
        this.pasteArena();
    }

    private void pasteArena() {
        Location center = match.getPosition().getCenter();

        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            if (onlinePlayer.getLocation().distance(center) <= 500) {
                PracticeProfile profile = match.getPracticeEngine().getProfileHandler().getProfile(onlinePlayer);
                profile.teleportToSpawn();
            }
        }

        /*BukkitAPI.getExecutorService().execute(() -> {
            for (Vector3i chunkPosition : match.getPosition().getChunkPositions()) {
                int x = chunkPosition.getX();
                int z = chunkPosition.getZ();

                CraftWorld world = (CraftWorld) match.getPosition().getCenter().getWorld();
                Bukkit.getScheduler().runTask(match.getPracticeEngine(), () -> world.unloadChunk(x, z, false, false, true));
            }
        });*/

        this.placedBlocks.clear();
        this.projectiles.clear();
        this.droppedItems.clear();
    }
}
