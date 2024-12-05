package fr.akiramc.practice.kit.menu;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.kit.Kit;
import fr.akiramc.practice.profile.PracticeProfile;
import lombok.RequiredArgsConstructor;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public interface AbstractKitMenu {
    boolean isShowKitPlayers();

    void onClick(Player player, Kit kit);

    boolean isQueueMenu();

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
            if (abstractKitMenu.isShowKitPlayers()) {
                lore.add(" §8» §7En Fight: §e" + playingSize);
                lore.add(" §8» §7En Queue: §e" + queueingSize);
                lore.add(" ");
            }
            lore.add(isInQueue && abstractKitMenu.isQueueMenu() ? "§4§l» §cVous êtes déjà en queue" : "§6§l» §eSélectionner ce kit");

            ItemBuilder itemBuilder = new ItemBuilder(kit.getIconStack(player)).setAmount(abstractKitMenu.isShowKitPlayers() ? playingSize + queueingSize : 1)
                    .setName("§6§l" + kit.getName()).setLore(lore);
            if (isInQueue && abstractKitMenu.isQueueMenu()) {
                itemBuilder.addEnchant(Enchantment.DURABILITY, 1);
            }
            return itemBuilder.toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            abstractKitMenu.onClick(player, kit);
        }
    }
}
