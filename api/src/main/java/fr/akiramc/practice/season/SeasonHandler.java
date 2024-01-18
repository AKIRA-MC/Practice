package fr.akiramc.practice.season;

import fr.akiramc.practice.kit.Kit;

import java.util.Collection;
import java.util.List;

public interface SeasonHandler {
    Season getCurrentSeason();

    Season getSeason(int season);

    Collection<Kit> getCurrentSeasonKits();
}
