package fr.akiramc.practice.profile.menu;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.button.GlassButton;
import fr.akiramc.bukkit.menu.defaults.GlassMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.profile.EnginePracticeProfile;
import fr.akiramc.practice.profile.PracticeProfile;
import fr.akiramc.shared.API;
import fr.akiramc.shared.util.chat.SharedColor;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.tuple.Triple;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
public class NameColorMenu extends GlassMenu {
    public static final List<Triple<SharedColor, DyeColor, Boolean>> COLORS = List.of(
            Triple.of(SharedColor.GRAY, DyeColor.SILVER, false),
            Triple.of(SharedColor.WHITE, DyeColor.WHITE, false),
            Triple.of(SharedColor.AQUA, DyeColor.LIGHT_BLUE, false),
            Triple.of(SharedColor.GREEN, DyeColor.LIME, false),
            Triple.of(SharedColor.RED, DyeColor.RED, false),
            Triple.of(SharedColor.YELLOW, DyeColor.YELLOW, false),
            Triple.of(SharedColor.LIGHT_PURPLE, DyeColor.MAGENTA, false),

            Triple.of(SharedColor.DARK_GRAY, DyeColor.GRAY, true),
            Triple.of(SharedColor.BLUE, DyeColor.BLUE, true),
            Triple.of(SharedColor.DARK_AQUA, DyeColor.CYAN, true),
            Triple.of(SharedColor.DARK_GREEN, DyeColor.GREEN, true),
            Triple.of(SharedColor.DARK_RED, null, true),
            Triple.of(SharedColor.GOLD, DyeColor.ORANGE, true),
            Triple.of(SharedColor.DARK_PURPLE, DyeColor.PURPLE, true)
    );

    private final PracticeEngine practiceEngine;

    @Override
    public String getTitle(Player player) {
        return CC.translateOrDefault(player, "name_color_menu_title", "Couleur du pseudo");
    }

    @Override
    public Map<Integer, Button> getAllButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        for (int i = 2; i < 7; i++) {
            buttons.put(i, new GlassButton(7));
        }

        for (int i = 29; i < 34; i++) {
            buttons.put(i, new GlassButton(7));
        }

        int i = 10;
        for (Triple<SharedColor, DyeColor, Boolean> color : COLORS) {
            buttons.put(i++, new ColorButton(color.getLeft(), color.getMiddle(), color.getRight()));

            if (i == 17) {
                i = 19;
            }
        }

        return buttons;
    }

    @Override
    public int getGlassColor() {
        return 15;
    }

    @RequiredArgsConstructor
    private class ColorButton extends Button {
        private final SharedColor color;
        private final DyeColor middle;
        private final boolean liteOnly;

        @Override
        public ItemStack getItem(Player player) {
            PracticeProfile profile = practiceEngine.getProfileHandler().getProfile(player);
            boolean prime = profile.hasPrime(player);
            boolean selected = profile.getNameColor().equals(color);

            String name = color.toString() + "§l" + CC.translate(player, "color_" + color.getName());
            ItemBuilder itemBuilder = new ItemBuilder(middle == null ? Material.REDSTONE : Material.INK_SACK).setLore(
                    CC.translateOrDefault(player, "name_color_lore_1", "§7Change la couleur de ton"),
                    CC.translateOrDefault(player, "name_color_lore_2", "§7pseudo."),
                    " "
            ).setDurability(middle == null ? 0 : middle.getDyeData());
            if (!prime && liteOnly) {
                name += " " + CC.translateOrDefault(player, "name_color_locked", "§c§oNon débloqué");
                itemBuilder.addLoreLine(CC.translateOrDefault(player, "name_color_prime_1", " §f[§e⭐§f] §eAchète le §6§LPrime§e pour"));
                itemBuilder.addLoreLine(CC.translateOrDefault(player, "name_color_prime_2", "     §edébloquer cette couleur."));
                itemBuilder.addLoreLine(" ");
                itemBuilder.addLoreLine(CC.translateOrDefault(player, "name_color_not_unlocked", "§4§l» §c§mNon débloqué"));
            } else {
                if (selected) {
                    itemBuilder.addLoreLine(CC.translateOrDefault(player, "name_color_already_selected", "§4§l» §c§mDéjà sélectionnée"));
                    itemBuilder.addEnchant(Enchantment.DURABILITY, 1).hideItemFlags();
                } else {
                    itemBuilder.addLoreLine(CC.translateOrDefault(player, "name_color_click_to_select", "§6§l» §eClique pour sélectionner"));
                }
            }

            itemBuilder.setName(name);
            return itemBuilder.toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            EnginePracticeProfile profile = practiceEngine.getProfileHandler().getProfile(player);
            if (!profile.hasPrime(player) && liteOnly) {
                return;
            }

            if (profile.getNameColor().equals(color)) {
                return;
            }

            profile.setNameColor(color);
            API.getProfileHandler().setColor(player.getUniqueId(), color);
            String colorName = CC.translate(player, "color_" + color.getName());

            player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "name_color_changed", "Vous avez changé la couleur de votre pseudo en {0}", color + colorName));
            player.playSound(player.getLocation(), Sound.ORB_PICKUP, 1f, 1f);
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }
}
