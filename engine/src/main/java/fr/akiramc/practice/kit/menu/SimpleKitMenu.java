package fr.akiramc.practice.kit.menu;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.button.BackButton;
import fr.akiramc.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.kit.Kit;
import fr.akiramc.practice.profile.PracticeProfile;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;

public abstract class SimpleKitMenu extends PaginatedMenu implements AbstractKitMenu {
    protected final PracticeEngine practiceEngine;
    private final Menu oldMenu;

    public SimpleKitMenu(PracticeEngine practiceEngine, Menu oldMenu) {
        this.practiceEngine = practiceEngine;
        this.oldMenu = oldMenu;
    }

    @Override
    public int getGlassColor() {
        return 3;
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player);
        for (Kit kit : practiceEngine.getKitHandler().getKits()) {
            if (isValid(practiceProfile, player, kit)) {
                buttons.put(buttons.size(), new KitButton(practiceEngine, SimpleKitMenu.this, kit));
            }
        }

        if (oldMenu != null) {
            int size = size(buttons);
            buttons.put(size + 5, new BackButton(oldMenu));
        }

        return buttons;
    }

    @Override
    public Menu getOldMenu() {
        return oldMenu;
    }

    public abstract boolean isValid(PracticeProfile profile, Player player, Kit kit);

    @Override
    public boolean isShowKitPlayers() {
        return false;
    }

    @Override
    public boolean isQueueMenu() {
        return false;
    }
}
