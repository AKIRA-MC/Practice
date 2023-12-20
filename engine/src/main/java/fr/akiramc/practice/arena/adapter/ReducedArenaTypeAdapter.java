package fr.akiramc.practice.arena.adapter;

import com.google.gson.*;
import fr.akiramc.practice.arena.EngineArena;
import fr.akiramc.practice.arena.EngineArenaHandler;
import lombok.RequiredArgsConstructor;

import java.lang.reflect.Type;

@RequiredArgsConstructor
public class ReducedArenaTypeAdapter implements JsonSerializer<EngineArena>, JsonDeserializer<EngineArena> {
    private final EngineArenaHandler arenaHandler;

    @Override
    public EngineArena deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext)
            throws JsonParseException {
        JsonObject jsonObject = jsonElement.getAsJsonObject();

        String name = jsonObject.get("name").getAsString();

        return (EngineArena) arenaHandler.getArena(name);
    }

    @Override
    public JsonElement serialize(EngineArena engineArena, Type type, JsonSerializationContext jsonSerializationContext) {
        JsonObject jsonObject = new JsonObject();

        jsonObject.addProperty("name", engineArena.getName());

        return jsonObject;
    }
}
