package fr.akiramc.practice.match.listener;

import com.github.retrooper.packetevents.event.PacketListener;
import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.protocol.player.DiggingAction;
import com.github.retrooper.packetevents.util.Vector3d;
import com.github.retrooper.packetevents.util.Vector3i;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerBlockPlacement;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerDigging;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.kit.EngineKit;
import fr.akiramc.practice.match.EngineMatch;
import fr.akiramc.practice.match.EngineMatchHandler;
import fr.akiramc.practice.match.Match;
import fr.akiramc.practice.match.MatchPlayer;
import fr.akiramc.practice.match.offline.OfflinePlayerData;
import fr.akiramc.practice.profile.EnginePracticeProfile;
import fr.akiramc.practice.profile.PracticeProfile;
import fr.akiramc.practice.replay.action.ReplayAction;
import fr.akiramc.practice.replay.action.list.BlockUpdateAction;
import fr.akiramc.practice.replay.action.list.PlayerCustomAction;
import fr.akiramc.practice.replay.action.list.PlayerProjectileAction;
import fr.akiramc.practice.replay.action.list.PlayerSwingAction;
import fr.akiramc.practice.replay.action.list.block.BlockAction;
import fr.akiramc.practice.replay.action.list.block.GlobalAction;
import fr.akiramc.practice.utils.Metadata;
import lombok.RequiredArgsConstructor;
import net.minecraft.server.v1_8_R3.EntityPotion;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockState;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftThrownPotion;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.*;
import org.bukkit.event.entity.*;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.player.*;
import org.bukkit.event.world.ChunkUnloadEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.material.Bed;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.TimeUnit;

@RequiredArgsConstructor
public class MatchListener implements PacketListener, Listener {
    private final PracticeEngine practiceEngine;
    private final EngineMatchHandler matchHandler;

    @EventHandler
    public void onExplode(ItemSpawnEvent event) {
        Location location = event.getLocation();
        EngineMatch match = matchHandler.getMatch(location);
        if (match != null) {
            match.getInteractionData().getDroppedItems().add(event.getEntity());
        } else {
            Bukkit.getScheduler().runTaskLater(practiceEngine, () -> {
                if (!event.getEntity().hasMetadata(Metadata.NO_PICKUP)) {
                    event.getEntity().remove();
                }
            }, 1);

        }
    }

    @EventHandler
    public void onPotionConsume(PlayerItemConsumeEvent event) {
        Player player = event.getPlayer();

        if (event.getItem().getType() == Material.POTION) {
            int slot = player.getInventory().getHeldItemSlot();
            Bukkit.getScheduler().runTaskLater(practiceEngine, () -> {
                ItemStack slotItem = player.getInventory().getItem(slot);
                if (slotItem.getType() == Material.GLASS_BOTTLE) {
                    player.getInventory().setItem(slot, null);
                }
            }, 1);
        }
    }

