package fr.akiramc.practice.arena.menu;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.arena.Arena;
import fr.akiramc.practice.kit.Kit;
import fr.akiramc.practice.profile.PracticeProfile;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

@Getter
@RequiredArgsConstructor
public abstract class AbstractArenaMenu extends PaginatedMenu {
    protected final PracticeEngine practiceEngine;

    protected final Kit kit;
    private final Menu oldMenu;

    @Override
    public String getPrePaginatedTitle(Player player) {
        return CC.translateOrDefault(player, "arena_selection_title", "Sélection d'arène");
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        for (Arena arena : practiceEngine.getArenaHandler().getArenas()) {
            if (this.isValid(arena) && arena.getKits().contains(kit)) {
                buttons.put(buttons.size(), new ArenaButton(arena));
            }
        }

        return buttons;
    }

    @Override
    public Map<Integer, Button> getGlobalButtons(Player player) {
        return Map.of(4, new Button() {
            @Override
            public ItemStack getItem(Player player) {
                return new ItemBuilder(Material.COMPASS).setName(
                        CC.translateOrDefault(player, "arena_random_title", "§6§LArène Aléatoire")
                    ).setLore(
                        CC.translateOrDefault(player, "arena_random_lore_1", "§7Permet de sélectionner une arène"),
                        CC.translateOrDefault(player, "arena_random_lore_2", "§7aléatoire pour le match."),
                        " ",
                        CC.translateOrDefault(player, "arena_confirm_selection", "§6§l»§r §eConfirmer la séléction")
                ).toItemStack();
            }

            @Override
            public void clicked(Player player, ClickType clickType) {
                PracticeProfile profile = practiceEngine.getProfileHandler().getProfile(player);
                onClick(profile, player, null, -1);
            }
        });
    }

    @Override
    public Menu getOldMenu() {
        return oldMenu;
    }

    @Override
    public int getGlassColor() {
        return 14;
    }

    public abstract boolean isValid(Arena arena);

    public abstract void onClick(PracticeProfile profile, Player player, Arena arena, int bestOf);

    @RequiredArgsConstructor
    private class ArenaButton extends Button {
        private final Arena arena;

        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(arena.getIconStack()).setName(
                    CC.translateOrDefault(player, "arena_name_formatted", "§6§l{0}", arena.getFormattedName())
                ).setLore(
                    CC.translateOrDefault(player, "arena_select_lore_1", "§7Permet de sélectionner cette"),
                    CC.translateOrDefault(player, "arena_select_lore_2", "§7arène pour le match."),
                    " ",
                    CC.translateOrDefault(player, "arena_confirm_selection", "§6§l»§r §eConfirmer la séléction")
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            PracticeProfile profile = practiceEngine.getProfileHandler().getProfile(player);
            onClick(profile, player, arena, -1);
        }
    }
}
