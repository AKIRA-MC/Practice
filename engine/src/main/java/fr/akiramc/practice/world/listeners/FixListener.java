package fr.akiramc.practice.world.listeners;

import com.github.retrooper.packetevents.event.PacketListenerAbstract;
import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.util.Vector3i;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerBlockPlacement;
import fr.akiramc.practice.PracticeEngine;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

import java.util.HashSet;
import java.util.List;

@RequiredArgsConstructor
public class FixListener extends PacketListenerAbstract {
    private final PracticeEngine practiceEngine;

    public static final List<Material> PLACEMENT_TYPES = List.of(
            Material.LAVA_BUCKET,
            Material.WATER_BUCKET
    );
    public static final Material EMPTY_BUCKET = Material.BUCKET;

    @Override
    public void onPacketReceive(PacketReceiveEvent event) {
        if (event.getPacketType() == PacketType.Play.Client.PLAYER_BLOCK_PLACEMENT) {
            Player player = (Player) event.getPlayer();
            WrapperPlayClientPlayerBlockPlacement packet = new WrapperPlayClientPlayerBlockPlacement(event);
            ItemStack itemStack = player.getItemInHand();

            Material type = itemStack.getType();
            if (!PLACEMENT_TYPES.contains(type) && !type.equals(EMPTY_BUCKET)) {
                return;
            }

            Bukkit.broadcastMessage("BLOCK POSITION LOCS: " + packet.getBlockPosition().getX() + " " +
                    packet.getBlockPosition().getY() + " " + packet.getBlockPosition().getZ());
            event.setCancelled(true);
            Location targetBlock = player.getTargetBlock((HashSet<Byte>) null, 5).getLocation();
            Block block = targetBlock.getBlock();
            BlockFace blockFace = this.getBlockFacing(block, player.getLocation().getDirection());

            int offsetX = blockFace.getModX();
            int offsetY = blockFace.getModY();
            int offsetZ = blockFace.getModZ();
            Location newLocation = new Location(player.getWorld(),
                    block.getX() + offsetX,
                    block.getY() + offsetY,
                    block.getZ() + offsetZ
            );
            Bukkit.getScheduler().runTask(practiceEngine, () -> {
                newLocation.getBlock().setType(Material.OBSIDIAN);
            });
        }
    }

    // get the block that must be placed logically, the block if the facing block
    private BlockFace getBlockFacing(Block block, Vector direction) {
        Vector3i blockPosition = new Vector3i(block.getX(), block.getY(), block.getZ());
        Vector3i directionPosition = new Vector3i(direction.getBlockX(), direction.getBlockY(), direction.getBlockZ());
        Vector3i result = blockPosition.add(directionPosition);
        return BlockFace.valueOf(result.toString());
    }
}
