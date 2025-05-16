package fr.akiramc.practice.replay.collection;

import com.google.gson.Gson;
import com.google.gson.TypeAdapter;
import com.google.gson.TypeAdapterFactory;
import com.google.gson.reflect.TypeToken;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;

import java.io.IOException;

public class GlobalEnumAdapterFactory implements TypeAdapterFactory {
    @Override
    public <T> TypeAdapter<T> create(Gson gson, TypeToken<T> type) {
        Class<? super T> rawType = type.getRawType();
        if (!rawType.isEnum()) {
            return null;
        }

        boolean isDamageCauseEnum = rawType.getSimpleName().equals("DamageCause") ||
                rawType.getName().contains("DamageCause");

        if (isDamageCauseEnum) {
            return null;
        }

        return new TypeAdapter<T>() {
            @Override
            public void write(JsonWriter out, T value) throws IOException {
                if (value == null) {
                    out.nullValue();
                    return;
                }
                out.value(((Enum<?>) value).ordinal());
            }

            @Override
            public T read(JsonReader in) throws IOException {
                if (in.peek() == JsonToken.STRING) {
                    String enumName = in.nextString();
                    for (Object enumConstant : rawType.getEnumConstants()) {
                        if (((Enum<?>) enumConstant).name().equals(enumName)) {
                            return (T) enumConstant;
                        }
                    }
                    throw new IOException("Unknown enum constant: " + enumName);
                } else {
                    // Lire comme ordinal
                    int ordinal = in.nextInt();
                    return (T) rawType.getEnumConstants()[ordinal];
                }
            }
        };
    }
}
