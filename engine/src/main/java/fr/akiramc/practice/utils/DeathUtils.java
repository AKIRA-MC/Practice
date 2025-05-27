package fr.akiramc.practice.utils;

import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;

public class DeathUtils {

    public static String getDeathMessage(Player player) {
        if (player == null || player.getLastDamageCause() == null) {
            return "was killed";
        }

        EntityDamageEvent.DamageCause lastDamageCause = player.getLastDamageCause().getCause();

        if (lastDamageCause == EntityDamageEvent.DamageCause.ENTITY_ATTACK) {
            return "was killed";
        } else if (lastDamageCause == EntityDamageEvent.DamageCause.PROJECTILE) {
            return "was shot";
        } else if (lastDamageCause == EntityDamageEvent.DamageCause.FALL) {
            return "fell to their death";
        } else if (lastDamageCause == EntityDamageEvent.DamageCause.FIRE) {
            return "burned to death";
        } else if (lastDamageCause == EntityDamageEvent.DamageCause.FIRE_TICK) {
            return "burned to death";
        } else if (lastDamageCause == EntityDamageEvent.DamageCause.LAVA) {
            return "burned in lava";
        } else if (lastDamageCause == EntityDamageEvent.DamageCause.DROWNING) {
            return "drowned";
        } else if (lastDamageCause == EntityDamageEvent.DamageCause.SUFFOCATION) {
            return "suffocated";
        } else if (lastDamageCause == EntityDamageEvent.DamageCause.VOID) {
            return "fell to their death";
        } else if (lastDamageCause == EntityDamageEvent.DamageCause.CONTACT) {
            return "was killed";
        } else if (lastDamageCause == EntityDamageEvent.DamageCause.BLOCK_EXPLOSION) {
            return "was killed by an explosion";
        } else if (lastDamageCause == EntityDamageEvent.DamageCause.ENTITY_EXPLOSION) {
            return "was killed by an explosion";
        } else if (lastDamageCause == EntityDamageEvent.DamageCause.MAGIC) {
            return "was killed by magic";
        } else if (lastDamageCause == EntityDamageEvent.DamageCause.CUSTOM) {
            return "was killed";
        } else if (lastDamageCause == EntityDamageEvent.DamageCause.LIGHTNING) {
            return "was struck by lightning";
        } else if (lastDamageCause == EntityDamageEvent.DamageCause.MELTING) {
            return "melted";
        } else if (lastDamageCause == EntityDamageEvent.DamageCause.POISON) {
            return "was poisoned";
        } else if (lastDamageCause == EntityDamageEvent.DamageCause.STARVATION) {
            return "starved to death";
        } else if (lastDamageCause == EntityDamageEvent.DamageCause.THORNS) {
            return "was killed";
        } else if (lastDamageCause == EntityDamageEvent.DamageCause.WITHER) {
            return "was killed by the wither";
        } else {
            return "was killed";
        }
    }
}
