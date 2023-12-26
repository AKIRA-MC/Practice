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
        return "Édition du kit " + kit.getName();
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
        if (savedInventory.isEmpty()) {
            player.getInventory().setContents(kit.getItems());
        } else {
            savedInventory.forEach((integer, itemStack) -> {
                for (ItemStack enchantedItem : enchantedItems) {
                    if (enchantedItem.getType() == itemStack.getType() && enchantedItem.getDurability() == itemStack.getDurability()) {
                        itemStack = new ItemBuilder(itemStack).addEnchantments(enchantedItem.getEnchantments()).toItemStack();
                    }
                }
                player.getInventory().setItem(integer, itemStack);
            });
        }
    }

    @Override
    public void onClose(Player player) {
        PracticeProfile profile = practiceEngine.getProfileHandler().getProfile(player);
        profile.refreshInventory();
    }

    @Override
    public Map<Integer, Button> getButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(0, new BackButton(oldMenu));
        buttons.put(1, new SaveInventoryButton());
        buttons.put(2, new ResetInventoryButton());
        buttons.put(3, new QuitEditorButton());
        buttons.put(4, new GlassButton(7));

        return buttons;
    }

    @Override
    public InventoryType getInventoryType() {
        return InventoryType.HOPPER;
    }

    private class SaveInventoryButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.INK_SACK).setDurability(10).setName("§a§lSauvegarder").setLore("§6§l» §eSauvegarder l'inventaire")
                    .toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            ProfileData profileData = practiceEngine.getProfileHandler().getProfileData(player.getUniqueId());
            profileData.saveInventory(kit, player.getInventory().getContents());
            player.sendMessage(CC.prefix("§aVotre inventaire a été sauvegardé."));
            BukkitAPI.getMenuHandler().openMenu(player, oldMenu);
        }
    }

    private class ResetInventoryButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.INK_SACK).setDurability(14).setName("§6§lRéinitialiser").setLore("§6§l» §eRéinitialiser l'inventaire")
                    .toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            player.getInventory().setContents(kit.getItems());
        }
    }

    private class QuitEditorButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.INK_SACK).setDurability(1).setName("§c§lQuitter").setLore("§6§l» §eQuitter l'édition du kit")
                    .toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            player.closeInventory();
        }
    }
}
