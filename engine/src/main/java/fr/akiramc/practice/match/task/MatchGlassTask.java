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
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.util.Vector;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

public class MatchGlassTask implements Runnable {
    public static final String NO_BREAK_METADATA = "no-break-glass";

    private final PracticeEngine practiceEngine;
    private final EngineMatchHandler matchHandler;

    private final ConcurrentHashMap<Match, Map<Location, BlockData>> originalBlocks = new ConcurrentHashMap<>();

    private static final int RENDER_DISTANCE = 3;

    public MatchGlassTask(PracticeEngine practiceEngine, EngineMatchHandler matchHandler) {
        this.practiceEngine = practiceEngine;
        this.matchHandler = matchHandler;

        practiceEngine.getExecutorService().scheduleAtFixedRate(this, 0, 600, TimeUnit.MILLISECONDS);
    }

    @Override
    public void run() {
        List<BlockChange> blockChanges = new ArrayList<>();
        List<PlayerTeleport> playerTeleports = new ArrayList<>();

        for (Match match : matchHandler.getMatches()) {
            if (!match.getArena().isGlassBorders() || !match.isStarted()) {
                continue;
            }

            processMatch(match, blockChanges, playerTeleports);
        }

        if (!blockChanges.isEmpty() || !playerTeleports.isEmpty()) {
            Bukkit.getScheduler().runTask(practiceEngine, () -> {
                for (PlayerTeleport tp : playerTeleports) {
                    if (tp.player.isOnline()) {
                        tp.player.teleport(tp.location);
                    }
                }

                // Appliquer les changements de blocs
                for (BlockChange change : blockChanges) {
                    try {
                        Block block = change.location.getBlock();
                        if (change.isPlaceGlass) {
                            block.setType(Material.STAINED_GLASS);
                            block.setData((byte) 3);
                            block.setMetadata(NO_BREAK_METADATA, new FixedMetadataValue(practiceEngine, true));
                        } else {
                            block.setType(change.originalData.material);
                            block.setData(change.originalData.data);
                            block.removeMetadata(NO_BREAK_METADATA, practiceEngine);
                        }
                    } catch (Exception _) {
                    }
                }
            });
        }
    }

    private void processMatch(Match match, List<BlockChange> blockChanges, List<PlayerTeleport> playerTeleports) {
        originalBlocks.putIfAbsent(match, new ConcurrentHashMap<>());
        Map<Location, BlockData> matchOriginalBlocks = originalBlocks.get(match);

        Set<Location> alivePlayers = new HashSet<>();
        for (MatchPlayer matchPlayer : match.getMatchPlayers()) {
            Player player = matchPlayer.getPlayer();
            if (player == null || matchPlayer.isDead()) {
                continue;
            }

            PracticeProfile profile = practiceEngine.getProfileHandler().getProfile(player);
            if (profile == null) {
                continue;
            }

            Location playerLoc = player.getLocation();
            if (match.getArena().isGlassBorders() && !match.getPosition().getCuboid().isInside(playerLoc)) {
                Vector vector = match.getPosition().getCuboid().getCenter().toVector().subtract(playerLoc.toVector()).normalize().multiply(2);

                Location toTeleport = playerLoc.add(vector).add(0, 0.2, 0);
                playerTeleports.add(new PlayerTeleport(player, toTeleport));
            }

            alivePlayers.add(player.getLocation());
        }

        for (Location wall : match.getPosition().getWalls()) {
            boolean shouldHaveGlass = false;

            for (Location playerLoc : alivePlayers) {
                if (wall.getWorld().equals(playerLoc.getWorld()) &&
                        isWithinSquareDistance(playerLoc, wall)) {
                    shouldHaveGlass = true;
                    break;
                }
            }

            boolean currentlyHasGlass = matchOriginalBlocks.containsKey(wall);

            if (shouldHaveGlass && !currentlyHasGlass) {
                Block block = wall.getBlock();
                if (!block.getType().isSolid()) {
                    BlockData originalData = new BlockData(block.getType(), block.getData());
                    matchOriginalBlocks.put(wall, originalData);
                    blockChanges.add(new BlockChange(wall, true, originalData));
                }

            } else if (!shouldHaveGlass && currentlyHasGlass) {
                BlockData originalData = matchOriginalBlocks.remove(wall);
                if (originalData != null) {
                    blockChanges.add(new BlockChange(wall, false, originalData));
                }
            }
        }
    }

    private boolean isWithinSquareDistance(Location loc1, Location loc2) {
        int x1 = (int) loc1.getX();
        int y1 = (int) loc1.getY();
        int z1 = (int) loc1.getZ();
        int x2 = (int) loc2.getX();
        int y2 = (int) loc2.getY();
        int z2 = (int) loc2.getZ();
        return Math.abs(x1 - x2) <= MatchGlassTask.RENDER_DISTANCE &&
                Math.abs(z1 - z2) <= MatchGlassTask.RENDER_DISTANCE &&
                Math.abs(y1 - y2) <= MatchGlassTask.RENDER_DISTANCE;
    }

    private static class BlockChange {
        public final Location location;
        public final boolean isPlaceGlass;
        public final BlockData originalData;

        public BlockChange(Location location, boolean isPlaceGlass, BlockData originalData) {
            this.location = location;
            this.isPlaceGlass = isPlaceGlass;
            this.originalData = originalData;
        }
    }

    private static class PlayerTeleport {
        public final Player player;
        public final Location location;

        public PlayerTeleport(Player player, Location location) {
            this.player = player;
            this.location = location;
        }
    }

    private static class BlockData {
        public final Material material;
        public final byte data;

        public BlockData(Material material, byte data) {
            this.material = material;
            this.data = data;
        }
    }
}