package fr.akiramc.practice.duel.menu;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.button.GlassButton;
import fr.akiramc.bukkit.menu.defaults.GlassMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.arena.Arena;
import fr.akiramc.practice.profile.PracticeProfile;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
public class BestOfMatchMenu extends GlassMenu {
    private final PracticeEngine practiceEngine;
    private final PracticeProfile targetProfile;
    private final Arena arena;
    private final DuelArenaMenu duelArenaMenu;
    private final boolean randomArena;

    @Override
    public String getTitle(Player player) {
        return CC.translateOrDefault(player, "duel_best_of_title", "Choisir le nombre de manches");
    }

    @Override
    public Map<Integer, Button> getAllButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        for (int i : new int[] {2, 3, 5, 6, 10, 16, 20, 21, 23, 24}) {
            buttons.put(i, new GlassButton(15));
        }

        for (int i : new int[] {4, 12, 14, 22}) {
            buttons.put(i, new GlassButton(7));
        }

        buttons.put(11, new BestOfButton(1));
        buttons.put(13, new BestOfButton(3));
        buttons.put(15, new BestOfButton(5));

        return buttons;
    }

    @Override
    public int getGlassColor() {
        return 4;
    }

    @RequiredArgsConstructor
    private class BestOfButton extends Button {
        private final int bestOf;

        @Override
        public ItemStack getItem(Player player) {
            PracticeProfile profile = practiceEngine.getProfileHandler().getProfile(player);
            return new ItemBuilder(Material.DIAMOND_SWORD).addEnchant(Enchantment.DURABILITY, 1).hideItemFlags()
                .setName(CC.translateOrDefault(player, "duel_best_of_item_title", "§6§lBest Of {0}", String.valueOf(bestOf)))
                .setLore(
                    CC.translateOrDefault(player, "duel_best_of_lore_1", "§7Permet de sélectionner le nombre"),
                    CC.translateOrDefault(player, "duel_best_of_lore_2", "§7de manches pour le duel."),
                    " ",
                    CC.translateOrDefault(player, "duel_confirm_selection", "§6§l»§r §eConfirmer la séléction")
                ).setAmount(bestOf).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            PracticeProfile profile = practiceEngine.getProfileHandler().getProfile(player);
            duelArenaMenu.onClick(profile, player, arena, bestOf);
        }
    }
}
