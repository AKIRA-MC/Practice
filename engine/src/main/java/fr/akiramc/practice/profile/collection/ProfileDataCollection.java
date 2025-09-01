package fr.akiramc.practice.profile.collection;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mongodb.bulk.BulkWriteResult;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.ReplaceOneModel;
import com.mongodb.client.model.ReplaceOptions;
import com.mongodb.client.model.WriteModel;
import com.mongodb.client.result.UpdateResult;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.kit.EngineKit;
import fr.akiramc.practice.kit.adapter.ReducedKitTypeAdapter;
import fr.akiramc.practice.profile.data.EngineProfileData;
import fr.akiramc.shared.ClientAPI;
import fr.akiramc.shared.mongo.MongoCollection;
import org.bson.Document;
import org.bson.conversions.Bson;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ProfileDataCollection extends MongoCollection {
    private final Gson gson;

    public ProfileDataCollection(PracticeEngine practiceEngine) {
        super("practice_profiles", ClientAPI.getInstance().getMongoHandler());

        this.gson = new GsonBuilder()
                .registerTypeAdapter(EngineKit.class, new ReducedKitTypeAdapter(practiceEngine.getKitHandler()))
                .create();
    }

    @Override
    public <T> Flux<T> findAll(Class<T> clazz) {
        return Flux.from(collection.find()).map(document -> gson.fromJson(document.toJson(JSON_WRITER_SETTINGS), clazz));
    }

    @Override
    public <T> Flux<T> find(Class<T> clazz, Bson query) {
        return Flux.from(collection.find(query)).map(document -> gson.fromJson(document.toJson(JSON_WRITER_SETTINGS), clazz));
    }

    public Mono<EngineProfileData> loadProfileData(UUID uniqueId) {
        return Mono.from(collection.find(Filters.eq("_id", uniqueId.toString())))
                .map(document -> this.gson.fromJson(document.toJson(JSON_WRITER_SETTINGS), EngineProfileData.class));
    }

    public Mono<UpdateResult> saveProfileData(EngineProfileData profileData) {
        return Mono.from(collection.replaceOne(Filters.eq("_id", profileData.getUniqueId().toString()),
                Document.parse(this.gson.toJson(profileData)), new ReplaceOptions().upsert(true)));
    }

    public Mono<BulkWriteResult> bulkWrite(List<WriteModel<Document>> writeModels) {
        if (writeModels == null || writeModels.isEmpty()) {
            return Mono.empty();
        }
        return Mono.from(collection.bulkWrite(writeModels));
    }

    public Mono<BulkWriteResult> bulkSaveProfiles(List<EngineProfileData> profiles) {
        if (profiles == null || profiles.isEmpty()) {
            return Mono.empty();
        }

        List<WriteModel<Document>> writeModels = new ArrayList<>();
        for (EngineProfileData profile : profiles) {
            Document profileDoc = Document.parse(gson.toJson(profile));
            writeModels.add(new ReplaceOneModel<>(
                    Filters.eq("_id", profile.getUniqueId().toString()),
                    profileDoc,
                    new ReplaceOptions().upsert(true)
            ));
        }

        return bulkWrite(writeModels);
    }

    public BulkWriteResult bulkSaveProfilesSync(List<EngineProfileData> profiles) {
        return bulkSaveProfiles(profiles).block();
    }
}
