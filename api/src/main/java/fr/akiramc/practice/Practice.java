package fr.akiramc.practice;

import fr.akiramc.practice.arena.ArenaHandler;
import fr.akiramc.practice.duel.DuelHandler;
import fr.akiramc.practice.kit.KitHandler;
import fr.akiramc.practice.match.MatchHandler;
import fr.akiramc.practice.party.PartyHandler;
import fr.akiramc.practice.profile.ProfileHandler;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.plugin.java.JavaPlugin;

public class Practice {
    private static Implementation implementation;

    public static void setImplementation(Implementation implementation) {
        if (Practice.implementation != null) {
            throw new IllegalStateException("Cannot redefine singleton Practice");
        }

        Practice.implementation = implementation;
    }

    public static JavaPlugin getPlugin() {
        return implementation.getPlugin();
    }

    public static World getWorld() {
        return implementation.getWorld();
    }

    public static Location getSpawnLocation() {
        return implementation.getSpawnLocation();
    }

    public static ProfileHandler getProfileHandler() {
        return implementation.getProfileHandler();
    }

    public static ArenaHandler getArenaHandler() {
        return implementation.getArenaHandler();
    }

    public static KitHandler getKitHandler() {
        return implementation.getKitHandler();
    }

    public static MatchHandler getMatchHandler() {
        return implementation.getMatchHandler();
    }

    public static PartyHandler getPartyHandler() {
        return implementation.getPartyHandler();
    }

    public static DuelHandler getDuelHandler() {
        return implementation.getDuelHandler();
    }

    public interface Implementation {
        JavaPlugin getPlugin();

        World getWorld();

        Location getSpawnLocation();

        ProfileHandler getProfileHandler();

        ArenaHandler getArenaHandler();

        KitHandler getKitHandler();

        MatchHandler getMatchHandler();

        PartyHandler getPartyHandler();

        DuelHandler getDuelHandler();
    }
}
