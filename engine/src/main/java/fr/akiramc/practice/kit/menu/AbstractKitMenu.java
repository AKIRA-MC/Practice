package fr.akiramc.practice.kit.menu;

import com.google.common.base.Strings;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.kit.Kit;
import fr.akiramc.practice.profile.PracticeProfile;
import lombok.RequiredArgsConstructor;
import net.minecraft.server.v1_8_R3.NBTTagCompound;
import org.bukkit.Material;
import org.bukkit.craftbukkit.v1_8_R3.inventory.CraftItemStack;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public interface AbstractKitMenu {
    boolean isShowKitPlayers();

    void onClick(Player player, Kit kit);

    boolean isQueueMenu();

    default List<String> getCustomStartLore() {
        return new ArrayList<>();
    }

    @RequiredArgsConstructor
    class KitButton extends Button {
        private final PracticeEngine practiceEngine;
        private final AbstractKitMenu abstractKitMenu;
        private final Kit kit;

        @Override
        public ItemStack getItem(Player player) {
            PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player);
            int playingSize = kit.getPlayingSize();
            int queueingSize = practiceEngine.getMatchHandler().getQueueingProfiles(kit).size();
            boolean isInQueue = practiceProfile.getQueue(kit) != null;

            List<String> lore = new ArrayList<>();
            List<String> customStartLore = abstractKitMenu.getCustomStartLore();
            if (!customStartLore.isEmpty()) {
                lore.addAll(customStartLore);
                lore.add(" ");
            }

            if (abstractKitMenu.isShowKitPlayers()) {
                List<String> format = Arrays.stream(formatLine(CC.translate(player, "kits.description." + kit.getName().toLowerCase()), 30, 30, 0)
                        .split("\n")).toList();
                for (String s : format) {
                    lore.add("§7" + s);
                }
                lore.add(" ");
                lore.add(" §a▪ §fEn fight: §a" + playingSize);
                lore.add(" §a▪ §fEn queue: §a" + queueingSize);
                lore.add(" ");
            }
            lore.add(isInQueue && abstractKitMenu.isQueueMenu() ? "§4§l» §cDéjà en queue" : abstractKitMenu.isQueueMenu() ? "§6§l» §eRejoindre la queue" : "§6§l» §eSélectionner ce kit");

            ItemStack iconStack = kit.getIconStack(player);
            ItemBuilder itemBuilder = new ItemBuilder(iconStack).setAmount(abstractKitMenu.isShowKitPlayers() ? playingSize + queueingSize : 1)
                    .setName("§6§l" + kit.getName()).setLore(lore);

            if (isInQueue && abstractKitMenu.isQueueMenu()) {
                if (iconStack.getType() != Material.SKULL_ITEM) {
                    if (iconStack.getType() == Material.GOLDEN_APPLE) {
                        itemBuilder.setDurability((short) 1);
                    } else {
                        // Add enchant but then specifically hide it for 1.7.10 clients
                        itemBuilder.addEnchant(Enchantment.DURABILITY, 1).hideItemFlags();
                    }
                }

                // Convert to ItemStack after modifications
                ItemStack itemStack = itemBuilder.toItemStack();

                // Apply lunar glint tag
                NBTTagCompound lunarTag = new NBTTagCompound();
                lunarTag.setString("glint", "#00FFFF");

                net.minecraft.server.v1_8_R3.ItemStack nmsItem = CraftItemStack.asNMSCopy(itemStack);
                NBTTagCompound tag = (nmsItem.hasTag()) ? nmsItem.getTag() : new NBTTagCompound();

                tag.set("lunar", lunarTag);
                nmsItem.setTag(tag);

                return CraftItemStack.asBukkitCopy(nmsItem);
            }

            return itemBuilder.toItemStack();
        }

        private String formatLine(String line, int maxChar, int firstMaxChar, int margin) {
            StringBuilder formattedLine = new StringBuilder();
            String[] words = line.split(" ");
            int currentChar = 0;

            boolean firstLine = true;
            for (String word : words) {
                int length = word.replaceAll("§.", "").length();

                if (currentChar + length > (firstLine ? firstMaxChar : maxChar)) {
                    firstLine = false;
                    formattedLine.append("\n");
                    formattedLine.append(Strings.repeat(" ", Math.max(0, margin)));
                    currentChar = 0;
                }
                formattedLine.append(word).append(" ");
                currentChar += length + 1;
            }

            return formattedLine.toString();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            abstractKitMenu.onClick(player, kit);
        }
    }
}
