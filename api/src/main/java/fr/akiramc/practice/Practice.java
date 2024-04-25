package fr.akiramc.practice;

import com.google.common.util.concurrent.ListeningScheduledExecutorService;
import fr.akiramc.practice.arena.ArenaHandler;
import fr.akiramc.practice.duel.DuelHandler;
import fr.akiramc.practice.item.ItemHandler;
import fr.akiramc.practice.kit.KitHandler;
import fr.akiramc.practice.leaderboard.LeaderboardHandler;
import fr.akiramc.practice.match.MatchHandler;
import fr.akiramc.practice.party.PartyHandler;
import fr.akiramc.practice.profile.ProfileHandler;
import fr.akiramc.practice.season.SeasonHandler;
import fr.akiramc.practice.server.ServerHandler;
import org.bukkit.plugin.java.JavaPlugin;

public class Practice {
    private static Implementation implementation;

    public static void setImplementation(Implementation implementation) {
        if (Practice.implementation != null) {
            throw new IllegalStateException("Cannot redefine singleton Practice");
        }

        Practice.implementation = implementation;
    }

    public static ListeningScheduledExecutorService getExecutorService() {
        return implementation.getExecutorService();
    }

    public static JavaPlugin getPlugin() {
        return implementation.getPlugin();
    }

    public static ServerHandler getServerHandler() {
        return implementation.getServerHandler();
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

    public static ItemHandler getItemHandler() {
        return implementation.getItemHandler();
    }

    public static SeasonHandler getSeasonHandler() {
        return implementation.getSeasonHandler();
    }

    public static LeaderboardHandler getLeaderboardHandler() {
        return implementation.getLeaderboardHandler();
    }

    public interface Implementation {
        ListeningScheduledExecutorService getExecutorService();

        JavaPlugin getPlugin();

        ServerHandler getServerHandler();

        ProfileHandler getProfileHandler();

        ArenaHandler getArenaHandler();

        KitHandler getKitHandler();

        MatchHandler getMatchHandler();

        PartyHandler getPartyHandler();

        DuelHandler getDuelHandler();

        ItemHandler getItemHandler();

        SeasonHandler getSeasonHandler();

        LeaderboardHandler getLeaderboardHandler();
    }
}
