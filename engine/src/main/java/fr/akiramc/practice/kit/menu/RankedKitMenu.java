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

        for (int i = 0; i < 9 * 3; i++) {
            buttons.put(i, new GlassButton(7));
        }
        
        Season season = practiceEngine.getSeasonHandler().getCurrentSeason();
        int i = 10;
        for (Kit kit : season.getKits()) {
            if (kit.isRanked()) {
                buttons.put(i, new KitButton(practiceEngine, RankedKitMenu.this, kit));
                i++;
            }
        }
        buttons.put(i++, new GlassButton(8));
        for (Kit kit : season.getKits()) {
            if (!kit.isRanked()) {
                buttons.put(i, new KitButton(practiceEngine, RankedKitMenu.this, kit));
                i++;
            }
        }
        return buttons;
    }

    @Override
    public boolean isShowKitPlayers() {
        return false;
    }
}
