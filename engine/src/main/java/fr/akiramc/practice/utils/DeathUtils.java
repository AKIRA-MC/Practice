package fr.akiramc.practice.utils;

import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;

public class DeathUtils {

    public static String getDeathMessage(Player player) {
        if (player == null) {
            return "a été tué";
        }

        EntityDamageEvent.DamageCause lastDamageCause = player.getLastDamageCause().getCause();

        if (lastDamageCause == EntityDamageEvent.DamageCause.ENTITY_ATTACK) {
            return "a été tué";
        } else if (lastDamageCause == EntityDamageEvent.DamageCause.PROJECTILE) {
            return "s'est fait tirer dessus";
        } else if (lastDamageCause == EntityDamageEvent.DamageCause.FALL) {
            return "a fait une chute mortelle";
        } else if (lastDamageCause == EntityDamageEvent.DamageCause.FIRE) {
            return "a brûlé";
        } else if (lastDamageCause == EntityDamageEvent.DamageCause.FIRE_TICK) {
            return "a brûlé";
        } else if (lastDamageCause == EntityDamageEvent.DamageCause.LAVA) {
            return "a brûlé dans la lave";
        } else if (lastDamageCause == EntityDamageEvent.DamageCause.DROWNING) {
            return "a noyé";
        } else if (lastDamageCause == EntityDamageEvent.DamageCause.SUFFOCATION) {
            return "a été étouffé";
        } else if (lastDamageCause == EntityDamageEvent.DamageCause.VOID) {
            return "a fait une chute mortelle";
        } else if (lastDamageCause == EntityDamageEvent.DamageCause.CONTACT) {
            return "a été tué";
        } else if (lastDamageCause == EntityDamageEvent.DamageCause.BLOCK_EXPLOSION) {
            return "a été tué par une explosion";
        } else if (lastDamageCause == EntityDamageEvent.DamageCause.ENTITY_EXPLOSION) {
            return "a été tué par une explosion";
        } else if (lastDamageCause == EntityDamageEvent.DamageCause.MAGIC) {
            return "a été tué par un sort";
        } else if (lastDamageCause == EntityDamageEvent.DamageCause.CUSTOM) {
            return "a été tué";
        } else if (lastDamageCause == EntityDamageEvent.DamageCause.LIGHTNING) {
            return "a été tué par la foudre";
        } else if (lastDamageCause == EntityDamageEvent.DamageCause.MELTING) {
            return "a fondu";
        } else if (lastDamageCause == EntityDamageEvent.DamageCause.POISON) {
            return "a été empoisonné";
        } else if (lastDamageCause == EntityDamageEvent.DamageCause.STARVATION) {
            return "est mort de faim";
        } else if (lastDamageCause == EntityDamageEvent.DamageCause.THORNS) {
            return "a été tué";
        } else if (lastDamageCause == EntityDamageEvent.DamageCause.WITHER) {
            return "a été tué par le wither";
        } else {
            return "a été tué";
        }
    }
}
