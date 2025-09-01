package fr.akiramc.practice.match.listener;

import com.github.retrooper.packetevents.util.Vector3i;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.match.EngineMatch;
import fr.akiramc.practice.match.EngineMatchHandler;
import fr.akiramc.practice.match.EngineMatchPlayer;
import fr.akiramc.practice.profile.EnginePracticeProfile;
import fr.akiramc.practice.profile.PracticeProfile;
import fr.akiramc.practice.profile.data.ProfileData;
import fr.akiramc.practice.replay.action.ReplayAction;
import fr.akiramc.practice.replay.action.list.BlockUpdateAction;
import fr.akiramc.practice.replay.action.list.PlayerDamageAction;
import fr.akiramc.practice.replay.action.list.block.BlockAction;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockFromToEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.*;
import org.bukkit.event.player.PlayerBucketEmptyEvent;
import org.bukkit.event.player.PlayerBucketFillEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.Potion;
import org.bukkit.potion.PotionEffectType;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
public class MatchDataListener implements Listener {
    public static final int ENDER_PEARL_COOLDOWN = 16_000;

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
    public void onExplode(BlockExplodeEvent event) {
        EngineMatch match = matchHandler.getMatch(event.getBlock().getLocation());
        if (match != null) {
            if (!match.isStarted()) {
                event.setCancelled(true);
            }

            for (Block block : event.blockList()) {
                match.getInteractionData().getPlacedBlocks().add(block.getLocation());
            }
        } else {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onPrime(ExplosionPrimeEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void onLaunch(ProjectileLaunchEvent event) {
        if (!(event.getEntity().getShooter() instanceof Player player)) {
            return;
        }
        EnginePracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());
        EngineMatch match = (EngineMatch) practiceProfile.getMatch();

        if (match == null) {
            if (event.getEntity() instanceof EnderPearl) {
                event.setCancelled(true);
            }
            return;
        }

        EngineMatchPlayer matchPlayer = (EngineMatchPlayer) match.getMatchPlayer(player.getUniqueId());
        if (event.getEntity() instanceof EnderPearl) {
            matchPlayer.setLastPearl(System.currentTimeMillis());
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        EnginePracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());
        EngineMatch match = (EngineMatch) practiceProfile.getMatch();
        ItemStack itemStack = event.getItem();

        if (match == null || itemStack == null) {
            if (itemStack != null && itemStack.getType() == Material.ENDER_PEARL) {
                event.setCancelled(true);
            }
            return;
        }

        if (!match.isStarted()) {
            boolean valid = false;

            if (itemStack.getType() == Material.BOW || itemStack.getType() == Material.SNOW_BALL) {
                valid = true;
            } else if (itemStack.getType() == Material.POTION) {
                Potion potion = Potion.fromItemStack(itemStack);
                if (potion.isSplash()) {
                    valid = true;
                }
            }

            if (valid) {
                event.setCancelled(true);

                player.setItemInHand(null);
                player.setItemInHand(itemStack);
            }
        }

        EngineMatchPlayer matchPlayer = (EngineMatchPlayer) match.getMatchPlayer(player.getUniqueId());
        if (itemStack.getType() == Material.ENDER_PEARL && event.getAction().name().contains("RIGHT")) {
            if (matchPlayer.getLastPearl() + ENDER_PEARL_COOLDOWN > System.currentTimeMillis()) {
                long timeLeft = matchPlayer.getLastPearl() + ENDER_PEARL_COOLDOWN - System.currentTimeMillis();

                String format = formatTime(timeLeft);
                event.setCancelled(true);
                player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "match_data_enderpearl_cooldown", "§cVous êtes en cooldown de {0} secondes.", format));
                player.setItemInHand(player.getItemInHand());
            }
        }
    }

    protected String formatTime(long timeLeft) {
        long seconds = timeLeft / 1000;
        long tenthsOfSecond = (timeLeft % 1000) / 100; // Just get the first digit of milliseconds

        return String.format("%d.%d", seconds, tenthsOfSecond);
    }

