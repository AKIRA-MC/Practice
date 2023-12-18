package fr.akiramc.practice.utils.typeadapters;

import com.google.gson.*;
import fr.akiramc.practice.utils.JsonBuilder;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.potion.PotionEffectType;

import java.lang.reflect.Type;

public class PotionEffectTypeAdapter implements JsonSerializer<PotionEffectType>, JsonDeserializer<PotionEffectType> {
    @Override
    public PotionEffectType deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
        JsonObject jsonObject = json.getAsJsonObject();

        String name = jsonObject.get("name").getAsString();

        return PotionEffectType.getByName(name);
    }

    @Override
    public JsonElement serialize(PotionEffectType src, Type typeOfSrc, JsonSerializationContext context) {
        JsonBuilder builder = new JsonBuilder();
        builder.append("name", src.getName());
        return builder.get();
    }
}