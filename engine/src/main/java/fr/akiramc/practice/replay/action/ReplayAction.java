package fr.akiramc.practice.replay.action;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ReplayAction {
    PLAYER_INFO("playerInfoActions"),
    PLAYER_SWING("playerSwingActions"),
    PLAYER_DAMAGE("playerDamageActions"),
    PLAYER_INVENTORY("playerInventoryActions"),
    PLAYER_PROJECTILE("playerProjectileActions"),
    BLOCK_UPDATE("blockUpdateActions"),
    PLAYER_CUSTOM("playerCustomActions");

    private final String fieldName;
}
