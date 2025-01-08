package fr.akiramc.practice.replay.collection;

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
import fr.akiramc.practice.replay.Replay;
import fr.akiramc.practice.utils.typeadapters.ItemStackArrayTypeAdapter;
import fr.akiramc.practice.utils.typeadapters.ItemStackTypeAdapter;
import fr.akiramc.practice.utils.typeadapters.LocationTypeAdapter;
import fr.akiramc.practice.utils.typeadapters.PotionEffectTypeAdapter;
import fr.akiramc.shared.ClientAPI;
import fr.akiramc.shared.mongo.MongoCollection;
import io.netty.handler.codec.mqtt.MqttMessageBuilders;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffectType;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Collections;
import java.util.NoSuchElementException;
import java.util.UUID;

public class ReplayCollection extends MongoCollection {
    private final PracticeEngine practiceEngine;

    private final Gson gson;

    public ReplayCollection(PracticeEngine practiceEngine) {
        super("practice_replays", ClientAPI.getInstance().getMongoHandler());

        this.practiceEngine = practiceEngine;
        this.gson = new GsonBuilder()
                .registerTypeAdapterFactory(new GlobalEnumAdapterFactory())
                .registerTypeAdapter(Location.class, new LocationTypeAdapter())
                .registerTypeAdapter(PotionEffectType.class, new PotionEffectTypeAdapter())
                .registerTypeAdapter(ItemStack.class, new ItemStackTypeAdapter())
                .registerTypeAdapter(ItemStack[].class, new ItemStackArrayTypeAdapter())
                .registerTypeAdapter(EngineArena.class, new ReducedArenaTypeAdapter(practiceEngine.getArenaHandler()))
                .registerTypeAdapter(EngineKit.class, new ReducedKitTypeAdapter(practiceEngine.getKitHandler()))
                .create();
    }

    public Mono<Replay> loadReplay(UUID id) {
        return Mono.from(collection.find(Filters.eq("_id", id.toString())).first())
                .flatMap(document -> {
                    if (document == null) {
                        return Mono.error(new NoSuchElementException("No replay found for id: " + id));
                    }
                    return Mono.just(gson.fromJson(document.toJson(JSON_WRITER_SETTINGS), Replay.class));
                })
                .doOnError(error -> System.err.println("Error loading replay: " + error.getMessage()));
    }


    public Mono<UpdateResult> saveReplay(Replay replay) {
        replay.setActions(Collections.unmodifiableMap(replay.getActions()));
        return Mono.from(collection.replaceOne(
                Filters.eq("_id", replay.getUniqueId().toString()),
                Document.parse(gson.toJson(replay)),
                new ReplaceOptions().upsert(true)));
    }

    @Override
    public <T> Flux<T> find(Class<T> clazz, Bson query) {
        return Flux.from(collection.find(query)).map(document -> gson.fromJson(document.toJson(JSON_WRITER_SETTINGS), clazz));
    }

    public Mono<Boolean> exists(UUID id) {
        return Mono.from(collection.countDocuments(Filters.eq("_id", id.toString()))).map(count -> count > 0);
    }
}
