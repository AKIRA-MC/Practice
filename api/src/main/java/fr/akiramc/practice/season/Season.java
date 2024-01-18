package fr.akiramc.practice.season;

import fr.akiramc.practice.Practice;
import fr.akiramc.practice.kit.Kit;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

public enum Season {
    ONE(1, "I", List.of(
            "AllStar",
            "FinalUHC",
            "HG",
            "Diamond",
            "NoDebuff",
            "UHC",
            "SkyWars",
            "Towers",
            "CaveUHC"
    ));

    private final int id;
    private final String name;
    private final List<String> ladders;
    private List<Kit> kits;

    Season(int id, String name, List<String> ladders) {
        this.id = id;
        this.name = name;
        this.ladders = ladders;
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
}
