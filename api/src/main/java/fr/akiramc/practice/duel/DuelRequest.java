package fr.akiramc.practice.duel;

import fr.akiramc.practice.arena.Arena;
import fr.akiramc.practice.kit.Kit;

import java.util.UUID;

public interface DuelRequest {
    UUID getSenderId();

    UUID getReceiverId();

    long getSentTime();

    Kit getKit();

    Arena getArena();

    boolean isValid();
}
