package fr.akiramc.practice.season;

import fr.akiramc.practice.Practice;
import fr.akiramc.practice.kit.Kit;

import java.util.*;

public enum Season {
    ONE(1, "I", List.of(
            "AllStars",
            "UHC",
            "CaveUHC",
            "HG-Simulator",
            "NoDebuff",
            "SkyWars",
            "Random"
    ), 1744387200000L, 1744491600000L);

    private final int id;
    private final String name;
    private final List<String> ladders;
    private List<Kit> kits;

    private final long startDate;
    private final long endDate;

    Season(int id, String name, List<String> ladders, long startDate, long endDate) {
        this.id = id;
        this.name = name;
        this.ladders = ladders;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public List<Kit> getKits() {
        if (kits == null) {
            kits = new ArrayList<>();

            for (String ladder : ladders) {
                kits.add(Practice.getKitHandler().getKit(ladder));
            }
        }

        return Collections.unmodifiableList(kits);
    }

    public long getEndDate() {
        return endDate;
    }

    public long getStartDate() {
        return startDate;
    }
}
