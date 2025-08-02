package fr.akiramc.practice.item.listeners;

import com.github.retrooper.packetevents.event.PacketListener;
import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerBlockPlacement;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.item.EngineItemHandler;
import fr.akiramc.practice.item.PracticeItem;
import fr.akiramc.practice.profile.PracticeProfile;
import io.github.retrooper.packetevents.util.SpigotConversionUtil;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Optional;

@RequiredArgsConstructor
public class ItemListener implements Listener, PacketListener {
    private final PracticeEngine practiceEngine;
    private final EngineItemHandler itemHandler;

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        ItemStack itemStack = event.getCurrentItem();
        PracticeProfile profile = practiceEngine.getProfileHandler().getProfile(player);

        if (event.getAction() == InventoryAction.HOTBAR_SWAP || event.getAction() == InventoryAction.HOTBAR_MOVE_AND_READD) {
            int key = event.getHotbarButton();
            ItemStack hotbarItem = player.getInventory().getItem(key);
            if (hotbarItem != null && itemHandler.getItemByItemStack(profile, player, hotbarItem) != null) {
                event.setCancelled(true);
                return;
            }
        }

        handleClickOrInteraction(player, itemStack, event, null);
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        ItemStack itemStack = event.getItem();
        PracticeProfile profile = practiceEngine.getProfileHandler().getProfile(player);

        if (itemStack == null || itemStack.getType() == Material.AIR) {
            return;
        }

        handleClickOrInteraction(player, itemStack, event, null);
    }

    @Override
    public void onPacketReceive(PacketReceiveEvent event) {
        Player player = event.getPlayer();
        if (player == null) {
            return;
        }

        if (event.getPacketType() == PacketType.Play.Client.PLAYER_BLOCK_PLACEMENT) {
            WrapperPlayClientPlayerBlockPlacement wrapper = new WrapperPlayClientPlayerBlockPlacement(event);
            if (wrapper.getBlockPosition().getY() > 255) {
                return;
            }

            Optional<com.github.retrooper.packetevents.protocol.item.ItemStack> itemStack = wrapper.getItemStack();
            if (itemStack.isEmpty()) {
                return;
            }

            ItemStack bukkitItemStack = SpigotConversionUtil.toBukkitItemStack(itemStack.get());
            if (bukkitItemStack == null || bukkitItemStack.getType() == Material.AIR) {
                return;
            }

            handleClickOrInteraction(player, bukkitItemStack, null, event);
        }
    }


    private void handleClickOrInteraction(Player player, ItemStack itemStack, Cancellable cancellable, PacketReceiveEvent receiveEvent) {
        PracticeProfile profile = practiceEngine.getProfileHandler().getProfile(player);

        if (itemStack == null || itemStack.getType() == Material.AIR) {
            return;
        }

        PracticeItem item = itemHandler.getItemByItemStack(profile, player, itemStack);
        if (item == null) {
            return;
        }

        if (cancellable != null) {
            cancellable.setCancelled(true);
        }
        if (receiveEvent != null) {
            receiveEvent.setCancelled(true);
        }
        if (itemHandler.isApplicable(item, profile)) {
            if (receiveEvent != null) {
                Bukkit.getScheduler().runTask(practiceEngine, () -> item.onClick(profile, player));
            } else {
                item.onClick(profile, player);
            }
        }
    }
}
