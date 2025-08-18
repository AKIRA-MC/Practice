package fr.akiramc.practice.profile.cosmetics;

import fr.akiramc.bukkit.BukkitAPI;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.*;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.inventory.meta.FireworkMeta;

import java.util.function.BiConsumer;

@Getter
@RequiredArgsConstructor
public enum KillEffect {
    LIGHTNING("§b§lLightning", 4_000, Material.NETHER_STAR, (player, location) -> {
        player.getWorld().strikeLightningEffect(location);
    }),
    BLOOD("§c§lBlood", 2_000, Material.REDSTONE, (player, location) -> {
        player.getWorld().spigot().playEffect(location.add(0, 1, 0), org.bukkit.Effect.STEP_SOUND, Material.REDSTONE_BLOCK.getId(), 0, 0, 0, 0, 1, 10, 64);
    }),
    FIREWORK("§6§lFirework", 5_000, Material.FIREWORK, (_, location) -> {
        Firework fw = (Firework) location.getWorld().spawnEntity(location, EntityType.FIREWORK);
        FireworkMeta fwm = fw.getFireworkMeta();

        fwm.setPower(1);
        fwm.addEffect(FireworkEffect.builder().withColor(Color.RED).flicker(true).build());

        fw.setFireworkMeta(fwm);
        fw.detonate();

        Firework fw2 = (Firework) location.getWorld().spawnEntity(location, EntityType.FIREWORK);
        fw2.setFireworkMeta(fwm);
        Bukkit.getScheduler().runTaskLater(BukkitAPI.getPlugin(), fw::detonate, 1L);
    }),
    EXPLOSION("§c§lExplosion", 3_000, Material.TNT, (player, location) -> {
        player.getWorld().spigot().playEffect(location.add(0, 1, 0), Effect.EXPLOSION_LARGE, 0, 0, 0, 0, 0, 1, 1, 64);
        player.getWorld().playSound(player.getLocation(), Sound.EXPLODE, 1f, 1f);
    }),
    SPECTATOR("§7§lSpectator", 5_000, Material.GLASS_BOTTLE, null),
    HEARTS("§dHearts", 2_000, Material.REDSTONE_COMPARATOR, (player, location) -> {
        player.getWorld().spigot().playEffect(location.add(0, 1, 0), Effect.HEART, 0, 0, 0.3f, 0.5f, 0.3f, 0, 20, 64);
    });

    private final String name;
    private final int cost;
    private final Material material;
    private final BiConsumer<Player, Location> effectConsumer;
}
