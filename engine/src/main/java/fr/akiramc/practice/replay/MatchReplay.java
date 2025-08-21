package fr.akiramc.practice.replay;

import com.github.retrooper.packetevents.protocol.player.Equipment;
import com.github.retrooper.packetevents.util.Vector3i;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerScoreboardObjective;
import fr.akiramc.bukkit.effect.entity.defaults.EngineHumanFakeEntity;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.nms.Title;
import fr.akiramc.bukkit.util.nms.access.NMS;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.arena.EngineArenaPosition;
import fr.akiramc.practice.match.EngineMatch;
import fr.akiramc.practice.profile.PracticeProfile;
import fr.akiramc.practice.replay.action.ReplayActions;
import fr.akiramc.shared.util.TimeUtil;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_8_R3.CraftWorld;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

@Getter
@Setter
public class MatchReplay {
    private final PracticeEngine practiceEngine;
    private final EngineMatch match;
    private final EngineArenaPosition position;
    private final Replay replay;

    private final Player player;

    private Future<?> task;

    private boolean paused = false;
    private double speed = 1.0;

    private long milliSeconds = 0;
    private long ticks = 0;

    private long ticksToSkip = 0;
    private long ticksToRollback = 0;

    // data
    private final Map<UUID, EngineHumanFakeEntity> fakeEntities = new HashMap<>();
    private final List<UUID> deadPlayers = new ArrayList<>();
    private final Map<UUID, Long> deathTicks = new HashMap<>();
    private final Map<UUID, Integer> fakeProjectiles = new HashMap<>();
    private final Map<UUID, Integer> damageTicks = new HashMap<>();
    private final Map<UUID, Integer> eatingTicks = new HashMap<>();
    private final Map<UUID, List<Equipment>> beforeDeathEquipment = new HashMap<>();

    private final List<Location> changedLocations = new ArrayList<>();

    public MatchReplay(PracticeEngine practiceEngine, EngineMatch match, EngineArenaPosition position, Replay replay, Player player) {
        this.practiceEngine = practiceEngine;
        this.match = match;
        this.position = position;
        this.replay = replay;
        this.player = player;

        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player);

        match.setReplayProcess(this);
        match.getArena().setFree(position, false);
        practiceProfile.setSpectatingMatch(match);
        player.teleport(position.getCenter());
        practiceProfile.refreshInventory();

