package fr.akiramc.practice.match.kits.impl.hg;

import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.match.MatchPlayer;
import fr.akiramc.practice.match.kits.AbstractMatchKit;
import fr.akiramc.practice.match.kits.MatchKit;
import fr.akiramc.practice.profile.PracticeProfile;
import org.apache.commons.lang3.tuple.Pair;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;

import java.util.HashMap;
import java.util.Map;

public class NinjaKit extends AbstractMatchKit {
    private final Map<MatchPlayer, Long> latestDamage = new HashMap<>();
    private final Map<MatchPlayer, Pair<MatchPlayer, Long>> latestDamageBy = new HashMap<>();

    public NinjaKit(PracticeEngine practiceEngine) {
        super(practiceEngine, MatchKit.NINJA);
    }

    @Override
    public int getCooldownAmount() {
        return 10;
    }

    @EventHandler
    public void onSneak(PlayerToggleSneakEvent event) {
        Player player = event.getPlayer();
        if (!event.isSneaking()) {
            return;
        }

        PracticeProfile profile = practiceEngine.getProfileHandler().getProfile(player);
        if (profile.getMatch() == null) {
            return;
        }

        MatchPlayer matchPlayer = profile.getMatch().getMatchPlayer(profile.getUniqueId());
        if (!hasKit(profile) || !latestDamageBy.containsKey(matchPlayer)) {
            return;
        }

        MatchPlayer latestDamageBy = this.latestDamageBy.get(matchPlayer).getKey();
        long time = this.latestDamageBy.get(matchPlayer).getValue();
        if (System.currentTimeMillis() - time >= 16_000) {
            this.latestDamageBy.remove(matchPlayer);
            return;
        }

        Player latestDamageByPlayer = latestDamageBy.getPlayer();
        if (latestDamageByPlayer == null) {
            return;
        }

        MatchPlayer latestDamageByMatchPlayer = profile.getMatch().getMatchPlayer(latestDamageByPlayer.getUniqueId());
        if (latestDamageByMatchPlayer == null || latestDamageByMatchPlayer.isDead()) {
            return;
        }

        if (isCooldown(player)) {
            sendCooldownMessage(player);
            return;
        }

        if (gotHitLately(matchPlayer)) {
            long timeLeft = (latestDamage.get(matchPlayer) + 1_700) - System.currentTimeMillis();
            player.sendMessage(CC.translateOrDefault(PREFIX, player, "match_ninja_kit_damage_cooldown", "§cTu as pris un dégât ! Tu peux Ninja dans §4{0}s§c.", formatTime(timeLeft)));
            return;
        }

        player.teleport(latestDamageByPlayer);
        usePower(matchPlayer);
    }

    private boolean gotHitLately(MatchPlayer matchPlayer) {
        return latestDamage.containsKey(matchPlayer) && System.currentTimeMillis() - latestDamage.get(matchPlayer) < 1_700;
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    public void onDamage(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player player) || !(event.getDamager() instanceof Player damager)) {
            return;
        }

        PracticeProfile profile = practiceEngine.getProfileHandler().getProfile(player);
        PracticeProfile damagerProfile = practiceEngine.getProfileHandler().getProfile(damager);
        if (profile.getMatch() == null || damagerProfile.getMatch() == null) {
            return;
        }

        MatchPlayer playerMatchPlayer = profile.getMatch().getMatchPlayer(profile.getUniqueId());
        MatchPlayer damagerMatchPlayer = damagerProfile.getMatch().getMatchPlayer(damagerProfile.getUniqueId());

        if (hasKit(profile)) {
            latestDamage.put(playerMatchPlayer, System.currentTimeMillis());
        }

        if (hasKit(damagerProfile)) {
            latestDamageBy.put(damagerMatchPlayer, Pair.of(playerMatchPlayer, System.currentTimeMillis()));
        }
    }
}
