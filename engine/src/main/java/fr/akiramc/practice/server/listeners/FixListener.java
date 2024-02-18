package fr.akiramc.practice.server.listeners;

import com.github.retrooper.packetevents.event.PacketListenerAbstract;
import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerBlockPlacement;
import fr.akiramc.practice.PracticeEngine;
import lombok.RequiredArgsConstructor;
import net.minecraft.server.v1_8_R3.*;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.craftbukkit.v1_8_R3.CraftWorld;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
public class FixListener extends PacketListenerAbstract {
    private final PracticeEngine practiceEngine;

    @Override
    public void onPacketReceive(PacketReceiveEvent event) {
        if (event.getPacketType() == PacketType.Play.Client.PLAYER_POSITION ||
                event.getPacketType() == PacketType.Play.Client.PLAYER_FLYING ||
                event.getPacketType() == PacketType.Play.Client.PLAYER_POSITION_AND_ROTATION ||
                event.getPacketType() == PacketType.Play.Client.KEEP_ALIVE
        ) {
            return;
        }

        Bukkit.broadcastMessage("Debug event is " + event.getPacketType().getName());

        if (event.getPacketType() != PacketType.Play.Client.PLAYER_BLOCK_PLACEMENT) {
            return;
        }

        WrapperPlayClientPlayerBlockPlacement wrapper = new WrapperPlayClientPlayerBlockPlacement(event);
        Player player = (Player) event.getPlayer();

        Material holdingItemType = player.getItemInHand().getType();
        if (wrapper.getBlockPosition().getY() != 4095) {
            return;
        }

        CraftWorld craftWorld = (CraftWorld) player.getWorld();
        org.bukkit.World bukkitWorld = player.getWorld();
        WorldServer world = craftWorld.getHandle();
        EntityPlayer human = ((CraftPlayer) player).getHandle();
        MovingObjectPosition movingObjectPosition = getBucketMovingObject(world, human, false);
        if (movingObjectPosition == null) {
            return;
        }

        if (movingObjectPosition.type == MovingObjectPosition.EnumMovingObjectType.BLOCK) {
            BlockPosition blockPosition = movingObjectPosition.a();
            BlockPosition facePosition = blockPosition.shift(movingObjectPosition.direction);

            int x = facePosition.getX();
            int y = facePosition.getY();
            int z = facePosition.getZ();

            if (holdingItemType == Material.WATER_BUCKET) {
                world.setTypeUpdate(new BlockPosition(x, y, z), Blocks.WATER.getBlockData());
                player.setItemInHand(new ItemStack(Material.BUCKET));
                event.setCancelled(true);
            } else if (holdingItemType == Material.LAVA_BUCKET) {
                world.setTypeUpdate(new BlockPosition(x, y, z), Blocks.LAVA.getBlockData());
                player.setItemInHand(new ItemStack(Material.BUCKET));
                event.setCancelled(true);
            } else if (holdingItemType == Material.BUCKET) {
                
            }
        }
    }

    public List<Location> getLineBlocks(org.bukkit.World world, BlockPosition pos1, BlockPosition pos2) {
        List<Location> lineBlocks = new ArrayList<>();

        int x1 = pos1.getX();
        int y1 = pos1.getY();
        int z1 = pos1.getZ();

        int x2 = pos2.getX();
        int y2 = pos2.getY();
        int z2 = pos2.getZ();

        int dx = Math.abs(x2 - x1);
        int dy = Math.abs(y2 - y1);
        int dz = Math.abs(z2 - z1);

        int sx = x1 < x2 ? 1 : -1;
        int sy = y1 < y2 ? 1 : -1;
        int sz = z1 < z2 ? 1 : -1;

        int err1 = dx - dy;
        int err2 = dx - dz;

        while (true) {
            lineBlocks.add(new Location(world, x1, y1, z1));
            if (x1 == x2 && y1 == y2 && z1 == z2)
                break;
            int e2 = 2 * err1;
            int e3 = 2 * err2;
            if (e2 > -dy) {
                err1 -= dy;
                x1 += sx;
            }
            if (e2 < dx) {
                err1 += dx;
                y1 += sy;
            }
            if (e3 > -dz) {
                err2 -= dz;
                x1 += sx;
            }
            if (e3 < dx) {
                err2 += dx;
                z1 += sz;
            }
        }
        return lineBlocks;
    }

    public MovingObjectPosition getBucketMovingObject(World var1, EntityPlayer var2, boolean var3) {
        float var4 = var2.pitch;
        float var5 = var2.yaw;
        double var6 = var2.locX;
        double var8 = var2.locY + (double) var2.getHeadHeight();
        double var10 = var2.locZ;
        Vec3D var12 = new Vec3D(var6, var8, var10);
        float var13 = MathHelper.cos(-var5 * 0.017453292F - 3.1415927F);
        float var14 = MathHelper.sin(-var5 * 0.017453292F - 3.1415927F);
        float var15 = -MathHelper.cos(-var4 * 0.017453292F);
        float var16 = MathHelper.sin(-var4 * 0.017453292F);
        float var17 = var14 * var15;
        float var19 = var13 * var15;
        double var20 = 5.0;
        Vec3D var22 = var12.add((double) var17 * var20, (double) var16 * var20, (double) var19 * var20);
        return var1.rayTrace(var12, var22, var3, !var3, false);
    }
}
