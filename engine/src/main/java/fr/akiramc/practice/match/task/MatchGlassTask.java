package fr.akiramc.practice.match.task;

import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.match.EngineMatchHandler;
import fr.akiramc.practice.match.Match;
import fr.akiramc.practice.match.MatchPlayer;
import fr.akiramc.practice.profile.PracticeProfile;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

public class MatchGlassTask extends BukkitRunnable {
    private final PracticeEngine practiceEngine;
    private final EngineMatchHandler matchHandler;

    public MatchGlassTask(PracticeEngine practiceEngine, EngineMatchHandler matchHandler) {
        this.practiceEngine = practiceEngine;
        this.matchHandler = matchHandler;

        this.runTaskTimer(practiceEngine, 0L, 1L);
    }

    @Override
    public void run() {
        for (Match match : matchHandler.getMatches()) {
            if (!match.getArena().isGlassBorders() || !match.isStarted()) {
                continue;
            }

            practiceEngine.getExecutorService().execute(() -> this.handleMatchGlass(match));
        }
    }

    private void handleMatchGlass(Match match) {
        for (MatchPlayer matchPlayer : match.getMatchPlayers()) {
            Player player = matchPlayer.getPlayer();
            if (player == null) {
                continue;
            }

            PracticeProfile profile = practiceEngine.getProfileHandler().getProfile(player);
            if (profile == null) {
                continue;
            }

            if (match.getArena().isGlassBorders() && !match.getPosition().getCuboid().isInside(player.getLocation())
                    || profile.getClientSideBlocks().contains(player.getLocation().getBlock().getLocation())) {
                Vector vector = match.getPosition().getCuboid().getCenter().toVector().subtract(player.getLocation().toVector()).normalize();
                if (!matchPlayer.isDead()) {
                    Location toTeleport = player.getLocation().add(vector).add(0, 0.2, 0);
                    Bukkit.getScheduler().runTask(practiceEngine, () -> player.teleport(toTeleport));
                }
            }

            for (Location wall : match.getPosition().getWalls()) {
                Block block = wall.getBlock();
                if (block.getType().isSolid()) {
                    continue;
                }

                try {
                    if (wall.getWorld().equals(player.getWorld()) && wall.distance(player.getLocation()) <= 7) {
                        if (!profile.getClientSideBlocks().contains(wall)) {
                            profile.getClientSideBlocks().add(wall);
                            player.sendBlockChange(wall, Material.STAINED_GLASS.getId(), (byte) 3);
                        }
                    } else if (profile.getClientSideBlocks().contains(wall)) {
                        profile.getClientSideBlocks().remove(wall);
                        player.sendBlockChange(wall, block.getTypeId(), block.getData());
                    }
                } catch (Exception ignored) {
                }
            }
        }
    }
}
