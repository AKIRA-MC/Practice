package fr.akiramc.practice.kit;

import java.util.Collection;

public interface KitHandler {
    Collection<Kit> getKits();

    Kit getKit(String name);

    void addKit(Kit kit);

    void removeKit(Kit kit);

    void saveKit(Kit kit);
}
