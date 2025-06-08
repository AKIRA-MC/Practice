package fr.akiramc.practice.kit.menu;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.button.BackButton;
import fr.akiramc.bukkit.menu.button.GlassButton;
import fr.akiramc.bukkit.menu.pagination.big.BigPaginatedMenu;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.kit.Kit;
import fr.akiramc.practice.profile.PracticeProfile;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;

public abstract class SimpleKitMenu extends BigPaginatedMenu implements AbstractKitMenu {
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
        int maxPosition = getPage() * 28;
        for (Kit kit : practiceEngine.getKitHandler().getKits()) {
            if (isValid(practiceProfile, player, kit)) {
                int position = kit.getPosition();
                if (position == -1){
                    continue;
                }

                buttons.put(position, new KitButton(practiceEngine, SimpleKitMenu.this, kit));
            }
        }

        for (int i = 0; i < maxPosition; i++) {
            if (!buttons.containsKey(i)) {
                buttons.put(i, new GlassButton(8));
            }
        }

        if (oldMenu != null) {
            buttons.put(40, new BackButton(oldMenu));
        }

        return buttons;
    }

    @Override
    public Map<Integer, Button> getGlobalButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        for (int i = 2; i < 7; i++) {
            buttons.put(i, new GlassButton(7));
        }

        for (int i = 47; i < 52; i++) {
            buttons.put(i, new GlassButton(7));
        }

        buttons.put(18, new GlassButton(7));
        buttons.put(27, new GlassButton(7));
        buttons.put(26, new GlassButton(7));
        buttons.put(35, new GlassButton(7));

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
