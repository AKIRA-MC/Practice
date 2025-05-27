package fr.akiramc.practice.match.collection;

import com.mongodb.client.model.Filters;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.shared.ClientAPI;
import fr.akiramc.shared.mongo.MongoCollection;
import org.bson.Document;
import org.bson.conversions.Bson;
import reactor.core.publisher.Mono;

public class CounterCollection extends MongoCollection {
    private final PracticeEngine practiceEngine;

    public CounterCollection(PracticeEngine practiceEngine) {
        super("counters", ClientAPI.getInstance().getMongoHandler());
        this.practiceEngine = practiceEngine;
    }

    public Mono<String> nextId() {
        Bson query = Filters.eq("_id", "practiceMatchId");
        Bson update = new Document("$inc", new Document("sequence_value", 1));

        return Mono.from(collection.findOneAndUpdate(
                        query,
                        update,
                        new com.mongodb.client.model.FindOneAndUpdateOptions()
                                .returnDocument(com.mongodb.client.model.ReturnDocument.AFTER)
                                .upsert(true)
                ))
                .map(document -> {
                    Long value = document.getLong("sequence_value");
                    return Long.toHexString(value);
                })
                .onErrorResume(e -> {
                    System.err.println("Erreur lors de la génération d'ID: " + e.getMessage());
                    return Mono.error(new RuntimeException("Impossible de générer un nouvel ID", e));
                });
    }
}
