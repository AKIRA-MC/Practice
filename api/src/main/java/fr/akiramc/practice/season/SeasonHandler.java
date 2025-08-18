package fr.akiramc.practice.season;

import fr.akiramc.practice.kit.Kit;
import fr.akiramc.shared.profile.practice.PracticeSeason;

import java.util.Collection;
import java.util.List;

public interface SeasonHandler {
    PracticeSeason getCurrentSeason();

    PracticeSeason getSeason(int season);

    Collection<Kit> getCurrentSeasonKits();

    List<Kit> getSeasonKit(PracticeSeason season);

    Collection<Kit> getRandomKits();

    Kit getRandomKit();
}
