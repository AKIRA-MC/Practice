package fr.akiramc.practice.kit.adapter;

import com.google.gson.*;
import fr.akiramc.practice.kit.EngineKit;
import fr.akiramc.practice.kit.EngineKitHandler;
import lombok.RequiredArgsConstructor;

import java.lang.reflect.Type;

@RequiredArgsConstructor
public class ReducedKitTypeAdapter implements JsonSerializer<EngineKit>, JsonDeserializer<EngineKit> {
    private final EngineKitHandler kitHandler;

    @Override
    public EngineKit deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext)
            throws JsonParseException {
        JsonObject jsonObject = jsonElement.getAsJsonObject();

        String name = jsonObject.get("name").getAsString();

        return kitHandler.getKit(name);
    }

    @Override
    public JsonElement serialize(EngineKit engineKit, Type type, JsonSerializationContext jsonSerializationContext) {
        JsonObject jsonObject = new JsonObject();

        jsonObject.addProperty("name", engineKit.getName(false));

        return jsonObject;
    }
}
