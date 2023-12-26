package fr.akiramc.practice.world.listeners;

import com.github.retrooper.packetevents.event.PacketListenerAbstract;
import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.protocol.item.ItemStack;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.protocol.player.ClientVersion;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerBlockPlacement;
import fr.akiramc.practice.PracticeEngine;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

import java.util.Optional;

@RequiredArgsConstructor
public class FixListener extends PacketListenerAbstract {
    private final PracticeEngine practiceEngine;

    @Override
    public void onPacketReceive(PacketReceiveEvent event) {
//        if (event.getPacketType() == PacketType.Play.Client.PLAYER_BLOCK_PLACEMENT) {
//            WrapperPlayClientPlayerBlockPlacement packet = new WrapperPlayClientPlayerBlockPlacement(event);
//            Optional<ItemStack> optionalItemStack = packet.getItemStack();
//
//            if (optionalItemStack.isEmpty()) {
//                return;
//            }
//            ItemStack itemStack = optionalItemStack.get();
//            int id = itemStack.getType().getId(ClientVersion.V_1_8);
//
//            if (id == 327 || id == 326) {
//                // check 1 tick after if the lava or water is there server side, if not force place it
//                Player player = (Player) event.getPlayer();
//                Block block = player.getWorld().getBlockAt(
//                        packet.getBlockPosition().getX(),
//                        packet.getBlockPosition().getY(),
//                        packet.getBlockPosition().getZ()
//                );
//                boolean canPlace = block.getType() == Material.AIR &&
//                        player.getLocation().distance(block.getLocation()) < 6;
//                int playerSlot = player.getInventory().getHeldItemSlot();
//
//                Bukkit.getScheduler().runTaskLater(practiceEngine, () -> {
//                    if (canPlace && player.getInventory().getHeldItemSlot() == playerSlot) {
//                        player.sendBlockChange(block.getLocation(), Material.STATIONARY_WATER, (byte) 0);
//                    }
//                }, 1);
//            }
//        }
    }
}
