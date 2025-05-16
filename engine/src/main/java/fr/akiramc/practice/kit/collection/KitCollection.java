package fr.akiramc.practice.kit.collection;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.ReplaceOptions;
import com.mongodb.client.result.DeleteResult;
import com.mongodb.client.result.UpdateResult;
import fr.akiramc.practice.kit.EngineKit;
import fr.akiramc.practice.utils.typeadapters.ItemStackArrayTypeAdapter;
import fr.akiramc.practice.utils.typeadapters.ItemStackTypeAdapter;
import fr.akiramc.practice.utils.typeadapters.LocationTypeAdapter;
import fr.akiramc.practice.utils.typeadapters.PotionEffectTypeAdapter;
import fr.akiramc.shared.ClientAPI;
import fr.akiramc.shared.mongo.MongoCollection;
import org.bson.Document;
import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffectType;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public class KitCollection extends MongoCollection {
    private final Gson gson;

    public KitCollection() {
        super("kits", ClientAPI.getInstance().getMongoHandler());

        this.gson = new GsonBuilder()
                .registerTypeAdapter(Location.class, new LocationTypeAdapter())
                .registerTypeAdapter(ItemStack.class, new ItemStackTypeAdapter())
                .registerTypeAdapter(ItemStack[].class, new ItemStackArrayTypeAdapter())
                .registerTypeAdapter(PotionEffectType.class, new PotionEffectTypeAdapter())
                .create();
    }

    public Mono<UpdateResult> updateKit(EngineKit kit) {
        return Mono.from(collection.replaceOne(
                Filters.eq("name", kit.getName(false)),
                Document.parse(gson.toJson(kit)),
                new ReplaceOptions().upsert(true)));
    }

    @Override
    public <T> Flux<T> findAll(Class<T> clazz) {
        return Flux.from(collection.find()).map(document -> gson.fromJson(document.toJson(JSON_WRITER_SETTINGS), clazz));
    }

    public Mono<DeleteResult> deleteKit(EngineKit kit) {
        return Mono.from(collection.deleteOne(Filters.eq("name", kit.getName())));
    }
}
