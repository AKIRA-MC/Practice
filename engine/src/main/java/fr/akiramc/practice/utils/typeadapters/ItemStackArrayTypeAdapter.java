package fr.akiramc.practice.utils.typeadapters;

import com.google.gson.*;
import fr.akiramc.practice.utils.Base64Inventory;
import fr.akiramc.practice.utils.JsonBuilder;
import org.bukkit.inventory.ItemStack;

import java.lang.reflect.Type;

public class ItemStackArrayTypeAdapter implements JsonSerializer<ItemStack[]>, JsonDeserializer<ItemStack[]> {
    @Override
    public ItemStack[] deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
        JsonObject jsonObject = json.getAsJsonObject();

        String value = jsonObject.get("value").getAsString();

        return Base64Inventory.itemStackArrayFromBase64(value);
    }

    @Override
    public JsonElement serialize(ItemStack[] src, Type typeOfSrc, JsonSerializationContext context) {
        JsonBuilder builder = new JsonBuilder();
        builder.append("value", Base64Inventory.itemStackArrayToBase64(src));
        return builder.get();
    }
}