        task = practiceEngine.getExecutorService().scheduleAtFixedRate(this::tick, 1, 1, TimeUnit.MILLISECONDS);
    }

    private void tick() {
        if (player == null) {
            return;
        }

        milliSeconds++;
        if (milliSeconds % (int) (50 / speed) != 0) {
            return;
        }

        ReplayActions actions = replay.getActions().get(ticks);
        if (actions == null) {
            cancel(false);
            return;
        }

        if (ticksToRollback > 0) {
            for (int i = 0; i < ticksToRollback; i++) {
                rollbackActions();
                if (replay.getActions().get(ticks - 1) == null) {
                    break;
                }

                ticks = Math.max(0, ticks - 1);
                actions = replay.getActions().get(ticks);
            }
            updateActionBar();
            ticksToRollback = 0;
        }

        for (int i = 0; i < ticksToSkip; i++) {
            tickActions(actions);
            if (replay.getActions().get(ticks + 1) == null) {
                break;
            }

            ticks++;
            actions = replay.getActions().get(ticks);
        }
        updateActionBar();
        ticksToSkip = 0;

        if (paused) {
            return;
        }

        if (speed < 0) {
            if (ticks != 0) {
                rollbackActions();
                ticks--;
            }
        } else {
            tickActions(actions);
            ticks++;
        }
    }

    public void updateActionBar() {
        if (player != null) {
            String duration = "§b§l" + TimeUtil.niceTime(ticks * 50) + "§b/" + TimeUtil.niceTime(replay.getMatch().getDuration() + 5);
            ChatColor positive = speed >= 1 ? ChatColor.GREEN : ChatColor.RED;
            String speedText = "§8(" + positive + this.speed + "x§8)";
            
            String pausedStateText = CC.translateOrDefault(player, 
                paused ? "replay_state_paused" : "replay_state_playing", 
                paused ? "§cpause" : "§acours");
                
            String actionBar = CC.translateOrDefault(player, "replay_action_bar", 
                "§e§l» §6§lReplay §fen {0}§f: {1} {2} §e§l«", 
                pausedStateText, 
                duration, 
                speedText);
                
            Title.sendActionBar(player, actionBar);
        }
    }

    public void tickActions(ReplayActions actions) {
        damageTicks.forEach((uuid, integer) -> damageTicks.put(uuid, integer - 1));

        actions.getPlayerInfoActions().forEach(playerInfoAction -> playerInfoAction.tick(this));
        actions.getPlayerSwingActions().forEach(playerSwingAction -> playerSwingAction.tick(this));
        actions.getPlayerDamageActions().forEach(playerDamageAction -> playerDamageAction.tick(this));
        actions.getPlayerInventoryActions().forEach(playerInventoryAction -> playerInventoryAction.tick(this));
        actions.getPlayerProjectileActions().forEach(playerProjectileAction -> playerProjectileAction.tick(this));
        actions.getBlockUpdateActions().forEach(blockUpdateAction -> blockUpdateAction.tick(this));
        actions.getPlayerCustomActions().forEach(playerCustomAction -> playerCustomAction.tick(this));
    }

    public void rollbackActions() {
        ReplayActions rollbackActions = replay.getActions().get(ticks);
        rollbackActions.getPlayerInfoActions().forEach(playerInfoAction -> playerInfoAction.undo(this));
        rollbackActions.getPlayerSwingActions().forEach(playerSwingAction -> playerSwingAction.undo(this));
        rollbackActions.getPlayerDamageActions().forEach(playerDamageAction -> playerDamageAction.undo(this));
        rollbackActions.getPlayerInventoryActions().forEach(playerInventoryAction -> playerInventoryAction.undo(this));
        rollbackActions.getPlayerProjectileActions().forEach(playerProjectileAction -> playerProjectileAction.undo(this));
        rollbackActions.getBlockUpdateActions().forEach(blockUpdateAction -> blockUpdateAction.undo(this));
        rollbackActions.getPlayerCustomActions().forEach(playerCustomAction -> playerCustomAction.undo(this));
    }

    public void cancel(boolean ignorePlayer) {
        task.cancel(true);

        Bukkit.getScheduler().runTask(practiceEngine, () -> {
            if (player != null && !ignorePlayer) {
                PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player);
                practiceProfile.setSpectatingMatch(null);

                WrapperPlayServerScoreboardObjective deleteObjectivePacket = new WrapperPlayServerScoreboardObjective(
                        "showhealth", WrapperPlayServerScoreboardObjective.ObjectiveMode.REMOVE, null, null);
                NMS.getPlayerAccess().sendPacket(player, deleteObjectivePacket);
            }
        });

        Bukkit.getScheduler().runTaskLater(practiceEngine, () -> {
            match.getArena().setFree(position, true);
            fakeEntities.values().forEach(EngineHumanFakeEntity::remove);

            if (player != null && !ignorePlayer) {
                PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player);
                if (practiceProfile.isInLobby()) {
                    practiceProfile.refreshInventory();
                    practiceProfile.teleportToSpawn();
                }
            }

            this.destroy();
        }, 3 * 20);

    }

    private void destroy() {
        Location center = position.getCenter();

        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            if (onlinePlayer.getLocation().distance(center) <= 500) {
                PracticeProfile profile = match.getPracticeEngine().getProfileHandler().getProfile(onlinePlayer);
                profile.teleportToSpawn();
            }
        }

        for (Vector3i chunkPosition : position.getChunkPositions()) {
            int x = chunkPosition.getX();
            int z = chunkPosition.getZ();

            CraftWorld world = (CraftWorld) position.getCenter().getWorld();
            world.unloadChunk(x, z, false, false, true);
        }

        fakeEntities.clear();
        fakeProjectiles.clear();
        damageTicks.clear();
        eatingTicks.clear();
        changedLocations.clear();
    }
}
