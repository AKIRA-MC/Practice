package fr.akiramc.practice.profile.elo;

import com.hazelcast.map.IMap;
import com.hazelcast.nio.ObjectDataInput;
import com.hazelcast.nio.ObjectDataOutput;
import com.hazelcast.nio.serialization.DataSerializable;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.profile.EngineProfileHandler;
import fr.akiramc.shared.API;
import fr.akiramc.shared.ClientAPI;
import fr.akiramc.shared.mongo.MongoCollection;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.bson.Document;

import java.io.IOException;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.logging.Level;

public class EloRanking {
    private final PracticeEngine practiceEngine;
    private final EngineProfileHandler profileHandler;

    private final MongoCollection collection;
    private final String field;

    private final IMap<Integer, RankingData> rankingToUniqueId;
    private final IMap<UUID, Integer> uniqueIdToRanking;

    public EloRanking(PracticeEngine practiceEngine, EngineProfileHandler profileHandler, MongoCollection collection, String field) {
        this.practiceEngine = practiceEngine;
        this.profileHandler = profileHandler;
        this.collection = collection;
        this.field = field;

        this.rankingToUniqueId = ClientAPI.getInstance().getHazelcastHandler().getMap("RANKING_TO_UNIQUE_ID_" + this.field.toUpperCase());
        this.uniqueIdToRanking = ClientAPI.getInstance().getHazelcastHandler().getMap("UNIQUE_ID_TO_RANKING_" + this.field.toUpperCase());

        this.loadRankings();
    }

    public RankingData getRankingData(int ranking) {
        return rankingToUniqueId.get(ranking);
    }

    private void loadRankings() {
        this.collection.findAll().sort((o1, o2) -> {
            int a = o1.getInteger(this.field);
            int b = o2.getInteger(this.field);
            return Integer.compare(b, a);
        }).subscribe(new Consumer<>() {
            private int ranking = 1;

            @Override
            public void accept(Document document) {
                UUID uniqueId = UUID.fromString(document.getString("_id"));
                int elo = document.getInteger(field);

                rankingToUniqueId.put(ranking, new RankingData(uniqueId, elo));
                uniqueIdToRanking.put(uniqueId, ranking);
                ranking++;
            }
        });
    }

    public int getRanking(UUID uniqueId) {
        return uniqueIdToRanking.getOrDefault(uniqueId, -1);
    }

    public void onEloChange(UUID uniqueId, int oldElo, int newElo) {
        API.getExecutorService().execute(() -> {
            try {
                if (oldElo < newElo) {
                    this.onEloWin(uniqueId, oldElo, newElo);
                } else {
                    this.onEloLoose(uniqueId, oldElo, newElo);
                }
            } catch (Exception e) {
                API.getLogger().log(Level.SEVERE, e, () -> "An error occurred while updating the ranking");
            }
        });
    }

    private void onEloWin(UUID uniqueId, int oldElo, int newElo) {
        if (oldElo == newElo) {
            return;
        }

        int ranking = this.getRanking(uniqueId);
        if (ranking <= 1) {
            return;
        }
        RankingData rankingData = rankingToUniqueId.get(ranking);

        int newRanking = ranking;
        while (true) {
            RankingData otherRankingData = rankingToUniqueId.get(newRanking - 1);
            if (otherRankingData == null) {
                break;
            }

            int otherRankingElo = otherRankingData.getElo();
            if (newElo < otherRankingElo) {
                break;
            }

            rankingToUniqueId.put(newRanking, rankingData);
            uniqueIdToRanking.put(rankingData.getUniqueId(), newRanking);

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
        if (ranking >= lastIndex) {
            return;
        }
        RankingData rankingData = rankingToUniqueId.get(ranking);

        int newRanking = ranking;
        while (true) {
            RankingData otherRankingData = rankingToUniqueId.get(newRanking + 1);
            if (otherRankingData == null) {
                break;
            }

            int otherRankingElo = otherRankingData.getElo();
            if (newElo > otherRankingElo) {
                break;
            }

            rankingToUniqueId.put(newRanking, rankingData);
            uniqueIdToRanking.put(rankingData.getUniqueId(), newRanking);

            rankingToUniqueId.put(newRanking, otherRankingData);
            uniqueIdToRanking.put(otherRankingData.getUniqueId(), newRanking);

            newRanking++;
        }
    }

    @Getter
    @AllArgsConstructor
    @NoArgsConstructor
    public static class RankingData implements DataSerializable {
        private UUID uniqueId;
        private int elo;

        @Override
        public void writeData(ObjectDataOutput output) throws IOException {
            output.writeLong(uniqueId.getMostSignificantBits());
            output.writeLong(uniqueId.getLeastSignificantBits());
            output.writeInt(elo);
        }

        @Override
        public void readData(ObjectDataInput objectDataInput) throws IOException {
            this.uniqueId = new UUID(objectDataInput.readLong(), objectDataInput.readLong());
            this.elo = objectDataInput.readInt();
        }
    }
}
