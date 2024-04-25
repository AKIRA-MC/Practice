package fr.akiramc.practice.match.collection;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.ReplaceOptions;
import com.mongodb.client.result.UpdateResult;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.arena.EngineArena;
import fr.akiramc.practice.arena.adapter.ReducedArenaTypeAdapter;
import fr.akiramc.practice.kit.EngineKit;
import fr.akiramc.practice.kit.adapter.ReducedKitTypeAdapter;
import fr.akiramc.practice.match.EngineMatch;
import fr.akiramc.practice.utils.typeadapters.ItemStackArrayTypeAdapter;
import fr.akiramc.practice.utils.typeadapters.ItemStackTypeAdapter;
import fr.akiramc.practice.utils.typeadapters.LocationTypeAdapter;
import fr.akiramc.practice.utils.typeadapters.PotionEffectTypeAdapter;
import fr.akiramc.shared.ClientAPI;
import fr.akiramc.shared.mongo.MongoCollection;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffectType;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

public class MatchCollection extends MongoCollection {
    private final PracticeEngine practiceEngine;

    private final Gson gson;

    public MatchCollection(PracticeEngine practiceEngine) {
        super("practice_matches", ClientAPI.getInstance().getMongoHandler());

        this.practiceEngine = practiceEngine;
        this.gson = new GsonBuilder()
                .registerTypeAdapter(Location.class, new LocationTypeAdapter())
                .registerTypeAdapter(PotionEffectType.class, new PotionEffectTypeAdapter())
                .registerTypeAdapter(ItemStack.class, new ItemStackTypeAdapter())
                .registerTypeAdapter(ItemStack[].class, new ItemStackArrayTypeAdapter())
                .registerTypeAdapter(EngineArena.class, new ReducedArenaTypeAdapter(practiceEngine.getArenaHandler()))
                .registerTypeAdapter(EngineKit.class, new ReducedKitTypeAdapter(practiceEngine.getKitHandler()))
                .create();
    }

    public Mono<EngineMatch> loadMatch(UUID id) {
        return Mono.from(collection.find(Filters.eq("_id", id.toString())).first())
                .map(document -> gson.fromJson(document.toJson(JSON_WRITER_SETTINGS), EngineMatch.class));
    }

    public Mono<UpdateResult> saveMatch(EngineMatch match) {
        return Mono.from(collection.replaceOne(
                Filters.eq("_id", match.getUniqueId().toString()),
                Document.parse(gson.toJson(match)),
                new ReplaceOptions().upsert(true)));
    }

    @Override
    public <T> Flux<T> find(Class<T> clazz, Bson query) {
        return Flux.from(collection.find(query)).map(document -> gson.fromJson(document.toJson(JSON_WRITER_SETTINGS), clazz));
    }
}
