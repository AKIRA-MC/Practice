package fr.akiramc.practice.kit.menu;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.button.GlassButton;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.kit.Kit;
import fr.akiramc.practice.profile.data.ProfileData;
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

        ProfileData profileData = practiceEngine.getProfileHandler().getProfileData(player.getUniqueId());
        Season season = practiceEngine.getSeasonHandler().getCurrentSeason();
        int size = profileData.getSettings().isOnlyRanked() ? season.getKits().size() : (int) practiceEngine.getKitHandler().getKits()
                .stream().filter(Kit::isQueue).count();
        boolean smallKits = size <= 5;
        int reduced = smallKits ? 9 : 0;

        for (int i = 0; i < 9 * (smallKits ? 3 : 4); i++) {
            buttons.put(i, new GlassButton(7));
        }

        for (int i : new int[]{0, 1, 7, 8, 9, 17, 18 - reduced, 26 - reduced, 27 - reduced, 28 - reduced, 34 - reduced, 35 - reduced}) {
            buttons.put(i, new GlassButton(5));
        }

        if (profileData.getSettings().isOnlyRanked()) {
            int i = smallKits ? 11 : 10;
            for (Kit kit : season.getKits()) {
                if (kit.isRanked()) {
                    buttons.put(i, new KitButton(practiceEngine, RankedKitMenu.this, kit));
                    i++;
                }
            }
            for (int j = i; j < (smallKits ? 16 : 17); j++) {
                buttons.put(j, new GlassButton(8));
            }

            i = 19;
            for (Kit kit : season.getKits()) {
                if (!kit.isRanked()) {
                    buttons.put(i, new KitButton(practiceEngine, RankedKitMenu.this, kit));
                    i++;
                }
            }
            if (i != 19) {
                for (int j = i; j < 26; j++) {
                    buttons.put(j, new GlassButton(8));
                }
            }
        } else {
            int i = 10;
            for (Kit kit : practiceEngine.getKitHandler().getKits()) {
                if (kit.isQueue()) {
                    if (i == 17) {
                        i = 19;
                    }

                    buttons.put(i, new KitButton(practiceEngine, RankedKitMenu.this, kit));
                    i++;
                }
            }
            for (int j = i; j < 26; j++) {
                if (i == 17 || i == 18) {
                    continue;
                }

                buttons.put(j, new GlassButton(8));
            }
        }
        return buttons;
    }

    @Override
    public boolean isShowKitPlayers() {
        return false;
    }
}
