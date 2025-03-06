package fr.akiramc.practice.kit.menu;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.button.GlassButton;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.kit.Kit;
import fr.akiramc.practice.season.Season;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;

public abstract class RankedKitMenu extends Menu implements AbstractKitMenu {
    private final PracticeEngine practiceEngine;

    public RankedKitMenu(PracticeEngine practiceEngine) {
        this.practiceEngine = practiceEngine;
    }

    @Override
    public Map<Integer, Button> getButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        for (int i = 0; i < 9 * 4; i++) {
            buttons.put(i, new GlassButton(7));
        }

        for (int i : new int[] {0, 1, 7, 8, 9, 17, 18, 26, 27, 28, 34, 35}) {
            buttons.put(i, new GlassButton(5));
        }
        
        Season season = practiceEngine.getSeasonHandler().getCurrentSeason();
        int i = 10;
        for (Kit kit : season.getKits()) {
            if (kit.isRanked()) {
                buttons.put(i, new KitButton(practiceEngine, RankedKitMenu.this, kit));
                i++;
            }
        }
        for (int j = i; j < 17; j++) {
            buttons.put(j, new GlassButton(8));
        }

        i = 19;
        for (Kit kit : season.getKits()) {
            if (!kit.isRanked()) {
                buttons.put(i, new KitButton(practiceEngine, RankedKitMenu.this, kit));
                i++;
            }
        }
        for (int j = i; j < 26; j++) {
            buttons.put(j, new GlassButton(8));
        }
        return buttons;
    }

    @Override
    public boolean isShowKitPlayers() {
        return false;
    }
}
