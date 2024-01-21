package fr.akiramc.practice.server.listeners;

import com.github.retrooper.packetevents.event.PacketListenerAbstract;
import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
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
        if (event.getPacketType() == PacketType.Play.Client.PLAYER_FLYING
                || event.getPacketType() == PacketType.Play.Client.WINDOW_CONFIRMATION
                || event.getPacketType() == PacketType.Play.Client.KEEP_ALIVE
                || event.getPacketType() == PacketType.Play.Client.PLAYER_ROTATION
                || event.getPacketType() == PacketType.Play.Client.PLAYER_POSITION
                || event.getPacketType() == PacketType.Play.Client.PLAYER_POSITION_AND_ROTATION
                || event.getPacketType() == PacketType.Play.Client.PLUGIN_MESSAGE
        ) {
            return;
        }

        Bukkit.broadcastMessage("Packet type is " + event.getPacketType());

//        if (event.getPacketType() == PacketType.Play.Client.PLAYER_BLOCK_PLACEMENT) {
//            Player player = (Player) event.getPlayer();
//            WrapperPlayClientPlayerBlockPlacement packet = new WrapperPlayClientPlayerBlockPlacement(event);
//            ItemStack itemStack = player.getItemInHand();
//
//            Material type = itemStack.getType();
//            if (!PLACEMENT_TYPES.contains(type) && !type.equals(EMPTY_BUCKET)) {
//                return;
//            }
//
//            if (packet.getBlockPosition().getY() <= 256) {
//                return;
//            }
//
////            event.setCancelled(true);
//            Block block = getFaceBlock(player, 7);
//            Location location = block.getLocation();
//
//            Bukkit.getScheduler().runTask(practiceEngine, () -> {
//                location.getBlock().setType(Material.OBSIDIAN);
//            });
//        }
    }

    public Block getFaceBlock(Player player, int distance) {
        // Obtenez le bloc cible
        Block targetBlock = player.getTargetBlock((HashSet<Byte>) null, distance);

        // Obtenez la face sur laquelle le joueur vise
        BlockFace targetFace = getTargetFace(player);

        // Retournez le bloc face logique en fonction de la face visée
        return targetBlock.getRelative(targetFace);
    }

    private BlockFace getTargetFace(Player player) {
        // Obtenez la direction du joueur
        BlockFace facing = getCardinalDirection(player.getLocation().getYaw());

        // La face visée est opposée à la direction du joueur
        return facing.getOppositeFace();
    }

    private BlockFace getCardinalDirection(float yaw) {
        // Convertissez l'angle du joueur en direction cardinale
        yaw = (yaw + 360) % 360;

        if (yaw >= 45 && yaw < 135) {
            return BlockFace.WEST;
        } else if (yaw >= 135 && yaw < 225) {
            return BlockFace.NORTH;
        } else if (yaw >= 225 && yaw < 315) {
            return BlockFace.EAST;
        } else {
            return BlockFace.SOUTH;
        }
    }
}
