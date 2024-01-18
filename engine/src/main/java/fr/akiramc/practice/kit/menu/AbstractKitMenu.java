package fr.akiramc.practice.kit.menu;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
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

@RequiredArgsConstructor
public abstract class AbstractKitMenu extends Menu {
    protected final PracticeEngine practiceEngine;

    public abstract boolean isShowKitPlayers();

    public abstract void onClick(Player player, Kit kit);

    public abstract boolean isQueueMenu();

    @RequiredArgsConstructor
    public class KitButton extends Button {
        private final Kit kit;

        @Override
        public ItemStack getItem(Player player) {
            PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player);
            int playingSize = kit.getPlayingSize();
            int queueingSize = practiceEngine.getMatchHandler().getQueueingProfiles(kit).size();
            boolean isInQueue = practiceProfile.getQueue(kit) != null;

            List<String> lore = new ArrayList<>();
            if (isShowKitPlayers()) {
                lore.add(" §8» §7En Fight : §e" + playingSize);
                lore.add(" §8» §7En Queue : §e" + queueingSize);
                lore.add(" ");
            }
            lore.add(isInQueue && isQueueMenu() ? "§4§l» §cVous êtes déjà en queue" : "§6§l» §eSélectionner ce kit");

            ItemBuilder itemBuilder = new ItemBuilder(kit.getIconStack()).setAmount(isShowKitPlayers() ? playingSize + queueingSize : 1)
                    .setName("§6§l" + kit.getName()).setLore(lore);
            if (isInQueue && isQueueMenu()) {
                itemBuilder.addEnchant(Enchantment.DURABILITY, 1);
            }
            return itemBuilder.toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            onClick(player, kit);
        }
    }
}
