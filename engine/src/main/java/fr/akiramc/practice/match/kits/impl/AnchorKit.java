package fr.akiramc.practice.match.kits.impl;

import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.match.kits.AbstractMatchKit;
import fr.akiramc.practice.match.kits.MatchKit;
import fr.akiramc.practice.profile.PracticeProfile;
import lombok.SneakyThrows;
import net.minecraft.server.v1_8_R3.EntityLiving;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.util.Vector;

import java.lang.reflect.Field;

public class AnchorKit extends AbstractMatchKit {
    public AnchorKit(PracticeEngine practiceEngine) {
        super(practiceEngine, MatchKit.ANCHOR);
    }

    @EventHandler
    @SneakyThrows
    public void onDamage(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player player) || !(event.getDamager() instanceof Player damager)) {
            return;
        }

        PracticeProfile profile = practiceEngine.getProfileHandler().getProfile(player);
        PracticeProfile damagerProfile = practiceEngine.getProfileHandler().getProfile(damager);
        if (profile.getMatch() == null || damagerProfile.getMatch() == null) {
            return;
        }

        if (hasKit(profile) || hasKit(damagerProfile)) {
            EntityLiving entityLiving = ((CraftPlayer) player).getHandle();
            Field disableKnockback = entityLiving.getClass().getField("disableKnockback");
            disableKnockback.set(entityLiving, true);
            damager.setSprinting(false);
            player.setVelocity(new Vector(0, -0.5, 0));
        }
    }
}
