package fr.akiramc.practice.arena;

import fr.akiramc.practice.kit.Kit;

import java.util.Collection;

public interface ArenaHandler {
    Collection<Arena> getArenas();

    Arena getArena(String name);

    void addArena(Arena arena);

    void removeArena(Arena arena);

    void saveArena(Arena arena);

    Arena getRandomArena(Kit kit);
}
