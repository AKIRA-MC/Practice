package fr.akiramc.practice.match.kits.impl;

import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.match.kits.AbstractMatchKit;
import fr.akiramc.practice.match.kits.MatchKit;
import fr.akiramc.practice.profile.PracticeProfile;
import lombok.SneakyThrows;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;

public class MagmaKit extends AbstractMatchKit {
    public MagmaKit(PracticeEngine practiceEngine) {
        super(practiceEngine, MatchKit.MAGMA);
    }

    @EventHandler
    @SneakyThrows
    public void onDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        PracticeProfile profile = practiceEngine.getProfileHandler().getProfile(player);
        if (profile.getMatch() == null) {
            return;
        }

        if (hasKit(player) && (event.getCause() == EntityDamageEvent.DamageCause.FIRE || event.getCause() == EntityDamageEvent.DamageCause.FIRE_TICK)) {
            event.setCancelled(true);
        }
    }

    @SneakyThrows
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDamage(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player player) || !(event.getDamager() instanceof Player damager)) {
            return;
        }

        PracticeProfile profile = practiceEngine.getProfileHandler().getProfile(player);
        PracticeProfile damagerProfile = practiceEngine.getProfileHandler().getProfile(damager);
        if (profile.getMatch() == null || damagerProfile.getMatch() == null) {
            return;
        }

        if (hasKit(damagerProfile) && Math.random() <= 0.15 && player.getFireTicks() <= 0) {
            player.setFireTicks(4 * 20);
        }
    }
}
