package fr.akiramc.practice.match;

import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;

import java.util.Collection;
import java.util.UUID;
import java.util.function.Consumer;

public interface MatchHandler {
    Collection<Match> getMatches();

    ItemStack getMatchOverviewItem(Match match);

    void addMatch(Match match);

    void removeMatch(Match match);

    void loadMatch(UUID uuid, Consumer<Match> callback);

    Collection<Match> loadMatches(Collection<UUID> uuids);

    void saveMatch(Match match);

    Match getMatch(Location location);
}
