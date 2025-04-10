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
}
