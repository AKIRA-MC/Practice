package fr.akiramc.practice.match.listener;

import com.github.retrooper.packetevents.event.PacketListenerAbstract;
import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.protocol.player.DiggingAction;
import com.github.retrooper.packetevents.util.Vector3i;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerBlockPlacement;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerDigging;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.match.EngineMatch;
import fr.akiramc.practice.match.EngineMatchHandler;
import fr.akiramc.practice.match.Match;
import fr.akiramc.practice.match.MatchPlayer;
import fr.akiramc.practice.match.offline.OfflinePlayerData;
import fr.akiramc.practice.profile.PracticeProfile;
import fr.akiramc.practice.utils.Metadata;
import lombok.RequiredArgsConstructor;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.Zombie;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.*;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.world.ChunkUnloadEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.concurrent.TimeUnit;

@RequiredArgsConstructor
public class MatchListener extends PacketListenerAbstract implements Listener {
    private final PracticeEngine practiceEngine;
    private final EngineMatchHandler matchHandler;

    @EventHandler
    public void onExplode(ItemSpawnEvent event) {
        Location location = event.getLocation();
        EngineMatch match = matchHandler.getMatch(location);
        if (match != null) {
            match.getInteractionData().getDroppedItems().add(event.getEntity());
        } else {
            if (!event.getEntity().hasMetadata(Metadata.NO_PICKUP)) {
                event.getEntity().remove();
            }
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        player.setNoDamageTicks(0);
    }

    @EventHandler
    public void onDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player)) {
            return;
        }

        if (event.getCause().name().contains("EXPLOSION")) {
            event.setDamage(event.getDamage() * 1.75);
        }
    }

    @EventHandler
    public void onExplosion(BlockExplodeEvent event) {
        Location location = event.getBlock().getLocation();
        EngineMatch match = matchHandler.getMatch(location);
        if (match != null) {
            practiceEngine.getExecutorService().schedule(() -> {
                for (MatchPlayer matchPlayer : match.getMatchPlayers()) {
                    Player player = matchPlayer.getPlayer();
                    if (player == null) {
                        continue;
                    }

                    PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());

                    Iterator<Location> clientSideBlocks = practiceProfile.getClientSideBlocks().iterator();
                    while (clientSideBlocks.hasNext()) {
                        Location clientSideBlock = clientSideBlocks.next();
                        if (clientSideBlock.getWorld().equals(location.getWorld()) && clientSideBlock.distance(location) <= 8) {
                            Block block = clientSideBlock.getBlock();
                            player.sendBlockChange(clientSideBlock, block.getType(), block.getData());
                            clientSideBlocks.remove();
                        }
                    }
                }
            }, 100, TimeUnit.MILLISECONDS);
        }
    }

    @Override
    public void onPacketReceive(PacketReceiveEvent event) {
        if (event.getPacketType() == PacketType.Play.Client.PLAYER_BLOCK_PLACEMENT) {
            WrapperPlayClientPlayerBlockPlacement wrapper = new WrapperPlayClientPlayerBlockPlacement(event);
            Player player = (Player) event.getPlayer();
            PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());

            if (practiceProfile.getMatch() != null) {
                Bukkit.getScheduler().runTask(practiceEngine, () -> {
                    if (player.getItemInHand().getType() == Material.MUSHROOM_SOUP) {
                        if (player.getHealth() >= player.getMaxHealth() || player.isDead()) {
                            return;
                        }

                        event.setCancelled(true);
                        player.setItemInHand(new ItemStack(Material.BOWL));
                        player.setHealth(Math.min(player.getHealth() + 7, player.getMaxHealth()));
                    }
                });
            }

            Vector3i blockPosition = wrapper.getBlockPosition();
            if (blockPosition.getY() > 255) {
                return;
            }

            Location location = new Location(player.getWorld(), blockPosition.getX(), blockPosition.getY(), blockPosition.getZ());
            BlockFace blockFace = wrapper.getFace() == com.github.retrooper.packetevents.protocol.world.BlockFace.OTHER ? BlockFace.SELF :
                    BlockFace.valueOf(wrapper.getFace().name());
            if (practiceProfile.getClientSideBlocks().contains(location)) {
                event.setCancelled(true);

                Block placedBlock = location.getBlock().getRelative(blockFace);
                player.sendBlockChange(placedBlock.getLocation(), placedBlock.getType(), placedBlock.getData());
                return;
            }

            World world = location.getWorld();
            if (!world.isChunkLoaded(location.getBlockX() >> 4, location.getBlockZ() >> 4)) {
                return;
            }

            Location actualLocation = location.getBlock().getRelative(blockFace).getLocation();
            Match match = practiceProfile.getMatch();
            if (match != null && match.getArena().getMaxHeight() != 0 && player.getItemInHand().getType().isSolid()) {
                match.getPosition().getHighestY(new Location(actualLocation.getWorld(), actualLocation.getX(), 100, actualLocation.getZ()));
            }
        }

        if (event.getPacketType() == PacketType.Play.Client.PLAYER_DIGGING) {
            WrapperPlayClientPlayerDigging wrapper = new WrapperPlayClientPlayerDigging(event);
            Player player = (Player) event.getPlayer();
            PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());

            if (wrapper.getAction() == DiggingAction.FINISHED_DIGGING) {
                Vector3i blockPosition = wrapper.getBlockPosition();
                Location location = new Location(player.getWorld(), blockPosition.getX(), blockPosition.getY(), blockPosition.getZ());
                if (practiceProfile.getClientSideBlocks().contains(location)) {
                    event.setCancelled(true);
                    player.sendBlockChange(location, Material.STAINED_GLASS, (byte) 3);
                }
            }
        }
    }

    @EventHandler
    public void onPlack(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());

        if (practiceProfile.getMatch() != null && practiceProfile.getMatch().getArena().getMaxHeight() > 0) {
            Match match = practiceProfile.getMatch();
            Location location = event.getBlock().getLocation();
            int highestY = match.getPosition().getHighestY(new Location(location.getWorld(), location.getX(), 100, location.getZ()));
            if (location.getY() > highestY + match.getArena().getMaxHeight()) {
                event.setCancelled(true);
                player.sendMessage(CC.prefix("§cVous avez atteint la hauteur maximale de la map.", CC.AKIRA_PREFIX));
            }
        }
    }

    @EventHandler
    public void unChunkUnload(ChunkUnloadEvent event) {
        Chunk chunk = event.getChunk();

        // pue la merde refaire
        for (Zombie zombie : chunk.getEntities(Zombie.class)) {
            if (zombie.getLocation().getChunk().equals(chunk)) {
                event.setCancelled(true);
                break;
            }
        }
    }

    @EventHandler
    public void onHunger(FoodLevelChangeEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());
        Match match = practiceProfile.getMatch();

        if (match != null && match.getKit().isNoHunger()) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onItemPrepare(CraftItemEvent event) {
        Player player = (Player) event.getWhoClicked();
        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());
        Match match = practiceProfile.getMatch();

        if (match != null && !match.getKit().isCanCraft()) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onHeal(EntityRegainHealthEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());
        Match match = practiceProfile.getMatch();
        if (match == null) {
            return;
        }

        if (!match.getKit().isNaturalRegen() && (event.getRegainReason() == EntityRegainHealthEvent.RegainReason.REGEN ||
                event.getRegainReason() == EntityRegainHealthEvent.RegainReason.SATIATED)) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onConsume(PlayerItemConsumeEvent event) {
        Player player = event.getPlayer();
        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());
        Match match = practiceProfile.getMatch();
        ItemStack itemStack = event.getItem();

        if (match != null && itemStack.getType() == Material.GOLDEN_APPLE && itemStack.hasItemMeta() && itemStack.getItemMeta().hasDisplayName()
                && itemStack.getItemMeta().getDisplayName().equals("§6Golden Head")) {
            Bukkit.getScheduler().runTaskLater(practiceEngine, () -> {
                player.removePotionEffect(PotionEffectType.REGENERATION);
                player.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 9 * 20, 1, false, true));
            }, 1L);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());

        if (practiceProfile.getMatch() != null) {
            Match match = practiceProfile.getMatch();
            MatchPlayer matchPlayer = match.getMatchPlayer(player.getUniqueId());
            OfflinePlayerData offlinePlayerData = matchPlayer.getOfflinePlayerData();

            offlinePlayerData.setInventory(player.getInventory().getContents());
            offlinePlayerData.setArmor(player.getInventory().getArmorContents());
            offlinePlayerData.setPotionEffects(new ArrayList<>(player.getActivePotionEffects()));
            offlinePlayerData.setFoodLevel(player.getFoodLevel());
            offlinePlayerData.setHealth(player.getHealth());
            offlinePlayerData.setSaturation(player.getSaturation());
            offlinePlayerData.setLocation(player.getLocation());
            offlinePlayerData.setAbsorptionHearts(((CraftPlayer) player).getHandle().getAbsorptionHearts());
            offlinePlayerData.setMaxHealth(player.getMaxHealth());
            offlinePlayerData.setFireTicks(player.getFireTicks());
            offlinePlayerData.setLogoutTime(System.currentTimeMillis());

            Zombie zombie = (Zombie) player.getWorld().spawnEntity(player.getLocation(), EntityType.ZOMBIE);
            zombie.setBaby(false);
            zombie.setCustomName("§4✗ §c" + player.getName());
            zombie.setCustomNameVisible(true);
            zombie.setCanPickupItems(false);
            zombie.setRemoveWhenFarAway(false);
            zombie.setMaxHealth(player.getMaxHealth());
            zombie.setHealth(player.getHealth());
            zombie.setFireTicks(player.getFireTicks());
            zombie.addPotionEffects(player.getActivePotionEffects());
            zombie.getEquipment().setArmorContents(player.getInventory().getArmorContents());
            zombie.getEquipment().setItemInHand(player.getInventory().getItemInHand());
            zombie.getEquipment().setArmorContents(player.getInventory().getArmorContents());

            offlinePlayerData.setZombie(zombie);
        }

        if (practiceProfile.getSpectatingMatch() != null) {
            Match match = practiceProfile.getSpectatingMatch();
            match.removeSpectator(practiceProfile, false);
        }
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());

        if (practiceProfile.getMatch() != null) {
            Match match = practiceProfile.getMatch();
            MatchPlayer matchPlayer = match.getMatchPlayer(player.getUniqueId());

            event.setDroppedExp(0);
            event.setKeepInventory(true);
            event.setKeepLevel(true);
            event.setDeathMessage(null);

            matchPlayer.handleDeath(player, player.getKiller());
        }
    }

    @EventHandler
    public void onShoot(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player player) || !(event.getDamager() instanceof Arrow arrow)
                || !(arrow.getShooter() instanceof Player shooter)) {
            return;
        }

        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());
        PracticeProfile shooterProfile = practiceEngine.getProfileHandler().getProfile(shooter.getUniqueId());
        Match match = practiceProfile.getMatch();
        if (match != null && match.equals(shooterProfile.getMatch())) {
            double fullPlayerHealth = player.getHealth() + ((CraftPlayer) player).getHandle().getAbsorptionHearts();
            fullPlayerHealth -= event.getFinalDamage();
            if (fullPlayerHealth > 0) {
                shooter.sendMessage(CC.prefix("§c" + player.getName() + " §fest maintenant à §c" +
                        EngineMatch.HEALTH_FORMAT.format(fullPlayerHealth) + "❤§f.", CC.AKIRA_PREFIX));
            }
        }
    }

    @EventHandler
    public void onZombieDeath(EntityDeathEvent event) {
        if (!(event.getEntity() instanceof Zombie zombie)) {
            return;
        }

        Match match = null;
        MatchPlayer matchPlayer = null;
        for (Match otherMatch : matchHandler.getMatches()) {
            for (MatchPlayer otherMatchPlayer : otherMatch.getMatchPlayers()) {
                if (zombie.equals(otherMatchPlayer.getOfflinePlayerData().getZombie())) {
                    match = otherMatch;
                    matchPlayer = otherMatchPlayer;
                    break;
                }
            }
        }

        if (match == null) {
            return;
        }

        matchPlayer.handleDeath(null, zombie.getKiller());

        zombie.remove();
        event.getDrops().clear();
        event.setDroppedExp(0);
    }
}
