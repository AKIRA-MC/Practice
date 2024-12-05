package fr.akiramc.practice.arena.menu;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.pagination.reduced.ReducedPaginatedMenu;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.arena.Arena;
import fr.akiramc.practice.kit.Kit;
import fr.akiramc.practice.profile.PracticeProfile;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
public abstract class AbstractArenaMenu extends ReducedPaginatedMenu {
    protected final PracticeEngine practiceEngine;

    protected final Kit kit;
    private final Menu oldMenu;

    @Override
    public String getPrePaginatedTitle(Player player) {
        return "Séléction de kit";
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
    public Menu getOldMenu() {
        return oldMenu;
    }

    @Override
    public int getGlassColor() {
        return 14;
    }

    @Override
    public boolean hasHeader() {
        return false;
    }

    public abstract boolean isValid(Arena arena);

    public abstract void onClick(PracticeProfile profile, Player player, Arena arena);

    @RequiredArgsConstructor
    private class ArenaButton extends Button {
        private final Arena arena;

        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(arena.getIconStack()).setName("§6§l" + arena.getFormattedName())
                    .setLore("§6§l» §eSélectionner cette arène").toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            PracticeProfile profile = practiceEngine.getProfileHandler().getProfile(player);
            onClick(profile, player, arena);
        }
    }
}
