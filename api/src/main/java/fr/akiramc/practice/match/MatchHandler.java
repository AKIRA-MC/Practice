package fr.akiramc.practice.match;

import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

public interface MatchHandler {
    Collection<Match> getMatches();

    void addMatch(Match match);

    void removeMatch(Match match);

    void loadMatch(UUID uuid, Consumer<Match> callback);

    Collection<Match> loadMatches(Collection<UUID> uuids);

    void saveMatch(Match match);
}
