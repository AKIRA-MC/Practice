package fr.akiramc.practice.kit.menu;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.button.BackButton;
import fr.akiramc.bukkit.menu.button.GlassButton;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.kit.Kit;
import fr.akiramc.practice.profile.PracticeProfile;
import fr.akiramc.practice.profile.data.ProfileData;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.ItemStack;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
public class EditKitMenu extends Menu {
    private final PracticeEngine practiceEngine;

    private final Menu oldMenu;
    private final Kit kit;

    @Override
    public String getTitle(Player player) {
        return CC.translateOrDefault(player, "kit_edit_title", "Edit Kit {0}", kit.getName());
    }

    @Override
    public boolean isUpdateAfterClick() {
        return false;
    }

    @Override
    public boolean isAutoUpdate() {
        return false;
    }

    @Override
    public void onOpen(Player player) {
        ProfileData profileData = practiceEngine.getProfileHandler().getProfileData(player.getUniqueId());

        List<ItemStack> enchantedItems = Arrays.stream(kit.getItems())
                .filter(itemStack -> itemStack != null && itemStack.hasItemMeta() && itemStack.getItemMeta().hasEnchants())
                .toList();
        Map<Integer, ItemStack> savedInventory = profileData.getSavedInventory(kit);
        player.getInventory().clear();
        if (savedInventory.isEmpty()) {
            player.getInventory().setContents(kit.getItems());
        } else {
            getSavedInventoryOrDefault(kit, player, enchantedItems, savedInventory);
        }
    }

    public static void getSavedInventoryOrDefault(Kit kit, Player player, List<ItemStack> enchantedItems, Map<Integer, ItemStack> savedInventory) {
        savedInventory.forEach((integer, itemStack) -> {
            for (ItemStack enchantedItem : enchantedItems) {
                if (enchantedItem.getType() == itemStack.getType() && enchantedItem.getDurability() == itemStack.getDurability()) {
                    itemStack = new ItemBuilder(itemStack).addEnchantments(enchantedItem.getEnchantments()).toItemStack();
                }
            }
            player.getInventory().setItem(integer, itemStack);
        });
    }

    @Override
    public void onClose(Player player) {
        player.setItemOnCursor(null);
        ProfileData profileData = practiceEngine.getProfileHandler().getProfileData(player.getUniqueId());
        profileData.saveInventory(kit, player.getInventory().getContents().clone());
        practiceEngine.getProfileHandler().saveProfileData(profileData);
        player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "kit_inventory_saved", 
            "§aKit §2{0} §ainventory has been saved.", kit.getName()));
        player.playSound(player.getLocation(), Sound.LEVEL_UP, 1f, 1f);

        PracticeProfile profile = practiceEngine.getProfileHandler().getProfile(player);
        profile.refreshInventory();
    }

    @Override
    public Map<Integer, Button> getButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(0, new BackButton(oldMenu));
        buttons.put(1, new SaveEditorButton());
        buttons.put(2, new ResetInventoryButton());
        buttons.put(3, new GlassButton(7));
        buttons.put(4, new GlassButton(7));

        return buttons;
    }

    @Override
    public InventoryType getInventoryType() {
        return InventoryType.HOPPER;
    }

    private class ResetInventoryButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.INK_SACK).setDurability(14)
                    .setName(CC.translateOrDefault(player, "kit_reset_button_title", "§6§lReset"))
                    .setLore(
                        CC.translateOrDefault(player, "kit_reset_button_lore_1", "§7Reset your"),
                        CC.translateOrDefault(player, "kit_reset_button_lore_2", "§7kit §binventory§7."),
                        " ",
                        CC.translateOrDefault(player, "kit_reset_button_action", "§6§l»§r §eReset inventory")
                    ).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            player.setItemOnCursor(null);
            player.getInventory().setContents(kit.getItems());
            player.playSound(player.getLocation(), Sound.ITEM_PICKUP, 1f, 1f);
        }
    }

    private class SaveEditorButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.INK_SACK).setDurability(10)
                    .setName(CC.translateOrDefault(player, "kit_save_button_title", "§2§l✔ §a§lSave"))
                    .setLore(
                        CC.translateOrDefault(player, "kit_save_button_lore_1", "§7Save your"),
                        CC.translateOrDefault(player, "kit_save_button_lore_2", "§bkit §7inventory."),
                        " ",
                        CC.translateOrDefault(player, "kit_save_button_action", "§6§l»§r §eSave kit")
                    ).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            player.setItemOnCursor(null);
            BukkitAPI.getMenuHandler().openMenu(player, oldMenu);
        }
    }
}
