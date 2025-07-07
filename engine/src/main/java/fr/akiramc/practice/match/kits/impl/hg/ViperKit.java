package fr.akiramc.practice.match.kits.impl.hg;

import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.match.kits.AbstractMatchKit;
import fr.akiramc.practice.match.kits.MatchKit;
import fr.akiramc.practice.profile.PracticeProfile;
import lombok.SneakyThrows;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class ViperKit extends AbstractMatchKit {
    public ViperKit(PracticeEngine practiceEngine) {
        super(practiceEngine, MatchKit.VIPER);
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

        if (hasKit(damagerProfile) && Math.random() <= 0.1 && !player.hasPotionEffect(PotionEffectType.POISON)) {
            player.addPotionEffect(new PotionEffect(PotionEffectType.POISON, 6 * 20, 0, false, false), true);
        }
    }
}
