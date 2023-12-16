package fr.akiramc.practice.arena.collection;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.ReplaceOptions;
import com.mongodb.client.result.DeleteResult;
import com.mongodb.client.result.UpdateResult;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.arena.EngineArena;
import fr.akiramc.practice.kit.adapter.ReducedKitTypeAdapter;
import fr.akiramc.practice.kit.EngineKit;
import fr.akiramc.practice.utils.typeadapters.ItemStackTypeAdapter;
import fr.akiramc.practice.utils.typeadapters.LocationTypeAdapter;
import fr.akiramc.shared.ClientAPI;
import fr.akiramc.shared.mongo.MongoCollection;
import org.bson.Document;
import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.concurrent.Flow;

public class ArenaCollection extends MongoCollection {
    private final Gson gson;

    public ArenaCollection() {
        super("arenas", ClientAPI.getInstance().getMongoHandler());

        this.gson = new GsonBuilder()
                .registerTypeAdapter(Location.class, new LocationTypeAdapter())
                .registerTypeAdapter(ItemStack.class, new ItemStackTypeAdapter())
                .registerTypeAdapter(EngineKit.class, new ReducedKitTypeAdapter(PracticeEngine.getInstance().getKitHandler()))
                .create();
    }

    public Mono<UpdateResult> updateArena(EngineArena arena) {
        return Mono.from(collection.replaceOne(
                Filters.eq("name", arena.getName()),
                Document.parse(gson.toJson(arena)),
                new ReplaceOptions().upsert(true)));
    }

    @Override
    public <T> Flux<T> findAll(Class<T> clazz) {
        return Flux.from(collection.find()).map(document -> gson.fromJson(document.toJson(JSON_WRITER_SETTINGS), clazz));
    }

    public Mono<DeleteResult> deleteArena(EngineArena arena) {
        return Mono.from(collection.deleteOne(Filters.eq("name", arena.getName())));
    }
}
