package fr.akiramc.practice.match;

import com.hazelcast.map.IMap;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.match.collection.MatchCollection;
import fr.akiramc.shared.ClientAPI;

import java.util.*;
import java.util.function.Consumer;

public class EngineMatchHandler implements MatchHandler {
    private final PracticeEngine practiceEngine;

    private final IMap<UUID, EngineMatch> matchesMap;
    private final MatchCollection matchCollection;

    private final List<EngineMatch> matches = new ArrayList<>();

    public EngineMatchHandler(PracticeEngine practiceEngine) {
        this.practiceEngine = practiceEngine;

        this.matchCollection = new MatchCollection(practiceEngine);
        this.matchesMap = ClientAPI.getInstance().getHazelcastHandler().getHzcInstance().getMap("practice_matches");
    }

    @Override
    public Collection<Match> getMatches() {
        return Collections.unmodifiableCollection(matches);
    }

    @Override
    public void addMatch(Match match) {
        this.matches.add((EngineMatch) match);
    }

    @Override
    public void removeMatch(Match match) {
        this.matches.remove((EngineMatch) match);
    }

    @Override
    public void loadMatch(UUID uuid, Consumer<Match> callback) {
        if (matchesMap.containsKey(uuid)) {
            matchesMap.getAsync(uuid).thenAccept(callback);
        } else {
            matchCollection.loadMatch(uuid).subscribe(engineMatch -> {
                if (engineMatch == null) {
                    callback.accept(null);
                    return;
                }

                matchesMap.putAsync(uuid, engineMatch);
                callback.accept(engineMatch);
            });
        }
    }

    @Override
    public Collection<Match> loadMatches(Collection<UUID> uuids) {
        List<Match> matches = new ArrayList<>();

        for (UUID uuid : uuids) {
            this.loadMatch(uuid, match -> {
                if (match != null) {
                    matches.add(match);
                }
            });
        }

        return matches;
    }

    @Override
    public void saveMatch(Match match) {
        this.matchesMap.putAsync(match.getUniqueId(), (EngineMatch) match);
        this.matchCollection.saveMatch((EngineMatch) match).doOnError(Throwable::printStackTrace).subscribe();
    }
}
