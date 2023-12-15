package fr.akiramc.practice.duel;

import fr.akiramc.practice.arena.Arena;
import fr.akiramc.practice.kit.Kit;
import lombok.Getter;

import java.util.UUID;

@Getter
public class EngineDuelRequest implements DuelRequest {
    private final UUID senderId;
    private final UUID receiverId;
    private final Arena arena;
    private final Kit kit;

    private final long sentTime = System.currentTimeMillis();

    public EngineDuelRequest(UUID senderId, UUID receiverId, Arena arena, Kit kit) {
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.arena = arena;
        this.kit = kit;
    }

    @Override
    public boolean isValid() {
        return System.currentTimeMillis() - sentTime < 30000;
    }
}
