package fr.akiramc.practice.profile.elo;

import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.profile.EngineProfileHandler;
import fr.akiramc.practice.profile.data.EngineProfileData;
import fr.akiramc.practice.profile.elo.function.EloFunction;
import fr.akiramc.shared.API;
import fr.akiramc.shared.ClientAPI;
import fr.akiramc.shared.mongo.MongoCollection;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.redisson.api.RScoredSortedSet;

import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;
import java.util.logging.Level;

public class EloRanking {
    private static final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    private static final int CACHE_SIZE = 5000;

    private final PracticeEngine practiceEngine;
    private final EngineProfileHandler profileHandler;

    private final MongoCollection collection;
    private final EloFunction<EngineProfileData> function;
    private final Predicate<EngineProfileData> validity;

    private final RScoredSortedSet<String> rankingSet;

    private final Map<UUID, Integer> localRankingCache = new HashMap<>();
    private final List<RankingData> localTopRankings = new ArrayList<>();

    public EloRanking(PracticeEngine practiceEngine, EngineProfileHandler profileHandler, MongoCollection collection, String name,
                      EloFunction<EngineProfileData> function, Predicate<EngineProfileData> validity) {
        this.practiceEngine = practiceEngine;
        this.profileHandler = profileHandler;
        this.collection = collection;
        this.function = function;
        this.validity = validity;

        String rankingKey = "global:eloranking:" + name;
        this.rankingSet = ClientAPI.getInstance().getProtocolHandler().getClient().getScoredSortedSet(rankingKey);

        this.loadRankings();

        int REFRESH_INTERVAL_SECONDS = 5;
        scheduler.scheduleAtFixedRate(this::refreshLocalCaches, REFRESH_INTERVAL_SECONDS, REFRESH_INTERVAL_SECONDS, TimeUnit.SECONDS);
    }

    private void loadRankings() {
        try {
            List<EngineProfileData> sortedProfiles = this.collection.findAll(EngineProfileData.class).filter(this.validity).sort((profile1, profile2) -> {
                int a = function.getElo(profile1);
                int b = function.getElo(profile2);
                return Integer.compare(b, a);
            }).collectList().block();

            if (sortedProfiles == null) {
                return;
            }

            rankingSet.clear();

            Map<String, Double> batchEntries = new HashMap<>();
            for (EngineProfileData profileData : sortedProfiles) {
                UUID uniqueId = profileData.getUniqueId();
                int elo = function.getElo(profileData);

                batchEntries.put(uniqueId.toString(), (double) elo);
                if (batchEntries.size() >= 1000) {
                    rankingSet.addAll(batchEntries);
                    batchEntries.clear();
                }
            }

            if (!batchEntries.isEmpty()) {
                rankingSet.addAll(batchEntries);
            }

            refreshLocalCaches();
        } catch (Exception e) {
            API.getLogger().log(Level.SEVERE, e, () -> "Error loading rankings from database");
        }
    }

    private void refreshLocalCaches() {
        try {
            Collection<String> topUuids = rankingSet.valueRangeReversed(0, CACHE_SIZE - 1);

            if (topUuids != null && !topUuids.isEmpty()) {
                List<RankingData> newTopRankings = new ArrayList<>();
                Map<UUID, Integer> newRankingCache = new HashMap<>();
                int position = 1;

                for (String uuidStr : topUuids) {
                    Double score = rankingSet.getScore(uuidStr);

                    if (score != null) {
                        UUID uniqueId = UUID.fromString(uuidStr);
                        int elo = score.intValue();

                        newTopRankings.add(new RankingData(uniqueId, elo));
                        newRankingCache.put(uniqueId, position);
                        position++;
                    }
                }

                synchronized (this) {
                    localTopRankings.clear();
                    localTopRankings.addAll(newTopRankings);

                    localRankingCache.clear();
                    localRankingCache.putAll(newRankingCache);
                }
            }
        } catch (Exception e) {
            API.getLogger().log(Level.SEVERE, e, () -> "Error refreshing local caches");
        }
    }

    public synchronized RankingData getRankingData(int ranking) {
        if (ranking <= 0 || ranking > localTopRankings.size()) {
            return null;
        }
        return localTopRankings.get(ranking - 1);
    }

    public synchronized int getRanking(UUID uniqueId) {
        return localRankingCache.getOrDefault(uniqueId, 0);
    }

    public void onEloChange(UUID uniqueId, int oldElo, int newElo) {
        try {
            if (oldElo == newElo) {
                return;
            }

            rankingSet.add(newElo, uniqueId.toString());

            synchronized (this) {
                Integer currentRank = localRankingCache.get(uniqueId);

                if (currentRank == null && newElo > getMinimumCachedElo()) {
                    scheduler.execute(this::refreshLocalCaches);
                    return;
                }

                if (currentRank != null) {
                    for (RankingData data : localTopRankings) {
                        if (data.getUniqueId().equals(uniqueId)) {
                            data.setElo(newElo);
                            break;
                        }
                    }

                    if (Math.abs(oldElo - newElo) > 20) {
                        scheduler.execute(this::refreshLocalCaches);
                    }
                }
            }
        } catch (Exception e) {
            API.getLogger().log(Level.SEVERE, e, () -> "An error occurred while updating the ranking");
        }
    }

    private int getMinimumCachedElo() {
        if (localTopRankings.isEmpty()) {
            return 0;
        }
        return localTopRankings.getLast().getElo();
    }

    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    public static class RankingData {
        private UUID uniqueId;
        private int elo;
    }
}