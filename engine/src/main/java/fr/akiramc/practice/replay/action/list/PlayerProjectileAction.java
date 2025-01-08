package fr.akiramc.practice.replay.action.list;

import com.github.retrooper.packetevents.protocol.entity.type.EntityTypes;
import com.github.retrooper.packetevents.protocol.world.Location;
import com.github.retrooper.packetevents.util.Vector3d;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerDestroyEntities;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityVelocity;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerSpawnEntity;
import fr.akiramc.bukkit.effect.entity.defaults.EngineHumanFakeEntity;
import fr.akiramc.bukkit.util.nms.access.NMS;
import fr.akiramc.practice.replay.MatchReplay;
import fr.akiramc.practice.replay.action.IReplayAction;
import lombok.RequiredArgsConstructor;
import org.bukkit.Sound;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;

import java.util.UUID;

@RequiredArgsConstructor
public class PlayerProjectileAction implements IReplayAction {
    private final UUID uniqueId;
    private final UUID entityId;
    private final Vector3d location;
    private final int yaw;
    private final int pitch;
    private final Vector3d velocity;
    private final EntityType entityType;
    private final int data;

    public PlayerProjectileAction(UUID uniqueId, UUID entityId) {
        this.uniqueId = uniqueId;
        this.entityId = entityId;
        this.location = null;
        this.yaw = 0;
        this.pitch = 0;
        this.velocity = null;
        this.entityType = null;
        this.data = 0;
    }

    @Override
    public void tick(MatchReplay replay) {
        Player player = replay.getPlayer();
        if (location == null) {
            int entityId = replay.getFakeProjectiles().getOrDefault(this.entityId, -1);
            if (entityId == -1) {
                return;
            }

            WrapperPlayServerDestroyEntities destroyEntitiesPacket = new WrapperPlayServerDestroyEntities(entityId);
            NMS.getPlayerAccess().sendPacket(player, destroyEntitiesPacket);
            replay.getFakeProjectiles().remove(this.entityId);
            return;
        }

        org.bukkit.Location centerPosition = replay.getPosition().getCenter();
        Location location1 = new Location(location.getX() + centerPosition.getX(), location.getY() + centerPosition.getY(),
                location.getZ() + centerPosition.getZ(), yaw, pitch);
        int entityId = spawnFakeEntity(replay, player, location1);
        if (entityId == -1) {
            return;
        }

        float pitch = this.entityType == EntityType.ARROW ? 1.0F : 0.5F;
        org.bukkit.Location bukkitLocation = new org.bukkit.Location(player.getWorld(), location1.getX(), location1.getY(), location1.getZ());
        player.playSound(bukkitLocation, Sound.SHOOT_ARROW, 0.5F, pitch);
        replay.getFakeProjectiles().put(this.entityId, entityId);
    }

    @Override
    public void undo(MatchReplay replay) {
        if (location == null) {
            return;
        }

        Player player = replay.getPlayer();
        int entityId = replay.getFakeProjectiles().getOrDefault(this.entityId, -1);
        if (entityId == -1) {
            return;
        }

        WrapperPlayServerDestroyEntities destroyEntitiesPacket = new WrapperPlayServerDestroyEntities(entityId);
        NMS.getPlayerAccess().sendPacket(player, destroyEntitiesPacket);
    }

    private int spawnFakeEntity(MatchReplay replay, Player player, Location location) {
        EngineHumanFakeEntity fakeEntity = replay.getFakeEntities().get(uniqueId);
        if (fakeEntity == null) {
            return -1;
        }

        com.github.retrooper.packetevents.protocol.entity.type.EntityType entityType = fromBukkit(this.entityType);
        if (entityType == null) {
            return -1;
        }

        int entityId = NMS.getEntityAccess().getNextEntityId();
        WrapperPlayServerSpawnEntity spawnEntityPacket = new WrapperPlayServerSpawnEntity(entityId, this.entityId, entityType, location,
                0.0F, entityType == EntityTypes.POTION ? data : fakeEntity.getEntityId(), velocity);
        WrapperPlayServerEntityVelocity entityVelocityPacket = new WrapperPlayServerEntityVelocity(entityId, velocity);
        NMS.getPlayerAccess().sendPacket(player, spawnEntityPacket);
        NMS.getPlayerAccess().sendPacket(player, entityVelocityPacket);

        return entityId;
    }

    public com.github.retrooper.packetevents.protocol.entity.type.EntityType fromBukkit(EntityType entityType) {
        return switch (entityType) {
            case ARROW -> EntityTypes.ARROW;
            case SNOWBALL -> EntityTypes.SNOWBALL;
            case EGG -> EntityTypes.EGG;
            case ENDER_PEARL -> EntityTypes.ENDER_PEARL;
            case SPLASH_POTION -> EntityTypes.POTION;
            case FISHING_HOOK -> EntityTypes.FISHING_BOBBER;
            default -> null;
        };
    }
}
