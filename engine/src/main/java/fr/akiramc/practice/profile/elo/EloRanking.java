package fr.akiramc.practice.profile.elo;

import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.profile.EngineProfileHandler;
import fr.akiramc.practice.profile.data.EngineProfileData;
import fr.akiramc.shared.API;
import fr.akiramc.shared.mongo.MongoCollection;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.logging.Level;

public class EloRanking {
    private final PracticeEngine practiceEngine;
    private final EngineProfileHandler profileHandler;

    private final MongoCollection collection;
    private final Function<EngineProfileData, Integer> function;
    private final Predicate<EngineProfileData> validity;

    private final Map<Integer, RankingData> rankingToUniqueId = new HashMap<>();
    private final Map<UUID, Integer> uniqueIdToRanking = new HashMap<>();

    public EloRanking(PracticeEngine practiceEngine, EngineProfileHandler profileHandler, MongoCollection collection,
                      Function<EngineProfileData, Integer> function, Predicate<EngineProfileData> validity) {
        this.practiceEngine = practiceEngine;
        this.profileHandler = profileHandler;
        this.collection = collection;
        this.function = function;
        this.validity = validity;

        this.loadRankings();
    }

    public RankingData getRankingData(int ranking) {
        return rankingToUniqueId.get(ranking);
    }

    private void loadRankings() {
        List<EngineProfileData> sortedProfiles = this.collection.findAll(EngineProfileData.class).filter(this.validity).sort((profile1, profile2) -> {
            int a = function.apply(profile1);
            int b = function.apply(profile2);
            return Integer.compare(b, a);
        }).collectList().block();

        if (sortedProfiles == null) {
            return;
        }
        int ranking = 1;
        for (EngineProfileData profileData : sortedProfiles) {
            UUID uniqueId = profileData.getUniqueId();
            int elo = function.apply(profileData);

            rankingToUniqueId.put(ranking, new RankingData(uniqueId, elo));
            uniqueIdToRanking.put(uniqueId, ranking);
            ranking++;

            System.out.println("loaded rank " + ranking + " for " + uniqueId + " with elo " + elo);
        }
    }

    public int getRanking(UUID uniqueId) {
        return uniqueIdToRanking.getOrDefault(uniqueId, 0);
    }

    public void onEloChange(UUID uniqueId, int oldElo, int newElo) {
        try {
            int ranking = this.getRanking(uniqueId);
            if (ranking == 0) {
                RankingData rankingData = new RankingData(uniqueId, newElo);
                int lastPlace = rankingToUniqueId.size() + 1;
                rankingToUniqueId.put(lastPlace, rankingData);
                uniqueIdToRanking.put(uniqueId, lastPlace);
                this.onEloWin(uniqueId, oldElo, newElo);
                return;
            }

            if (oldElo < newElo) {
                this.onEloWin(uniqueId, oldElo, newElo);
            } else {
                this.onEloLoose(uniqueId, oldElo, newElo);
            }
        } catch (Exception e) {
            API.getLogger().log(Level.SEVERE, e, () -> "An error occurred while updating the ranking");
        }
    }

    private void onEloWin(UUID uniqueId, int oldElo, int newElo) {
        if (oldElo == newElo) {
            return;
        }

        int ranking = this.getRanking(uniqueId);
        RankingData rankingData = rankingToUniqueId.get(ranking);
        rankingData.setElo(newElo);

        if (ranking <= 1) {
            return;
        }

        int newRanking = ranking;
        while (true) {
            RankingData otherRankingData = rankingToUniqueId.get(newRanking - 1);
            if (otherRankingData == null) {
                break;
            }

            int otherRankingElo = otherRankingData.getElo();
            if (newElo <= otherRankingElo) {
                break;
            }

            rankingToUniqueId.put(newRanking - 1, rankingData);
            uniqueIdToRanking.put(rankingData.getUniqueId(), newRanking - 1);

            rankingToUniqueId.put(newRanking, otherRankingData);
            uniqueIdToRanking.put(otherRankingData.getUniqueId(), newRanking);

            newRanking--;
        }
    }

    private void onEloLoose(UUID uniqueId, int oldElo, int newElo) {
        if (oldElo == newElo) {
            return;
        }

        int ranking = this.getRanking(uniqueId);
        int lastIndex = rankingToUniqueId.size();

        RankingData rankingData = rankingToUniqueId.get(ranking);
        rankingData.setElo(newElo);

        if (ranking >= lastIndex) {
            return;
        }

        int newRanking = ranking;
        while (true) {
            RankingData otherRankingData = rankingToUniqueId.get(newRanking + 1);
            if (otherRankingData == null) {
                break;
            }

            int otherRankingElo = otherRankingData.getElo();
            if (newElo >= otherRankingElo) {
                break;
            }

            rankingToUniqueId.put(newRanking + 1, rankingData);
            uniqueIdToRanking.put(rankingData.getUniqueId(), newRanking + 1);

            rankingToUniqueId.put(newRanking, otherRankingData);
            uniqueIdToRanking.put(otherRankingData.getUniqueId(), newRanking);

            newRanking++;
        }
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
