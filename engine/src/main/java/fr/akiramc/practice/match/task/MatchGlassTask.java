package fr.akiramc.practice.match.task;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.match.EngineMatchHandler;
import fr.akiramc.practice.match.Match;
import fr.akiramc.practice.match.MatchPlayer;
import fr.akiramc.practice.profile.PracticeProfile;
import fr.akiramc.shared.API;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

import java.util.concurrent.TimeUnit;
import java.util.logging.Level;

public class MatchGlassTask {
    private final PracticeEngine practiceEngine;
    private final EngineMatchHandler matchHandler;

    public MatchGlassTask(PracticeEngine practiceEngine, EngineMatchHandler matchHandler) {
        this.practiceEngine = practiceEngine;
        this.matchHandler = matchHandler;

        BukkitAPI.getExecutorService().scheduleAtFixedRate(() -> {
            try {
                run();
            } catch (Exception e) {
                API.getLogger().log(Level.SEVERE, "An error occurred while executing the Match Glass Task:", e.fillInStackTrace());
            }
        }, 0, 50, TimeUnit.MILLISECONDS);
    }

    private void run() {
        for (Match match : matchHandler.getMatches()) {
            if (!match.getArena().isGlassBorders()) {
                continue;
            }

            for (MatchPlayer matchPlayer : match.getMatchPlayers()) {
                Player player = matchPlayer.getPlayer();
                if (player == null) {
                    continue;
                }

                PracticeProfile profile = practiceEngine.getProfileHandler().getProfile(player);
                if (profile == null) {
                    continue;
                }
                for (Location wall : match.getPosition().getWalls()) {
                    Block block = wall.getBlock();
                    if (block.getType().isSolid()) {
                        continue;
                    }

                    if (wall.getWorld().equals(player.getWorld()) && wall.distance(player.getLocation()) <= 10) {
                        if (!profile.getClientSideBlocks().contains(wall)) {
                            profile.getClientSideBlocks().add(wall);
                            player.sendBlockChange(wall, Material.STAINED_GLASS.getId(), (byte) 3);
                        }
                    } else if (profile.getClientSideBlocks().contains(wall)) {
                        profile.getClientSideBlocks().remove(wall);
                        player.sendBlockChange(wall, block.getTypeId(), block.getData());
                    }
                }
            }
        }
    }
}
