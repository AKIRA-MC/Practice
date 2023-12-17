package fr.akiramc.practice.match.listener;

import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.match.EngineMatch;
import fr.akiramc.practice.match.EngineMatchHandler;
import fr.akiramc.practice.profile.PracticeProfile;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;

@RequiredArgsConstructor
public class MatchDataListener implements Listener {
    private final PracticeEngine practiceEngine;
    private final EngineMatchHandler matchHandler;

    @EventHandler
    public void onProjectileLaunch(ProjectileLaunchEvent event) {
        Projectile projectile = event.getEntity();
        if (!(projectile.getShooter() instanceof Player player)) {
            return;
        }

        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());
        if (practiceProfile.getMatch() == null) {
            return;
        }

        EngineMatch match = (EngineMatch) practiceProfile.getMatch();
        match.getInteractionData().getProjectiles().add(projectile);
    }

    @EventHandler
    public void onProjectileHit(ProjectileHitEvent event) {
        Projectile projectile = event.getEntity();
        if (!(projectile.getShooter() instanceof Player player)) {
            return;
        }

        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());
        if (practiceProfile.getMatch() == null) {
            return;
        }

        EngineMatch match = (EngineMatch) practiceProfile.getMatch();
        match.getInteractionData().getProjectiles().remove(projectile);
    }
}
