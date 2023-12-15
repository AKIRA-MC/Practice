package fr.akiramc.practice.profile.collection;

import com.mongodb.client.model.Filters;
import com.mongodb.client.result.UpdateResult;
import fr.akiramc.practice.profile.data.EngineProfileData;
import fr.akiramc.shared.ClientAPI;
import fr.akiramc.shared.mongo.MongoCollection;
import reactor.core.publisher.Mono;

import java.util.UUID;

public class ProfileDataCollection extends MongoCollection {
    public ProfileDataCollection() {
        super("practice_profiles", ClientAPI.getInstance().getMongoHandler());
    }

    public Mono<EngineProfileData> loadProfileData(UUID uniqueId) {
        return findOne(EngineProfileData.class, Filters.eq("_id", uniqueId.toString()));
    }

    public Mono<UpdateResult> saveProfileData(EngineProfileData profileData) {
        return replace(Filters.eq("_id", profileData.getUniqueId().toString()), profileData, true);
    }
}
