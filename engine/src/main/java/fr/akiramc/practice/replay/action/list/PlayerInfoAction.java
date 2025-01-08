package fr.akiramc.practice.replay.action.list;

import com.github.retrooper.packetevents.protocol.entity.data.EntityData;
import com.github.retrooper.packetevents.protocol.entity.data.EntityDataTypes;
import com.github.retrooper.packetevents.protocol.item.type.ItemTypes;
import com.github.retrooper.packetevents.protocol.player.Equipment;
import com.github.retrooper.packetevents.protocol.player.EquipmentSlot;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityEquipment;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityMetadata;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityStatus;
import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.effect.entity.defaults.EngineHumanFakeEntity;
import fr.akiramc.bukkit.effect.entity.defaults.HumanFakeEntity;
import fr.akiramc.bukkit.effect.entity.handler.FakeEntityVisibilityHandler;
import fr.akiramc.bukkit.util.nms.access.NMS;
import fr.akiramc.practice.match.MatchPlayer;
import fr.akiramc.practice.match.MatchTeam;
import fr.akiramc.practice.replay.MatchReplay;
import fr.akiramc.practice.replay.action.IReplayAction;
import fr.akiramc.shared.API;
import io.github.retrooper.packetevents.util.SpigotConversionUtil;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.minecraft.server.v1_8_R3.World;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.craftbukkit.v1_8_R3.CraftWorld;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Getter
@RequiredArgsConstructor
public class PlayerInfoAction implements IReplayAction {
    private final UUID uniqueId;
    private final com.github.retrooper.packetevents.protocol.world.Location position;
    private final double health;
    private final boolean onFire;
    private final boolean blocking;
    private final boolean crouching;
    private final boolean sprinting;

    @Override
    public void tick(MatchReplay replay) {
        Player player = replay.getPlayer();
        if (replay.getDeadPlayers().contains(uniqueId)) {
            return;
        }

        EngineHumanFakeEntity entity = replay.getFakeEntities().get(uniqueId);
        Location arenaLocation = replay.getPosition().getCenter();
        Location location = new Location(player.getWorld(), position.getX() + arenaLocation.getX(),
                position.getY() + arenaLocation.getY(), position.getZ() + arenaLocation.getZ());
        location.setYaw(position.getYaw());
        location.setPitch(position.getPitch());
        if (entity == null) {
            MatchTeam teamA = replay.getMatch().getTeam(uniqueId);
            ChatColor chatColor = teamA.equals(replay.getMatch().getTeamA()) ? ChatColor.GREEN : ChatColor.RED;

            entity = (EngineHumanFakeEntity) BukkitAPI.getEffectHandler().getFakeEntityHandler().spawnHumanEntity(location);
            if (replay.getBeforeDeathEquipment().containsKey(uniqueId)) {
                List<Equipment> equipments = replay.getBeforeDeathEquipment().get(uniqueId);
                for (Equipment equipment : equipments) {
                    entity.setEquipment(equipment.getSlot(), SpigotConversionUtil.toBukkitItemStack(equipment.getItem()));
                }
            }

            entity.setKeepOnTab(true);
            entity.setShowHealth(true);
            entity.setBodyAlignment(false);
            entity.setSkin(replay.getReplay().getSkins().get(uniqueId));
            entity.setHideNameTag(false);
            entity.setTeamPrefix(chatColor.toString());
            entity.getGameProfile().setName(API.getProfileHandler().getUsername(uniqueId));
            entity.setVisibilityHandler(new FakeEntityVisibilityHandler() {
                @Override
                public boolean isVisibleFor(Player player) {
                    return player.equals(replay.getPlayer());
                }
            });
            replay.getFakeEntities().put(uniqueId, entity);
            if (entity.getViewers().add(player)) {
                entity.getEntityHandler().onShow(entity, List.of(player));
            }
        }

        if (entity.getLivingTicks() >= 10) {
            entity.setHealth(Math.ceil(health));
        }

        if (health <= 0) {
            replay.getDeadPlayers().add(uniqueId);
            replay.getDeathTicks().put(uniqueId, replay.getTicks());
            Map<EquipmentSlot, ItemStack> equipment = Map.of(
                    EquipmentSlot.MAIN_HAND, entity.getEquipment(EquipmentSlot.MAIN_HAND),
                    EquipmentSlot.HELMET, entity.getEquipment(EquipmentSlot.HELMET),
                    EquipmentSlot.CHEST_PLATE, entity.getEquipment(EquipmentSlot.CHEST_PLATE),
                    EquipmentSlot.LEGGINGS, entity.getEquipment(EquipmentSlot.LEGGINGS),
                    EquipmentSlot.BOOTS, entity.getEquipment(EquipmentSlot.BOOTS)
            );
            List<Equipment> equipments = equipment.entrySet().stream()
                    .map(entry -> new Equipment(entry.getKey(), SpigotConversionUtil.fromBukkitItemStack(entry.getValue())))
                    .toList();
            replay.getBeforeDeathEquipment().put(uniqueId, equipments);

            Bukkit.getScheduler().runTaskLater(replay.getPracticeEngine(), () -> {
                if (replay.getDeadPlayers().contains(uniqueId)) {
                    replay.getFakeEntities().get(uniqueId).remove();
                    replay.getFakeEntities().remove(uniqueId);
                }
            }, 20);
        }

        WrapperPlayServerEntityMetadata metadataPacket = entity.getMetadataPacket();
        byte flags = 0;

        if (crouching) {
            flags |= 0x02;
        }
        if (onFire) {
            flags |= 0x01;
        }
        if (blocking) {
            flags |= 0x10;

            if (entity.getEquipment(EquipmentSlot.MAIN_HAND).getType().isEdible()) {
                int ticks = Math.min(30, replay.getEatingTicks().getOrDefault(uniqueId, 0));
                if (ticks >= 8 && ticks % 4 == 0) {
                    World world = ((CraftWorld) location.getWorld()).getHandle();
                    player.playSound(entity.getLocation(), "random.eat", 0.5F + 0.5F * (float) world.random.nextInt(2),
                            (world.random.nextFloat() - world.random.nextFloat()) * 0.2F + 1.0F);
                }
                replay.getEatingTicks().put(uniqueId, ticks + 1);
            } else {
                replay.getEatingTicks().remove(uniqueId);
            }
        } else {
            replay.getEatingTicks().remove(uniqueId);
        }
        if (sprinting) {
            flags |= 0x08;
        }

        metadataPacket.getEntityMetadata().add(new EntityData(0, EntityDataTypes.BYTE, flags));
        NMS.getPlayerAccess().sendPacket(replay.getPlayer(), metadataPacket);

        entity.teleport(location);
    }

    @Override
    public void undo(MatchReplay replay) {
        long deathTicks = replay.getDeathTicks().getOrDefault(uniqueId, -1L);
        if (deathTicks != -1 && replay.getDeadPlayers().contains(uniqueId)) {
            if (replay.getTicks() <= deathTicks) {
                if (replay.getFakeEntities().containsKey(uniqueId)) {
                    replay.getFakeEntities().get(uniqueId).remove();
                    replay.getFakeEntities().remove(uniqueId);
                }
                replay.getDeadPlayers().remove(uniqueId);
                replay.getDeathTicks().remove(uniqueId);
            }
        }


        this.tick(replay);
    }
}
