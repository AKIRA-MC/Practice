package fr.akiramc.practice.arena;

import java.util.Collection;

public interface ArenaHandler {
    Collection<Arena> getArenas();

    Arena getArena(String name);

    void addArena(Arena arena);

    void removeArena(Arena arena);

    void saveArena(Arena arena);
}
