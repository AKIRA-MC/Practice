package fr.akiramc.practice.server.overrider;

import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.overrider.MenuOverrider;
import fr.akiramc.bukkit.player.menu.settings.SettingsMenu;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.match.menu.MatchHistoryMenu;
import fr.akiramc.practice.profile.menu.PracticeStatsMenu;

public class PracticeMenuOverrider implements MenuOverrider {
    private final PracticeEngine practiceEngine;

    public PracticeMenuOverrider(PracticeEngine practiceEngine) {
        this.practiceEngine = practiceEngine;
    }

    @Override
    public Class<? extends Menu> getSettingsMenu() {
        return SettingsMenu.class;
    }

    @Override
    public Class<? extends Menu> getMatchHistoryMenu() {
        return MatchHistoryMenu.class;
    }

    @Override
    public Class<? extends Menu> getStatisticsMenu() {
        return PracticeStatsMenu.class;
    }
}
