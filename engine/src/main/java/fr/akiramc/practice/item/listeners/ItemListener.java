package fr.akiramc.practice.item.listeners;

import com.github.retrooper.packetevents.event.PacketListener;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.item.EngineItemHandler;
import fr.akiramc.practice.item.PracticeItem;
import fr.akiramc.practice.profile.PracticeProfile;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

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

        if (profile.getMatch() == null) {
            handleClickOrInteraction(player, itemStack, event);
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        ItemStack itemStack = event.getItem();
        PracticeProfile profile = practiceEngine.getProfileHandler().getProfile(player);

        if (event.getAction().name().contains("RIGHT") && profile.getMatch() == null) {
            handleClickOrInteraction(player, itemStack, event);
        }
    }


    private void handleClickOrInteraction(Player player, ItemStack itemStack, Cancellable cancellable) {
        PracticeProfile profile = practiceEngine.getProfileHandler().getProfile(player);

        if (itemStack == null || itemStack.getType() == Material.AIR || !itemStack.hasItemMeta() || !itemStack.getItemMeta().hasDisplayName()) {
            return;
        }

        PracticeItem item = itemHandler.getItemByItemStack(profile, player, itemStack);
        if (item == null) {
            return;
        }

        cancellable.setCancelled(true);
        if (itemHandler.isApplicable(item, profile)) {
            item.onClick(profile, player);
        }
    }
}
