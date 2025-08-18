package fr.akiramc.practice.season;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.kit.EngineKit;
import fr.akiramc.practice.kit.Kit;
import fr.akiramc.practice.season.command.types.SeasonType;
import fr.akiramc.shared.profile.practice.PracticeSeason;

import java.util.*;

public class EngineSeasonHandler implements SeasonHandler {
    private final PracticeEngine practiceEngine;

    private final Map<PracticeSeason, List<Kit>> cacheKits = new HashMap<>();

    private final List<Kit> randomKits = new ArrayList<>();

    public EngineSeasonHandler(PracticeEngine practiceEngine) {
        this.practiceEngine = practiceEngine;

        BukkitAPI.getCommandHandler().registerType(new SeasonType(this), PracticeSeason.class);
    }

    @Override
    public PracticeSeason getCurrentSeason() {
        return PracticeSeason.ONE;
    }

    @Override
    public PracticeSeason getSeason(int season) {
        return Arrays.stream(PracticeSeason.values()).filter(s -> s.getId() == season).findFirst().orElse(null);
    }

    @Override
    public List<Kit> getCurrentSeasonKits() {
        return getSeasonKit(getCurrentSeason());
    }

    @Override
    public List<Kit> getSeasonKit(PracticeSeason season) {
        if (!cacheKits.containsKey(season)) {
            List<Kit> kits = new ArrayList<>();
            for (String ladder : season.getLadders()) {
                Kit kit = practiceEngine.getKitHandler().getKit(ladder);
                if (kit != null) {
                    kits.add(kit);
                }
            }
            cacheKits.put(season, kits);
        }

        return cacheKits.get(season);
    }

    @Override
    public Collection<Kit> getRandomKits() {
        if (randomKits.isEmpty()) {
            List<String> randomKitsNames = List.of("Soup", "EHG", "Archer", "Diamond", "Classic", "SG", "Debuff", "Gapple", "Sumo", "Timolia", "BuildUHC", "BorderUHC");
            for (String kitName : randomKitsNames) {
                Kit kit = practiceEngine.getKitHandler().getKit(kitName);
                if (kit != null) {
                    randomKits.add(kit);
                }
            }
        }
        return Collections.unmodifiableCollection(randomKits);
    }

    @Override
    public EngineKit getRandomKit() {
        List<Kit> kits = new ArrayList<>(getRandomKits());

        if (kits.isEmpty()) {
            return null;
        }

        Random random = new Random();
        int index = random.nextInt(kits.size());
        return (EngineKit) kits.get(index);
    }
}
