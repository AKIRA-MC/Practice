package fr.akiramc.practice.replay;

import com.google.gson.annotations.SerializedName;
import fr.akiramc.bukkit.util.Skin;
import fr.akiramc.practice.match.EngineMatch;
import fr.akiramc.practice.replay.action.ReplayAction;
import fr.akiramc.practice.replay.action.ReplayActions;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Getter
@Setter
@AllArgsConstructor
public class Replay {
    @SerializedName("_id")
    private String id;
    private final EngineMatch match;

    private long ticks = 0;

    private final Map<UUID, Skin> skins = new HashMap<>();
    private Map<Long, ReplayActions> actions = new ConcurrentHashMap<>();

    public Replay(String id, EngineMatch match) {
        this.id = id;
        this.match = match;
    }

    public <T> T getAction(ReplayAction action) {
        ReplayActions actions = this.actions.get(ticks);
        if (actions == null) {
            return null;
        }

        try {
            Field field = actions.getClass().getDeclaredField(action.getFieldName());
            field.setAccessible(true);
            return (T) field.get(actions);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            e.printStackTrace();
        }

        return null;
    }

    public void addAction(ReplayAction action, Object data) {
        ReplayActions actions;
        try {
            actions = this.actions.computeIfAbsent(ticks, k -> new ReplayActions());
        } catch (Exception e) {
            // ignore
            return;
        }
        try {
            Field field = actions.getClass().getDeclaredField(action.getFieldName());
            field.setAccessible(true);
            field.set(actions, data);
        } catch (Exception e) {
            // ignore
        }
    }

    public void destroy() {
        skins.clear();
        actions.forEach((_, replayActions) -> replayActions.destroy());
    }
}
