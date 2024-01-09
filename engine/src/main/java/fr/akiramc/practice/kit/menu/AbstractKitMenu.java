package fr.akiramc.practice.kit.menu;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.pagination.reduced.ReducedPaginatedMenu;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
public abstract class AbstractKitMenu extends ReducedPaginatedMenu {
    protected final PracticeEngine practiceEngine;
    private final Menu oldMenu;

    @Override
    public String getPrePaginatedTitle(Player p0) {
        return "Séléction de kit";
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        PracticeProfile profile = practiceEngine.getProfileHandler().getProfile(player);
        for (Kit kit : practiceEngine.getKitHandler().getKits()) {
            if (this.isValid(profile, player, kit)) {
                buttons.put(buttons.size(), new KitButton(kit));
            }
        }

        return buttons;
    }

    @Override
    public Menu getOldMenu() {
        return oldMenu;
    }

    @Override
    public int getGlassColor() {
        return 4;
    }

    @Override
    public boolean hasHeader() {
        return false;
    }

    public abstract boolean isShowKitPlayers();

    public abstract boolean isValid(PracticeProfile profile, Player player, Kit kit);

    public abstract void onClick(Player player, Kit kit);

    public boolean shouldUpdateAfterClick() {
        return false;
    }

    @RequiredArgsConstructor
    private class KitButton extends Button {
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
            lore.add(isInQueue ? "§4§l» §cVous êtes déjà en queue" : "§6§l» §eSélectionner ce kit");

            ItemBuilder itemBuilder = new ItemBuilder(kit.getIconStack()).setAmount(isShowKitPlayers() ? playingSize + queueingSize : 1)
                    .setName("§6§l" + kit.getName()).setLore(lore);
            if (isInQueue) {
                itemBuilder.addEnchant(Enchantment.DURABILITY, 1);
            }
            return itemBuilder.toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            onClick(player, kit);
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return shouldUpdateAfterClick();
        }
    }
}
