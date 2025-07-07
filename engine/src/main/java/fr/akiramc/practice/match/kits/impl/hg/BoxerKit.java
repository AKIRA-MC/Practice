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
import org.bukkit.inventory.ItemStack;

public class BoxerKit extends AbstractMatchKit {
    public BoxerKit(PracticeEngine practiceEngine) {
        super(practiceEngine, MatchKit.BOXER);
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

        if (hasKit(profile)) {
            boolean criticalHit = damager.getFallDistance() > 0.0F && !damager.isOnGround();
            if (criticalHit) {
                double critDamage = event.getDamage() - (event.getDamage() / 1.5);
                double damageWithoutCrit = event.getDamage() - critDamage;
                critDamage = Math.max(critDamage - 1.0, 0.0);

                event.setDamage(damageWithoutCrit + critDamage);

                ItemStack[] armorContents = player.getInventory().getArmorContents();
                for (ItemStack armorContent : armorContents) {
                    armorContent.setDurability((short) (armorContent.getDurability() + 1));
                    if (armorContent.getDurability() >= armorContent.getType().getMaxDurability()) {
                        player.getInventory().setArmorContents(armorContents);
                    }
                }
            }
        }
    }
}