        /*@EventHandler
    public void onDamage(EntityDamageByEntityEvent event) {
        if (event.getDamager() instanceof Player damager) {
            PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(damager.getUniqueId());
            Match match = practiceProfile.getMatch();
            Material inHand = damager.getItemInHand().getType();

            if (match != null && match.getKit().getCustomDamages().containsKey(inHand)) {
                event.setDamage(EntityDamageEvent.DamageModifier.BASE,
                        event.getDamage(EntityDamageEvent.DamageModifier.BASE) * match.getKit().getCustomDamages().get(inHand));
            }
        }
    }*/

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        player.setNoDamageTicks(0);
    }

    @EventHandler
    public void onChestEnchantInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();

        if (event.getAction() == Action.RIGHT_CLICK_BLOCK) {
            Block block = event.getClickedBlock();
            if (block != null && (block.getType() == Material.ENCHANTMENT_TABLE || block.getType() == Material.CHEST) && !player.isSneaking()) {
                event.setCancelled(true);
            }
        }
     }

    @EventHandler
    public void onDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        if (event.getCause().name().contains("EXPLOSION")) {
            event.setDamage(event.getDamage() * 1.75);
        }

        EnginePracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player);
        if (practiceProfile.getMatch() == null) {
            return;
        }

        EngineKit engineKit = (EngineKit) practiceProfile.getMatch().getKit();
        Material suffocatingBlock = player.getEyeLocation().getBlock().getType();
        long lastSuffocatingDamage = practiceProfile.getLastSuffocatingTime();
        if (suffocatingBlock == Material.OBSIDIAN && engineKit.isObsidianKill()) {
            if (System.currentTimeMillis() - lastSuffocatingDamage > 1000) {
                practiceProfile.setSuffocatingTicks(0);
            }

            if (practiceProfile.getSuffocatingTicks() >= 20) {
                player.setHealth(0);
                event.setCancelled(true);
                player.getWorld().playSound(player.getLocation(), Sound.ITEM_BREAK, 1f, 1f);
            } else {
                practiceProfile.setSuffocatingTicks(practiceProfile.getSuffocatingTicks() + 1);
                practiceProfile.setLastSuffocatingTime(System.currentTimeMillis());
            }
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
        if (event.getPacketType() == PacketType.Play.Client.ANIMATION) {
            Player player = event.getPlayer();
            if (player == null) {
                return;
            }

            PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());
            if (practiceProfile == null) {
                return;
            }

            EngineMatch match = (EngineMatch) practiceProfile.getMatch();

            if (match != null) {
                List<PlayerSwingAction> actions = match.getReplay().getAction(ReplayAction.PLAYER_SWING);
                if (actions == null) {
                    actions = new ArrayList<>();
                    match.getReplay().addAction(ReplayAction.PLAYER_SWING, actions);
                }
                actions.add(new PlayerSwingAction(player.getUniqueId()));
            }
        }

        if (event.getPacketType() == PacketType.Play.Client.PLAYER_BLOCK_PLACEMENT) {
            WrapperPlayClientPlayerBlockPlacement wrapper = new WrapperPlayClientPlayerBlockPlacement(event);
            Player player = event.getPlayer();
            EnginePracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());
            if (practiceProfile == null) {
                return;
            }

            if (practiceProfile.getMatch() != null) {
                ItemStack itemStack = player.getItemInHand();
                int slot = player.getInventory().getHeldItemSlot();
                if (practiceProfile.isSouping() && System.currentTimeMillis() - practiceProfile.getLastSoupTime() < 50) {
                    return;
                }

                practiceProfile.setSouping(true);
                practiceProfile.setLastSoupTime(System.currentTimeMillis());
                Bukkit.getScheduler().runTask(practiceEngine, () -> {
                    practiceProfile.setSouping(false);
                    if (player.getHealth() >= player.getMaxHealth() || player.isDead()) {
                        return;
                    }

                    ItemStack currentItem = player.getItemInHand();
                    if (itemStack.getType() != Material.MUSHROOM_SOUP && currentItem.getType() != Material.MUSHROOM_SOUP) {
                        return;
                    }

                    int newSlot = itemStack.getType() == Material.MUSHROOM_SOUP ? slot : player.getInventory().getHeldItemSlot();
                    player.getInventory().setItem(newSlot, new ItemStack(Material.BOWL));

                    double overHeal = player.getHealth() + 7 - player.getMaxHealth();
                    if (overHeal > 0) {
                        MatchPlayer matchPlayer = practiceProfile.getMatch().getMatchPlayer(player.getUniqueId());
                        matchPlayer.setOverHeal(matchPlayer.getOverHeal() + (overHeal / 2));
                    }
                    player.setHealth(Math.min(player.getHealth() + 7, player.getMaxHealth()));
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
                match.getPosition().getHighestY(new Location(actualLocation.getWorld(), actualLocation.getBlockX(), 100,
                        actualLocation.getBlockZ()));
            }
        }

        if (event.getPacketType() == PacketType.Play.Client.PLAYER_DIGGING) {
            WrapperPlayClientPlayerDigging wrapper = new WrapperPlayClientPlayerDigging(event);
            Player player = event.getPlayer();
            PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());
            if (practiceProfile == null) {
                return;
            }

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
    public void onSplash(PotionSplashEvent event) {
        ThrownPotion thrownPotion = event.getEntity();
        EntityPotion entityPotion = ((CraftThrownPotion) thrownPotion).getHandle();
        int data = entityPotion.getPotionValue();
        Location location = thrownPotion.getLocation();
        EngineMatch match = matchHandler.getMatch(location);
        if (match != null) {
            List<PlayerCustomAction> actions = match.getReplay().getAction(ReplayAction.PLAYER_CUSTOM);
            if (actions == null) {
                actions = new ArrayList<>();
                match.getReplay().addAction(ReplayAction.PLAYER_CUSTOM, actions);
            }

            Location centerPosition = match.getPosition().getCenter();
            Vector3d vector3d = new Vector3d(location.getX() - centerPosition.getBlockX(), location.getY() - centerPosition.getBlockY(),
                    location.getZ() - centerPosition.getBlockZ());
            actions.add(new PlayerCustomAction(GlobalAction.POTION_SPLASH, vector3d, data));
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onLaunch(ProjectileLaunchEvent event) {
        if (!(event.getEntity().getShooter() instanceof Player player)) {
            return;
        }

        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());
        EngineMatch match = (EngineMatch) practiceProfile.getMatch();
        if (match != null) {
            List<PlayerProjectileAction> actions = match.getReplay().getAction(ReplayAction.PLAYER_PROJECTILE);
            if (actions == null) {
                actions = new ArrayList<>();
                match.getReplay().addAction(ReplayAction.PLAYER_PROJECTILE, actions);
            }

            Entity entity = event.getEntity();
            Location centerPosition = match.getPosition().getCenter();
            Vector3d location = new Vector3d(entity.getLocation().getX() - centerPosition.getBlockX(), entity.getLocation().getY() - centerPosition.getBlockY(),
                    entity.getLocation().getZ() - centerPosition.getBlockZ());
            Vector3d velocity = new Vector3d(entity.getVelocity().getX(), entity.getVelocity().getY(), entity.getVelocity().getZ());
            int yaw = (int) entity.getLocation().getYaw();
            int pitch = (int) entity.getLocation().getPitch();
            int data = entity instanceof ThrownPotion thrownPotion ? thrownPotion.getItem().getDurability() : 0;
            actions.add(new PlayerProjectileAction(player.getUniqueId(), entity.getUniqueId(), location, yaw, pitch, velocity, entity.getType(), data));

            new BukkitRunnable() {
                @Override
                public void run() {
                    if (entity.isDead()) {
                        List<PlayerProjectileAction> actions = match.getReplay().getAction(ReplayAction.PLAYER_PROJECTILE);
                        if (actions == null) {
                            actions = new ArrayList<>();
                            match.getReplay().addAction(ReplayAction.PLAYER_PROJECTILE, actions);
                        }

                        actions.add(new PlayerProjectileAction(player.getUniqueId(), entity.getUniqueId()));
                        cancel();
                    }
                }
            }.runTaskTimer(practiceEngine, 1, 1);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBucketEmpty(PlayerBucketEmptyEvent event) {
        Player player = event.getPlayer();
        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());
        EngineMatch match = (EngineMatch) practiceProfile.getMatch();
        if (match != null) {
            List<BlockUpdateAction> actions = match.getReplay().getAction(ReplayAction.BLOCK_UPDATE);
            if (actions == null) {
                actions = new ArrayList<>();
                match.getReplay().addAction(ReplayAction.BLOCK_UPDATE, actions);
            }

            Location location = event.getBlockClicked().getRelative(event.getBlockFace()).getLocation();
            Location centerPosition = match.getPosition().getCenter();
            location.setX(location.getX() - centerPosition.getBlockX());
            location.setY(location.getY() - centerPosition.getBlockY());
            location.setZ(location.getZ() - centerPosition.getBlockZ());
            Vector3i position = new Vector3i(location.getBlockX(), location.getBlockY(), location.getBlockZ());
            Material material = event.getBucket().equals(Material.WATER_BUCKET) ? Material.WATER : Material.LAVA;
            actions.add(new BlockUpdateAction(position, material.getId(), (byte) 0, null));
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onFill(PlayerBucketFillEvent event) {
        Player player = event.getPlayer();
        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());
        EngineMatch match = (EngineMatch) practiceProfile.getMatch();
        if (match != null) {
            List<BlockUpdateAction> actions = match.getReplay().getAction(ReplayAction.BLOCK_UPDATE);
            if (actions == null) {
                actions = new ArrayList<>();
                match.getReplay().addAction(ReplayAction.BLOCK_UPDATE, actions);
            }

            Location location = event.getBlockClicked().getRelative(event.getBlockFace()).getLocation();
            Location centerPosition = match.getPosition().getCenter();
            location.setX(location.getX() - centerPosition.getBlockX());
            location.setY(location.getY() - centerPosition.getBlockY());
            location.setZ(location.getZ() - centerPosition.getBlockZ());
            Vector3i position = new Vector3i(location.getBlockX(), location.getBlockY(), location.getBlockZ());
            actions.add(new BlockUpdateAction(position, Material.AIR.getId(), (byte) 0, null));
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockFromTo(BlockFromToEvent event) {
        Block block = event.getToBlock();
        EngineMatch match = matchHandler.getMatch(block.getLocation());
        if (match != null) {
            Bukkit.getScheduler().runTaskLater(practiceEngine, () -> {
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
                actions.add(new BlockUpdateAction(position, block.getTypeId(), block.getData(), null));
            }, 1);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onInteract(PlayerInteractEvent event) {
        Block block = event.getClickedBlock();
        Player player = event.getPlayer();
        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());
        EngineMatch match = (EngineMatch) practiceProfile.getMatch();

        if (match != null && event.getAction() == Action.LEFT_CLICK_BLOCK && !event.isCancelled()) {
            block = block.getRelative(BlockFace.UP);
            if (block.getType() != Material.FIRE) {
                return;
            }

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
            actions.add(new BlockUpdateAction(position, Material.FIRE.getId(), (byte) 0, BlockAction.BREAK));
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockFade(BlockFadeEvent event) {
        Block block = event.getBlock();
        EngineMatch match = matchHandler.getMatch(block.getLocation());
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
            actions.add(new BlockUpdateAction(position, Material.AIR.getId(), (byte) 0, BlockAction.BREAK));
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onIgnite(BlockIgniteEvent event) {
        Block block = event.getBlock();
        EngineMatch match = matchHandler.getMatch(block.getLocation());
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
            actions.add(new BlockUpdateAction(position, Material.FIRE.getId(), (byte) 0, null));
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onExplode(BlockExplodeEvent event) {
        Block block = event.getBlock();
        EngineMatch match = matchHandler.getMatch(block.getLocation());
        if (match != null) {
            List<PlayerCustomAction> playerCustomActions = match.getReplay().getAction(ReplayAction.PLAYER_CUSTOM);
            if (playerCustomActions == null) {
                playerCustomActions = new ArrayList<>();
                match.getReplay().addAction(ReplayAction.PLAYER_CUSTOM, playerCustomActions);
            }

            Location centerPosition = match.getPosition().getCenter();
            Vector3d customLocation = new Vector3d(block.getX() - centerPosition.getBlockX(), block.getY() - centerPosition.getBlockY(),
                    block.getZ() - centerPosition.getBlockZ());
            playerCustomActions.add(new PlayerCustomAction(GlobalAction.EXPLOSION, customLocation, event.getYield()));

            List<BlockUpdateAction> actions = match.getReplay().getAction(ReplayAction.BLOCK_UPDATE);
            if (actions == null) {
                actions = new ArrayList<>();
                match.getReplay().addAction(ReplayAction.BLOCK_UPDATE, actions);
            }

            for (Block block1 : event.blockList()) {
                Location location = block1.getLocation();
                location.setX(location.getX() - centerPosition.getBlockX());
                location.setY(location.getY() - centerPosition.getBlockY());
                location.setZ(location.getZ() - centerPosition.getBlockZ());
                Vector3i position = new Vector3i(location.getBlockX(), location.getBlockY(), location.getBlockZ());
                actions.add(new BlockUpdateAction(position, Material.AIR.getId(), (byte) 0, BlockAction.EXPLODE));
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());

        EngineMatch match = (EngineMatch) practiceProfile.getMatch();
        if (match != null) {
            List<BlockUpdateAction> actions = match.getReplay().getAction(ReplayAction.BLOCK_UPDATE);
            if (actions == null) {
                actions = new ArrayList<>();
                match.getReplay().addAction(ReplayAction.BLOCK_UPDATE, actions);
            }

            Block block = event.getBlock();
            Location location = event.getBlock().getLocation();
            Location centerPosition = match.getPosition().getCenter();
            location.setX(location.getX() - centerPosition.getBlockX());
            location.setY(location.getY() - centerPosition.getBlockY());
            location.setZ(location.getZ() - centerPosition.getBlockZ());
            Vector3i position = new Vector3i(location.getBlockX(), location.getBlockY(), location.getBlockZ());
            actions.add(new BlockUpdateAction(position, block.getTypeId(), block.getData(), BlockAction.BREAK));

            if (block.getType() == Material.BED_BLOCK) {
                Bed bed = (Bed) block.getState().getData();
                Block bedBlock = block.getRelative(bed.getFacing());
                Location bedLocation = bedBlock.getLocation();
                bedLocation.setX(bedLocation.getX() - centerPosition.getBlockX());
                bedLocation.setY(bedLocation.getY() - centerPosition.getBlockY());
                bedLocation.setZ(bedLocation.getZ() - centerPosition.getBlockZ());
                Vector3i bedPosition = new Vector3i(bedLocation.getBlockX(), bedLocation.getBlockY(), bedLocation.getBlockZ());
                actions.add(new BlockUpdateAction(bedPosition, bedBlock.getTypeId(), bedBlock.getData(), BlockAction.BREAK));
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());

        EngineMatch match = (EngineMatch) practiceProfile.getMatch();
        if (match != null) {
            List<BlockUpdateAction> actions = match.getReplay().getAction(ReplayAction.BLOCK_UPDATE);
            if (actions == null) {
                actions = new ArrayList<>();
                match.getReplay().addAction(ReplayAction.BLOCK_UPDATE, actions);
            }

            Block block = event.getBlockPlaced();
            Location location = event.getBlock().getLocation();
            Location centerPosition = match.getPosition().getCenter();
            location.setX(location.getX() - centerPosition.getBlockX());
            location.setY(location.getY() - centerPosition.getBlockY());
            location.setZ(location.getZ() - centerPosition.getBlockZ());
            Vector3i position = new Vector3i(location.getBlockX(), location.getBlockY(), location.getBlockZ());
            actions.add(new BlockUpdateAction(position, block.getTypeId(), block.getData(), BlockAction.PLACE));
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onMultiPlace(BlockMultiPlaceEvent event) {
        Player player = event.getPlayer();
        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());

        EngineMatch match = (EngineMatch) practiceProfile.getMatch();
        if (match != null) {
            List<BlockUpdateAction> actions = match.getReplay().getAction(ReplayAction.BLOCK_UPDATE);
            if (actions == null) {
                actions = new ArrayList<>();
                match.getReplay().addAction(ReplayAction.BLOCK_UPDATE, actions);
            }

            for (BlockState blockState : event.getReplacedBlockStates()) {
                Location location = blockState.getLocation();
                Block block = location.getBlock();
                Location centerPosition = match.getPosition().getCenter();
                location.setX(location.getX() - centerPosition.getBlockX());
                location.setY(location.getY() - centerPosition.getBlockY());
                location.setZ(location.getZ() - centerPosition.getBlockZ());
                Vector3i position = new Vector3i(location.getBlockX(), location.getBlockY(), location.getBlockZ());
                actions.add(new BlockUpdateAction(position, block.getTypeId(), block.getData(), BlockAction.PLACE));
            }
        }
    }

    @EventHandler
    public void onPlace2(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());
        EngineMatch match = (EngineMatch) practiceProfile.getMatch();
        if (match != null && match.getArena().getMaxHeight() > 0) {
            Location location = event.getBlock().getLocation();
            int highestY = match.getPosition().getHighestY(new Location(location.getWorld(), location.getBlockX(), 100,
                    location.getBlockZ()));
            if (location.getY() > highestY + match.getArena().getMaxHeight()) {
                event.setCancelled(true);
                player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "match_max_height_reached", "§cVous avez atteint la hauteur maximale de la map."));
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

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onConsume(PlayerItemConsumeEvent event) {
        Player player = event.getPlayer();
        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());
        EngineMatch match = (EngineMatch) practiceProfile.getMatch();
        ItemStack itemStack = event.getItem();

        if (match != null) {
            List<PlayerCustomAction> actions = match.getReplay().getAction(ReplayAction.PLAYER_CUSTOM);
            if (actions == null) {
                actions = new ArrayList<>();
                match.getReplay().addAction(ReplayAction.PLAYER_CUSTOM, actions);
            }

            Location centerPosition = match.getPosition().getCenter();
            Vector3d location = new Vector3d(player.getLocation().getX() - centerPosition.getBlockX(),
                    player.getLocation().getY() - centerPosition.getBlockY(), player.getLocation().getZ() - centerPosition.getBlockZ());
            actions.add(new PlayerCustomAction(GlobalAction.FINISHED_EATING, location, 0));
        }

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

            Bukkit.getScheduler().runTaskLater(practiceEngine.getPlugin(), () -> {
                Player newPlayer = Bukkit.getPlayer(player.getUniqueId());
                if (offlinePlayerData.getZombie() != null && offlinePlayerData.getZombie().getUniqueId().equals(zombie.getUniqueId()) && newPlayer == null) {
                    zombie.damage(9999);
                }
            }, 3 * 20 * 60);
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
                //shooter.sendMessage(CC.prefix("§c" + player.getName() + " §fest maintenant à §c" +
                //        EngineMatch.HEALTH_FORMAT.format(fullPlayerHealth) + "❤§f.", CC.AKIRA_PREFIX));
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
