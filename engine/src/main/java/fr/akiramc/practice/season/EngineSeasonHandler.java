package fr.akiramc.practice.season;

import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.kit.Kit;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;

public class EngineSeasonHandler implements SeasonHandler {
    private final PracticeEngine practiceEngine;

    public EngineSeasonHandler(PracticeEngine practiceEngine) {
        this.practiceEngine = practiceEngine;
    }

    @Override
    public Season getCurrentSeason() {
        return Season.ONE;
    }

    @Override
    public Season getSeason(int season) {
        return Arrays.stream(Season.values()).filter(s -> s.getId() == season).findFirst().orElse(null);
    }

    @Override
    public List<Kit> getCurrentSeasonKits() {
        return this.getCurrentSeason().getKits();
    }
}
