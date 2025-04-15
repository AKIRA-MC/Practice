package fr.akiramc.practice.kit.menu;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.button.BackButton;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.kit.Kit;
import fr.akiramc.practice.profile.PracticeProfile;
import fr.akiramc.practice.profile.data.ProfileData;
import lombok.RequiredArgsConstructor;
import net.minecraft.server.v1_8_R3.*;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.craftbukkit.v1_8_R3.inventory.CraftItemStack;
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
        player.sendMessage(CC.prefix("§aL'inventaire du kit §2" + kit.getName() + " §aa bien été sauvegardé.", CC.AKIRA_PREFIX));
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

        return buttons;
    }

    @Override
    public InventoryType getInventoryType() {
        return InventoryType.HOPPER;
    }

    private class ResetInventoryButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.INK_SACK).setDurability(14).setName("§6§lRéinitialiser").setLore(
                    "§7Permet de §6réinitialiser",
                    "§7votre inventaire du §bkit§7.",
                    " ",
                    "§6§l»§r §eRéinitialiser l'inventaire"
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
            return new ItemBuilder(Material.INK_SACK).setDurability(10).setName("§2§l✔ §a§lSauvegarder").setLore(
                    "§7Permet de §asauvegarder§7",
                    "§7l'inventaire du §bkit§7.",
                    " ",
                    "§6§l»§r §eSauvegarder le kit"
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            player.setItemOnCursor(null);
            BukkitAPI.getMenuHandler().openMenu(player, oldMenu);
        }
    }
}