    @EventHandler
    public void onProjectileHit(ProjectileHitEvent event) {
        Projectile projectile = event.getEntity();
        if (event.getEntity() instanceof FishHook) {
            return;
        }

        if (!(projectile.getShooter() instanceof Player player)) {
            return;
        }

        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());
        if (practiceProfile.getMatch() == null) {
            return;
        }

        EngineMatch match = (EngineMatch) practiceProfile.getMatch();
        match.getInteractionData().getProjectiles().remove(projectile);
        projectile.remove();
    }

    @EventHandler
    public void onDrop(PlayerDropItemEvent event) {
        Player player = event.getPlayer();
        EnginePracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());
        EngineMatch match = (EngineMatch) practiceProfile.getMatch();

        if (match != null) {
            if (!match.isStarted()) {
                event.setCancelled(true);
                return;
            }

            match.getInteractionData().getDroppedItems().add(event.getItemDrop());
        } else {
            if (player.getLocation().distance(practiceEngine.getServerHandler().getSpawnLocation()) <= 500) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler
    @SneakyThrows
    public void onDamage(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player player) || !(event.getDamager() instanceof Player damager)) {
            return;
        }

        PracticeProfile playerProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());
        PracticeProfile damagerProfile = practiceEngine.getProfileHandler().getProfile(damager.getUniqueId());

        if (playerProfile.getMatch() == null || !playerProfile.getMatch().equals(damagerProfile.getMatch())) {
            return;
        }

        EngineMatch match = (EngineMatch) playerProfile.getMatch();
        EngineMatchPlayer matchPlayer = (EngineMatchPlayer) match.getMatchPlayer(player.getUniqueId());
        EngineMatchPlayer matchDamager = (EngineMatchPlayer) match.getMatchPlayer(damager.getUniqueId());

        if (matchPlayer == null || matchDamager == null) {
            return;
        }

        if (!match.isStarted() || (!match.isFFA() && matchPlayer.getTeam().equals(matchDamager.getTeam()))) {
            event.setCancelled(true);
            return;
        }

        Field field = event.getClass().getDeclaredField("ghostDamage");
        field.setAccessible(true);
        boolean ghost = (boolean) field.get(event);

        matchDamager.setDamageDealt(matchDamager.getDamageDealt() + (event.getFinalDamage() / 2D));
        if (!ghost) {
            matchPlayer.setCurrentCombo(0);
            matchDamager.setHits(matchDamager.getHits() + 1);
            matchDamager.setCurrentCombo(matchDamager.getCurrentCombo() + 1);
            if (matchDamager.getCurrentCombo() > matchDamager.getLongestCombo()) {
                matchDamager.setLongestCombo(matchDamager.getCurrentCombo());
            }
        }

        boolean criticalHit = damager.getFallDistance() > 0.0F && !damager.isOnGround()
                && !damager.hasPotionEffect(PotionEffectType.BLINDNESS) && damager.getVehicle() == null;
        if (criticalHit) {
            matchDamager.setCriticalHits(matchDamager.getCriticalHits() + 1);
        }
        if (player.isBlocking()) {
            if (matchPlayer.getBlockedHits() >= 20) {
                event.setDamage(EntityDamageEvent.DamageModifier.BLOCKING, 0.0F);
                return;
            }

            matchPlayer.setBlockedHits(matchPlayer.getBlockedHits() + 1);

            ProfileData profileData = practiceEngine.getProfileHandler().getProfileData(player.getUniqueId());
            if (profileData.getSettings().isBlockHitSounds()) {
                player.playSound(player.getLocation(), Sound.ZOMBIE_METAL, 0.5f, 1f);
            }
        }
    }

    @EventHandler
    public void onShoot(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player player) || !(event.getDamager() instanceof Arrow arrow)
                || (!(arrow.getShooter() instanceof Player shooter))) {
            return;
        }

        PracticeProfile playerProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());
        PracticeProfile shooterProfile = practiceEngine.getProfileHandler().getProfile(shooter.getUniqueId());

        if (playerProfile.getMatch() == null || !playerProfile.getMatch().equals(shooterProfile.getMatch())) {
            return;
        }

        EngineMatch match = (EngineMatch) playerProfile.getMatch();
        EngineMatchPlayer matchPlayer = (EngineMatchPlayer) match.getMatchPlayer(player.getUniqueId());
        EngineMatchPlayer matchShooter = (EngineMatchPlayer) match.getMatchPlayer(shooter.getUniqueId());

        if (matchPlayer == null || matchShooter == null) {
            return;
        }

        if (!match.isStarted() || ((!match.isFFA() && !playerProfile.equals(shooterProfile) &&
                matchPlayer.getTeam().equals(matchShooter.getTeam())))) {
            event.setCancelled(true);
            return;
        }

        matchShooter.setDamageDealt(matchShooter.getDamageDealt() + (event.getFinalDamage() / 2D));
        matchPlayer.setTakenArrows(matchPlayer.getTakenArrows() + 1);
        matchShooter.setShotArrows(matchShooter.getShotArrows() + 1);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        PracticeProfile playerProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());
        if (playerProfile.getMatch() == null) {
            return;
        }

        EngineMatch match = (EngineMatch) playerProfile.getMatch();
        EngineMatchPlayer matchPlayer = (EngineMatchPlayer) match.getMatchPlayer(player.getUniqueId());
        if (!match.isStarted()) {
            event.setCancelled(true);
            return;
        }

        if (matchPlayer == null) {
            return;
        }

        List<PlayerDamageAction> playerDamageActions = match.getReplay().getAction(ReplayAction.PLAYER_DAMAGE);
        if (playerDamageActions == null) {
            playerDamageActions = new ArrayList<>();
            match.getReplay().addAction(ReplayAction.PLAYER_DAMAGE, playerDamageActions);
        }

        boolean sharpness = event instanceof EntityDamageByEntityEvent event1 && event1.getDamager() instanceof Player damager &&
                damager.getItemInHand().containsEnchantment(Enchantment.DAMAGE_ALL);
        boolean critical = event instanceof EntityDamageByEntityEvent event1 && event1.getDamager() instanceof Player damager &&
                damager.getFallDistance() > 0.0F && !damager.isOnGround() && !damager.hasPotionEffect(PotionEffectType.BLINDNESS) &&
                damager.getVehicle() == null;
        playerDamageActions.add(new PlayerDamageAction(player.getUniqueId(), sharpness, critical));

        matchPlayer.setDamageTaken(matchPlayer.getDamageTaken() + (event.getFinalDamage() / 2));

        EntityDamageEvent.DamageCause cause = event.getCause();
        if (cause == EntityDamageEvent.DamageCause.FIRE_TICK) {
            cause = EntityDamageEvent.DamageCause.FIRE;
        }
        matchPlayer.getDamageCauses().put(cause, matchPlayer.getDamageCauses().getOrDefault(cause, 0.0) + (event.getFinalDamage() / 2));
    }

    @EventHandler
    public void onPotionSplash(PotionSplashEvent event) {
        if (!(event.getEntity().getShooter() instanceof Player player)) {
            return;
        }

        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());
        if (practiceProfile.getMatch() == null) {
            return;
        }

        EngineMatch match = (EngineMatch) practiceProfile.getMatch();
        EngineMatchPlayer matchPlayer = (EngineMatchPlayer) match.getMatchPlayer(player.getUniqueId());

        if (matchPlayer == null) {
            return;
        }

        double healthBefore = player.getHealth();
        Bukkit.getScheduler().runTaskLater(practiceEngine, () -> {
            double healthAfter = player.getHealth();
            double healthRegenerated = healthAfter - healthBefore;
            healthRegenerated = Math.min(healthRegenerated, 8.0); // 4 hearts = 8 health points

            double percentage = healthRegenerated / 8.0;
            if (player.getHealth() >= player.getMaxHealth()) {
                percentage = 1.0;
            }
            int totalHits = matchPlayer.getPotionHits();

            // set the new potion accuracy
            if (matchPlayer.getPotionAccuracy() == -1) {
                matchPlayer.setPotionAccuracy(percentage);
            } else {
                matchPlayer.setPotionAccuracy((matchPlayer.getPotionAccuracy() * totalHits + percentage) / (totalHits + 1));
            }
            matchPlayer.setPotionHits(totalHits + 1);

            if (healthAfter >= player.getMaxHealth()) {
                Potion potion = Potion.fromItemStack(event.getPotion().getItem());
                int healHearts = potion.getLevel() == 2 ? 4 : 2;

                int overHealHearts = (healHearts * 2 - (int) (player.getMaxHealth() - healthBefore)) / 2;
                matchPlayer.setOverHeal(matchPlayer.getOverHeal() + overHealHearts);
            }
        }, 1L);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onRegeneration(EntityRegainHealthEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());
        if (practiceProfile.getMatch() == null) {
            return;
        }

        EngineMatch match = (EngineMatch) practiceProfile.getMatch();
        EngineMatchPlayer matchPlayer = (EngineMatchPlayer) match.getMatchPlayer(player.getUniqueId());
        if (matchPlayer == null) {
            return;
        }

        if (event.getRegainReason() == EntityRegainHealthEvent.RegainReason.SATIATED) {
            matchPlayer.setRegeneratedHealth(matchPlayer.getRegeneratedHealth() + 1);
        }
    }

    @EventHandler
    public void onPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        EnginePracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());
        EngineMatch match = (EngineMatch) practiceProfile.getMatch();

        if (match != null) {
            if (match.getArena().isGlassBorders() && !match.getPosition().getCuboid().isInside(event.getBlock().getLocation())) {
                event.setCancelled(true);
                return;
            }

            match.getInteractionData().getPlacedBlocks().add(event.getBlock().getLocation());
        } else {
            if (player.getLocation().distance(practiceEngine.getServerHandler().getSpawnLocation()) <= 500) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        EnginePracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());
        EngineMatch match = (EngineMatch) practiceProfile.getMatch();

        if (match != null) {
            if (match.getInteractionData().getPlacedBlocks().contains(event.getBlock().getLocation())) {
                return;
            }

            if (!match.getArena().isCanBreakBlocks() && !isValidBlock(event.getBlock().getType())) {
                event.setCancelled(true);
                return;
            }
            match.getInteractionData().getPlacedBlocks().add(event.getBlock().getLocation());

            Material blockType = event.getBlock().getType();
            Block block = event.getBlock();
            if (blockType == Material.STONE || blockType.name().contains("ORE")) {
                event.setCancelled(true);

                playBreakSound(player, block.getLocation(), block);
                block.getWorld().dropItemNaturally(block.getLocation().add(0.5, 0.0, 0.5), new ItemStack(Material.COBBLESTONE));
                saveBlockBreak(practiceProfile, match, block);
                block.setType(Material.AIR);
            }

            if (blockType == Material.TORCH || blockType.name().contains("RAIL") || blockType == Material.FENCE) {
                event.setCancelled(true);

                playBreakSound(player, block.getLocation(), block);
                saveBlockBreak(practiceProfile, match, block);
                block.setType(Material.AIR);
            }
        } else {
            if (player.getLocation().distance(practiceEngine.getServerHandler().getSpawnLocation()) <= 500) {
                event.setCancelled(true);
            }
        }
    }

    private void saveBlockBreak(PracticeProfile practiceProfile, EngineMatch match, Block block) {
        if (match != null) {
            List<BlockUpdateAction> actions = match.getReplay().getAction(ReplayAction.BLOCK_UPDATE);
            if (actions == null) {
                actions = new ArrayList<>();
                match.getReplay().addAction(ReplayAction.BLOCK_UPDATE, actions);
            }

            Location location = block.getLocation();
            Location centerPosition = match.getPosition().getCenter();
            location.setX(location.getX() - centerPosition.getBlockX());
            location.setY(location.getY() - centerPosition.getBlockY());
            location.setZ(location.getZ() - centerPosition.getBlockZ());
            Vector3i position = new Vector3i(location.getBlockX(), location.getBlockY(), location.getBlockZ());
            actions.add(new BlockUpdateAction(position, block.getTypeId(), block.getData(), BlockAction.BREAK));
        }
    }

    private void playBreakSound(Player exclude, Location location, Block block) {
        net.minecraft.server.v1_8_R3.Block a = net.minecraft.server.v1_8_R3.Block.getById(block.getTypeId());

        for (Entity nearbyEntity : location.getWorld().getNearbyEntities(location, 20, 20, 20)) {
            if (nearbyEntity instanceof Player player && !exclude.equals(player)) {
                player.playSound(block.getLocation(), a.stepSound.getBreakSound(), (a.stepSound.getVolume1() + 1.0F) / 2.0F, a.stepSound.getVolume2() * 0.8F);
            }
        }
    }

    @EventHandler
    public void onFromTo(BlockFromToEvent event) {
        if (practiceEngine.getServerHandler().getSpawnLocation().distance(event.getBlock().getLocation()) <= 500) {
            event.setCancelled(true);
            return;
        }

        EngineMatch match = matchHandler.getMatch(event.getBlock().getLocation());
        if (match != null) {
            match.getInteractionData().getPlacedBlocks().add(event.getBlock().getLocation());
            match.getInteractionData().getPlacedBlocks().add(event.getToBlock().getLocation());
        }
    }

    @EventHandler
    public void onBucketEmpty(PlayerBucketEmptyEvent event) {
        Player player = event.getPlayer();
        EnginePracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());
        EngineMatch match = (EngineMatch) practiceProfile.getMatch();

        if (match != null) {
            Block block = event.getBlockClicked().getRelative(event.getBlockFace());
            if (match.getArena().isGlassBorders() && (!match.getPosition().getCuboid().isInside(block.getLocation()) ||
                    match.getPosition().getWalls().contains(block.getLocation()))) {
                event.setCancelled(true);
                return;
            }

            match.getInteractionData().getPlacedBlocks().add(block.getLocation());
        } else {
            if (player.getLocation().distance(practiceEngine.getServerHandler().getSpawnLocation()) <= 500) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onBucketFill(PlayerBucketFillEvent event) {
        Player player = event.getPlayer();
        EnginePracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());
        EngineMatch match = (EngineMatch) practiceProfile.getMatch();

        if (match != null) {
            Block block = event.getBlockClicked().getRelative(event.getBlockFace());
            if (match.getArena().isGlassBorders() && !match.getPosition().getCuboid().isInside(block.getLocation())) {
                event.setCancelled(true);
                return;
            }

            match.getInteractionData().getPlacedBlocks().add(block.getLocation());
        } else {
            if (player.getLocation().distance(practiceEngine.getServerHandler().getSpawnLocation()) <= 500) {
                event.setCancelled(true);
            }
        }
    }

    private boolean isValidBlock(Material material) {
        return material == Material.YELLOW_FLOWER || material == Material.DOUBLE_PLANT || material == Material.LONG_GRASS ||
                material == Material.RED_ROSE || material == Material.SAPLING || material == Material.DEAD_BUSH ||
                material == Material.BROWN_MUSHROOM || material == Material.RED_MUSHROOM || material == Material.LEAVES ||
                material == Material.LEAVES_2 || material == Material.VINE || material == Material.WATER_LILY ||
                material == Material.CACTUS;
    }
}
