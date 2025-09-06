package fr.akiramc.practice.profile.listener;

import com.github.retrooper.packetevents.event.PacketListenerAbstract;
import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.protocol.player.DiggingAction;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerBlockPlacement;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerDigging;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientSteerVehicle;
import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.event.PlayerFreezeEvent;
import fr.akiramc.bukkit.event.PlayerLanguageEvent;
import fr.akiramc.bukkit.util.SitUtil;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.kit.EngineKit;
import fr.akiramc.practice.match.Match;
import fr.akiramc.practice.match.MatchPlayer;
import fr.akiramc.practice.match.offline.OfflinePlayerData;
import fr.akiramc.practice.party.Party;
import fr.akiramc.practice.party.PartyMember;
import fr.akiramc.practice.profile.EnginePracticeProfile;
import fr.akiramc.practice.profile.EngineProfileHandler;
import fr.akiramc.practice.profile.PracticeProfile;
import fr.akiramc.practice.profile.data.EngineProfileData;
import fr.akiramc.practice.profile.data.ProfileData;
import fr.akiramc.practice.profile.queue.EngineProfileQueue;
import fr.akiramc.practice.utils.Metadata;
import fr.akiramc.shared.API;
import fr.akiramc.shared.ClientAPI;
import fr.akiramc.shared.event.Subscribe;
import fr.akiramc.shared.i18n.TranslationLang;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.practice.PracticeSeason;
import fr.akiramc.shared.punishment.Punishment;
import fr.akiramc.shared.punishment.event.list.PunishmentAddEvent;
import fr.akiramc.shared.rank.Rank;
import fr.akiramc.shared.rank.RankWeight;
import fr.akiramc.shared.server.bukkit.BukkitServerType;
import fr.akiramc.shared.util.chat.SharedColor;
import io.stryx.spigot.api.event.player.PlayerTrackerUpdateEvent;
import lombok.RequiredArgsConstructor;
import net.akiramc.spigot.knockback.Knockback;
import net.akiramc.spigot.knockback.KnockbackHandler;
import net.md_5.bungee.api.chat.TextComponent;
import net.minecraft.server.v1_8_R3.EntityLiving;
import org.apache.commons.lang3.StringUtils;
import org.bukkit.*;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftLivingEntity;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Zombie;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.player.*;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@RequiredArgsConstructor
public class ProfileListener extends PacketListenerAbstract implements Listener {
    private final PracticeEngine practiceEngine;
    private final EngineProfileHandler profileHandler;

    @EventHandler
    public void onInteract2(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        EnginePracticeProfile profile = profileHandler.getProfile(player);

        if (player.getLocation().distance(practiceEngine.getServerHandler().getSpawnLocation()) <= 500) {
            event.setCancelled(true);
        }

        if (!ClientAPI.DEV) {
            return;
        }
        if (profile.isInLobby() && event.getItem() != null && event.getItem().getType() == Material.DIAMOND_SWORD) {
            EngineKit kit = practiceEngine.getKitHandler().getKit("FinalUHC");
            if (profile.getQueue(kit) != null) {
                return;
            }

            profile.addQueue(new EngineProfileQueue(profile, kit, true));
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onFlight(PlayerToggleFlightEvent event) {
        Player player = event.getPlayer();
        EnginePracticeProfile profile = profileHandler.getProfile(player);
        ProfileData profileData = profileHandler.getProfileData(player.getUniqueId());

        if (player.getLocation().distance(practiceEngine.getServerHandler().getSpawnLocation()) < 500) {
            if (profile.isInLobby() && profile.hasLite(player) && event.isFlying() && !profileData.getSettings().isFlying()) {
                profile.setLastFlightEnabled(System.currentTimeMillis());
                event.setCancelled(true);
                player.setAllowFlight(false);

                Vector velocity = player.getLocation().getDirection().multiply(1.6);
                velocity.setY(Math.min(1.3, Math.max(0, velocity.getY()) + 1));

                player.setVelocity(velocity);
                player.playSound(player.getLocation(), Sound.FIREWORK_LAUNCH, 1f, 1f);
            }
        }
    }

    @EventHandler
    public void onDamage(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player player) || !(event.getEntity() instanceof Player target)) {
            return;
        }

        PracticeProfile practiceProfile = profileHandler.getProfile(player.getUniqueId());
        PracticeProfile targetProfile = profileHandler.getProfile(target.getUniqueId());

        if (player.getLocation().distance(practiceEngine.getServerHandler().getSpawnLocation()) < 500) {
            if (practiceProfile.isInLobby() && targetProfile.isInLobby() && player.getItemInHand().getType() == Material.DIAMOND_SWORD) {
                player.performCommand("duel " + target.getName());
            }
        } else {
            boolean strengthEffect = player.hasPotionEffect(PotionEffectType.INCREASE_DAMAGE);
            if (!strengthEffect) {
                return;
            }

            int amplifier = player.getActivePotionEffects().stream()
                    .filter(effect -> effect.getType().equals(PotionEffectType.INCREASE_DAMAGE))
                    .findFirst().get().getAmplifier();
            double multiplier = 1.0 + (amplifier * 1.25);
            double damage = event.getDamage() * multiplier;
            event.setDamage(damage);
        }
    }

    @Override
    public void onPacketReceive(PacketReceiveEvent event) {
        if (event.getPacketType() == PacketType.Play.Client.ANIMATION) {
            Player player = event.getPlayer();
            if (player == null) {
                return;
            }

            EnginePracticeProfile practiceProfile = profileHandler.getProfile(player);
            if (practiceProfile == null) {
                return;
            }

            long lastBlockPlaced = practiceProfile.getLastBlockPlace();
            if (practiceProfile.isPlaying() && !practiceProfile.isCancelClicksPerSecond() && System.currentTimeMillis() - lastBlockPlaced > 50) {
                practiceProfile.getRecentClicks().add(System.currentTimeMillis());
            }
        }

        if (event.getPacketType() == PacketType.Play.Client.PLAYER_BLOCK_PLACEMENT) {
            WrapperPlayClientPlayerBlockPlacement wrapper = new WrapperPlayClientPlayerBlockPlacement(event);
            Player player = event.getPlayer();
            if (player == null || wrapper.getBlockPosition().getY() >= 255) {
                return;
            }

            EnginePracticeProfile practiceProfile = profileHandler.getProfile(player.getUniqueId());
            if (practiceProfile == null) {
                return;
            }

            practiceProfile.setLastBlockPlace(System.currentTimeMillis());
        }

        if (event.getPacketType() == PacketType.Play.Client.PLAYER_DIGGING) {
            WrapperPlayClientPlayerDigging wrapper = new WrapperPlayClientPlayerDigging(event);
            Player player = event.getPlayer();
            if (player == null) {
                return;
            }
            EnginePracticeProfile practiceProfile = profileHandler.getProfile(player.getUniqueId());
            if (practiceProfile == null) {
                return;
            }

            if (wrapper.getAction() == DiggingAction.START_DIGGING) {
                practiceProfile.setCancelClicksPerSecond(true);
            } else if (wrapper.getAction() == DiggingAction.FINISHED_DIGGING || wrapper.getAction() == DiggingAction.CANCELLED_DIGGING) {
                practiceProfile.setCancelClicksPerSecond(false);
            }
        }

        if (event.getPacketType() == PacketType.Play.Client.STEER_VEHICLE) {
            Player player = event.getPlayer();
            if (player == null) {
                return;
            }
            EnginePracticeProfile practiceProfile = profileHandler.getProfile(player.getUniqueId());
            if (practiceProfile == null) {
                return;
            }

            WrapperPlayClientSteerVehicle wrapper = new WrapperPlayClientSteerVehicle(event);

            boolean forward = wrapper.getForward() > 0;
            boolean backward = wrapper.getForward() < 0;
            boolean left = wrapper.getSideways() > 0;
            boolean right = wrapper.getSideways() < 0;
            boolean jump = wrapper.isJump();

            if (practiceProfile.getSpawnedEntity() != null) {
                Entity vehicleEntity = player.getVehicle();
                if (vehicleEntity == null || !vehicleEntity.equals(practiceProfile.getSpawnedEntity())) {
                    return;
                }

                if (forward || backward || left || right || jump) {
                    LivingEntity pet = practiceProfile.getSpawnedEntity();
                    if (!pet.isValid()) {
                        return;
                    }

                    float yaw = player.getLocation().getYaw();
                    float pitch = player.getLocation().getPitch();

                    Bukkit.getScheduler().runTask(practiceEngine, () -> {
                        EntityLiving entityLiving = ((CraftLivingEntity) pet).getHandle();
                        entityLiving.yaw = yaw;
                        entityLiving.pitch = pitch;

                        double xVel = 0, zVel = 0;
                        
                        if (pet.isOnGround()) {
                            // Vitesse normale au sol
                            double speed = 0.6;
                            
                            if (forward) {
                                xVel -= Math.sin(Math.toRadians(yaw)) * speed;
                                zVel += Math.cos(Math.toRadians(yaw)) * speed;
                            }
                            if (backward) {
                                xVel += Math.sin(Math.toRadians(yaw)) * speed * 0.5; // Plus lent en arrière
                                zVel -= Math.cos(Math.toRadians(yaw)) * speed * 0.5;
                            }
                            if (left) {
                                xVel -= Math.sin(Math.toRadians(yaw - 90)) * speed * 0.7;
                                zVel += Math.cos(Math.toRadians(yaw - 90)) * speed * 0.7;
                            }
                            if (right) {
                                xVel -= Math.sin(Math.toRadians(yaw + 90)) * speed * 0.7;
                                zVel += Math.cos(Math.toRadians(yaw + 90)) * speed * 0.7;
                            }

                            pet.setVelocity(pet.getVelocity().setX(xVel).setZ(zVel));

                            // Gérer le saut
                            if (jump) {
                                pet.setVelocity(pet.getVelocity().setY(0.7));
                            }
                        } else {
                            // En l'air - contrôle réduit mais existant (comme vanilla)
                            Vector currentVel = pet.getVelocity();
                            double airControl = 0.05; // Facteur de contrôle en l'air (vanilla-like)
                            
                            if (forward) {
                                xVel = currentVel.getX() - Math.sin(Math.toRadians(yaw)) * airControl;
                                zVel = currentVel.getZ() + Math.cos(Math.toRadians(yaw)) * airControl;
                            } else if (backward) {
                                xVel = currentVel.getX() + Math.sin(Math.toRadians(yaw)) * airControl * 0.5;
                                zVel = currentVel.getZ() - Math.cos(Math.toRadians(yaw)) * airControl * 0.5;
                            } else {
                                xVel = currentVel.getX();
                                zVel = currentVel.getZ();
                            }
                            
                            // Contrôle latéral en l'air (plus faible)
                            if (left) {
                                xVel -= Math.sin(Math.toRadians(yaw - 90)) * airControl * 0.3;
                                zVel += Math.cos(Math.toRadians(yaw - 90)) * airControl * 0.3;
                            }
                            if (right) {
                                xVel -= Math.sin(Math.toRadians(yaw + 90)) * airControl * 0.3;
                                zVel += Math.cos(Math.toRadians(yaw + 90)) * airControl * 0.3;
                            }
                            
                            // Appliquer la friction de l'air (vanilla)
                            xVel *= 0.98;
                            zVel *= 0.98;
                            
                            pet.setVelocity(new Vector(xVel, currentVel.getY(), zVel));
                        }
                    });
                }
            }
        }
    }

    @EventHandler
    public void onPetInteract(PlayerInteractEntityEvent event) {
        Player player = event.getPlayer();
        Entity entity = event.getRightClicked();

        // Check if the entity is a pet
        if (!entity.hasMetadata("PRACTICE_PET")) {
            return;
        }

        event.setCancelled(true);
        EnginePracticeProfile profile = profileHandler.getProfile(player.getUniqueId());
        if (profile == null || profile.getSpawnedEntity() == null) {
            return;
        }

        if (!entity.equals(profile.getSpawnedEntity())) {
            return;
        }

        if (profile.getSpawnedPet() != null && profile.getSpawnedPet().isRideable()) {
            entity.setPassenger(player);
        }
    }

    @EventHandler
    public void onBreak2(BlockBreakEvent event) {
        Player player = event.getPlayer();
        EnginePracticeProfile profile = profileHandler.getProfile(player.getUniqueId());
        profile.setCancelClicksPerSecond(false);
    }

    @EventHandler
    public void onWorldChange(PlayerChangedWorldEvent event) {
        Player player = event.getPlayer();
        EnginePracticeProfile profile = profileHandler.getProfile(player.getUniqueId());
        profile.setCancelClicksPerSecond(false);
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onLogin(AsyncPlayerPreLoginEvent event) {
        try {
            System.out.println("1");
            UUID uniqueId = event.getUniqueId();
            Profile profile = API.getProfileHandler().getProfile(uniqueId);
            String name = profile.getName();

            System.out.println("2");
            if (practiceEngine.getMatchHandler().isEloRecalculation()) {
                event.disallow(AsyncPlayerPreLoginEvent.Result.KICK_OTHER, "ELO Recalc in progress. Please try again later.");
                return;
            }

            System.out.println("3");
            EngineProfileData profileData = (EngineProfileData) profileHandler.loadProfileData(uniqueId);
            EnginePracticeProfile practiceProfile = new EnginePracticeProfile(practiceEngine, uniqueId, name);

            System.out.println("4");

            SharedColor color = API.getProfileHandler().getColor(uniqueId);
            practiceProfile.setNameColor(color);
            System.out.println("5");

            if (profileData == null) {
                profileData = new EngineProfileData(practiceEngine, uniqueId, name);
                profileHandler.saveProfileData(profileData);
            }
            System.out.println("6");

            if (!profileData.getName().equals(name)) {
                profileData.setName(name);
                profileHandler.saveProfileData(profileData);
                System.out.println("7");
            }

            profileHandler.getOnlineProfilesData().put(uniqueId, profileData);
            profileHandler.getProfiles().put(uniqueId, practiceProfile);
            System.out.println("8");
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        EnginePracticeProfile profile = profileHandler.getProfile(player.getUniqueId());
        ProfileData profileData = profileHandler.getProfileData(player.getUniqueId());

        profileHandler.getProfilesById().put(player.getEntityId(), profile);

        Profile sharedProfile = API.getProfileHandler().getProfile(player.getUniqueId());
        if (!sharedProfile.getRanks().hasPermission(RankWeight.STAFF) && profileData.getSettings().isRankPrefix()) {
            profileData.getSettings().setRankPrefix(true);
            profileHandler.saveProfileData(profileData);
        }

        event.setJoinMessage(null);

        if (profile == null || profileData == null) {
            player.kickPlayer("An internal error occurred while joining the server.");
            return;
        }

        if (!profile.hasLite(player) && profile.getNameColor() != null && profile.getNameColor() != SharedColor.GRAY) {
            profile.setNameColor(SharedColor.GRAY);
            API.getProfileHandler().setColor(player.getUniqueId(), SharedColor.GRAY);
        }

        for (Match match : practiceEngine.getMatchHandler().getMatches()) {
            if (match.getMatchPlayer(player.getUniqueId()) == null) {
                continue;
            }
            OfflinePlayerData offlinePlayerData = match.getMatchPlayer(player.getUniqueId()).getOfflinePlayerData();
            if (offlinePlayerData.getLocation() == null || offlinePlayerData.getInventory() == null || offlinePlayerData.getZombie() == null) {
                continue;
            }

            BukkitAPI.getPlayerHandler().getPlayer(player).clearInventory();

            Zombie zombie = offlinePlayerData.getZombie();
            player.teleport(zombie.getLocation());
            player.getInventory().setContents(offlinePlayerData.getInventory());
            player.getInventory().setArmorContents(offlinePlayerData.getArmor());
            player.addPotionEffects(offlinePlayerData.getPotionEffects());
            player.setFoodLevel(offlinePlayerData.getFoodLevel());
            player.setSaturation(offlinePlayerData.getSaturation());
            player.setFireTicks(zombie.getFireTicks());
            ((CraftPlayer) player).getHandle().setAbsorptionHearts(offlinePlayerData.getAbsorptionHearts());
            player.setMaxHealth(offlinePlayerData.getMaxHealth());
            player.setHealth(zombie.getHealth());

            profile.setMatch(match);

            offlinePlayerData.getZombie().remove();

            Knockback<?, ?, ?, ?> knockback;
            EngineKit engineKit = (EngineKit) match.getKit();
            if (engineKit.getKnockbackProfile() == null) {
                knockback = KnockbackHandler.INSTANCE.getKnockbackProfile("vanilla");
            } else {
                knockback = KnockbackHandler.INSTANCE.getKnockbackProfile(engineKit.getKnockbackProfile());
            }
            player.setKnockback(knockback);

            if (!match.isStarted() && match.getKit().isStartSit()) {
                SitUtil.sit(player, true);
            }

            for (PracticeProfile spectator : match.getSpectators()) {
                Player target = spectator.getPlayer();
                if (target == null) {
                    continue;
                }
                player.hidePlayer(target);
            }

            Bukkit.getScheduler().runTaskLater(practiceEngine.getPlugin(), () -> {
                for (MatchPlayer matchPlayer : match.getMatchPlayers()) {
                    Player target = matchPlayer.getPlayer();
                    if (target == null) {
                        continue;
                    }
                    target.hidePlayer(player);
                    target.showPlayer(player);
                }

                for (PracticeProfile spectator : match.getSpectators()) {
                    Player target = spectator.getPlayer();
                    if (target == null) {
                        continue;
                    }
                    target.hidePlayer(player);
                    target.showPlayer(player);
                }
            }, 5);
            return;
        }
        profile.refreshInventory();
        profile.teleportToSpawn();

        PracticeSeason currentSeason = practiceEngine.getSeasonHandler().getCurrentSeason();
        String seasonStart = formatDate(player, currentSeason.getStartDate());
        String seasonEnd = formatDate(player, currentSeason.getEndDate());

        player.sendMessage(CC.translate(player, "season_message", practiceEngine.getSeasonHandler().getCurrentSeason().getName(), seasonStart, seasonEnd));
    }

    public static String formatDate(Player player, long dateInMillis) {
        if (dateInMillis == 0) {
            return "";
        }

        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
        Locale locale = profile.getLang() == TranslationLang.FR ? Locale.FRANCE : profile.getLang() == TranslationLang.EN ? Locale.ENGLISH : Locale.GERMAN;
        SimpleDateFormat formatter = new SimpleDateFormat("d MMMM yyyy", locale);
        Date date = new Date(dateInMillis);
        return formatter.format(date);
    }

    @EventHandler
    public void onTrack(PlayerTrackerUpdateEvent event) {
        Player player = event.getPlayer();

        if (event.isTracked()) {
            PracticeProfile practiceProfile = profileHandler.getProfile(player);

            ProfileData profileData = profileHandler.getProfileData(player.getUniqueId());
            if (practiceProfile.isInLobby() && !profileData.getSettings().isLobbyVisibility()) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();

        event.setQuitMessage(null);

        EnginePracticeProfile practiceProfile = profileHandler.getProfile(player.getUniqueId());
        practiceProfile.clearQueues();
        if (practiceProfile.getParty() != null) {
            Party party = practiceProfile.getParty();
            PartyMember partyMember = party.getPartyMember(player.getUniqueId());
            if (partyMember.isLeader()) {
                party.disband();
            } else {
                party.removePlayer(partyMember);
                party.sendTranslatedMessage(CC.AKIRA_PREFIX, "party_player_left", "§c{0} §fa quitté la party.", player.getName());
            }
        }

        if (practiceProfile.getSpawnedEntity() != null) {
            practiceProfile.getSpawnedEntity().remove();
        }

        for (PracticeProfile onlineProfile : profileHandler.getOnlineProfiles()) {
            EnginePracticeProfile enginePracticeProfile = (EnginePracticeProfile) onlineProfile;
            if (enginePracticeProfile.getFollowingPlayer() != null && enginePracticeProfile.getFollowingPlayer().equals(practiceProfile)) {
                enginePracticeProfile.setFollowingPlayer(null);
                player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "unfollowed_player", practiceProfile.getName()));
            }
        }

        profileHandler.saveProfileData(profileHandler.getProfileData(player.getUniqueId()));
        profileHandler.savePersistentProfileData(profileHandler.getProfileData(player.getUniqueId()));
        profileHandler.getOnlineProfilesData().remove(player.getUniqueId());
        profileHandler.getProfilesById().remove(player.getEntityId());
        profileHandler.getProfiles().remove(player.getUniqueId());
    }

    @EventHandler
    public void onPetDamage(EntityDamageEvent event) {
        if (event.getEntity().hasMetadata("PRACTICE_PET")) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractAtEntityEvent event) {
        Player player = event.getPlayer();
        if (event.getRightClicked().hasMetadata("PRACTICE_PET")) {
            event.setCancelled(true);

            EnginePracticeProfile profile = profileHandler.getProfile(player.getUniqueId());
            if (profile.getSpawnedEntity() == event.getRightClicked() && profile.getSpawnedPet() != null && profile.getSpawnedPet().isRideable()) {
                event.getRightClicked().setPassenger(player);
            }
        }
    }

    @EventHandler
    public void onDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        EnginePracticeProfile profile = profileHandler.getProfile(player.getUniqueId());
        if (profile == null || !profile.isPlaying()) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onDamageByEntity(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player player)) {
            return;
        }

        EnginePracticeProfile profile = profileHandler.getProfile(player.getUniqueId());
        if (profile == null || !profile.isPlaying()) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onDrop(PlayerDropItemEvent event) {
        Player player = event.getPlayer();
        EnginePracticeProfile profile = profileHandler.getProfile(player.getUniqueId());
        if (profile == null || !profile.isPlaying()) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onPickup(PlayerPickupItemEvent event) {
        Player player = event.getPlayer();
        EnginePracticeProfile profile = profileHandler.getProfile(player.getUniqueId());

        if (event.getItem().hasMetadata(Metadata.NO_PICKUP) || profile == null || !profile.isPlaying()) {
            event.setCancelled(true);
        }
    }

    @Subscribe
    public void onPunishmentAdd(PunishmentAddEvent event) {
        Punishment punishment = event.getPunishment();
        if (punishment.getServerType() == BukkitServerType.PRACTICE) {
            List<String> validNames = List.of("Cheat", "Elo Boosting");
            boolean match = validNames.stream().anyMatch(s -> StringUtils.containsIgnoreCase(punishment.getReason(), s));
            if (match) {
                profileHandler.loadProfileData(punishment.getPlayer(), profileData -> {
                    EngineProfileData engineProfileData = (EngineProfileData) profileData;
                    engineProfileData.setStatsReset(true);
                    profileHandler.saveProfileData(engineProfileData);
                });
            }
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        EnginePracticeProfile profile = profileHandler.getProfile(player.getUniqueId());
        if ((event.getAction() == Action.PHYSICAL || event.getItem() == null) && profile != null && !profile.isPlaying()) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onFoodLevelChange(FoodLevelChangeEvent event) {
        Player player = (Player) event.getEntity();
        EnginePracticeProfile profile = profileHandler.getProfile(player.getUniqueId());
        if (profile == null || !profile.isPlaying()) {
            event.setCancelled(true);
            player.setFoodLevel(20);
        } else if (profile.isPlaying()) {
            if (profile.getMatch().getKit().isNoHunger()) {
                event.setCancelled(true);
                player.setFoodLevel(20);
            }
        }
    }

    @EventHandler
    public void onBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        EnginePracticeProfile profile = profileHandler.getProfile(player.getUniqueId());
        if (profile == null || !profile.isPlaying()) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        EnginePracticeProfile profile = profileHandler.getProfile(player.getUniqueId());
        if (profile != null && profile.isInLobby()) {
            if (event.getTo().getBlockY() <= 0 && event.getFrom().distance(practiceEngine.getServerHandler().getSpawnLocation()) < 500) {
                profile.teleportToSpawn();
            }

            if (player.getLocation().distance(practiceEngine.getServerHandler().getSpawnLocation()) < 500) {
                if (profile.hasLite(player) && player.isOnGround() && !player.getAllowFlight() && System.currentTimeMillis() - profile.getLastFlightEnabled() > 500) {
                    profile.setLastFlightEnabled(System.currentTimeMillis());
                    player.setAllowFlight(true);
                }
            }
        }

        Location oldLocation = event.getFrom();
        Location newLocation = event.getTo();

        if (profile != null && oldLocation.distance(practiceEngine.getServerHandler().getSpawnLocation()) < 500
                && newLocation.distance(practiceEngine.getServerHandler().getSpawnLocation()) >= 500) {
            if (profile.isInLobby()) {
                profile.teleportToSpawn();
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onAsyncPlayerTalkedLowest(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();
        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
        if (profile == null) {
            return;
        }

        Rank rank = profile.getDisplayRank();
        ChatColor chatColor = rank.getWeight() <= 0 ? ChatColor.GRAY : ChatColor.WHITE;

        PracticeProfile practiceProfile = profileHandler.getProfile(player);
        Match match = practiceProfile.getMatch();

        ProfileData profileData = practiceEngine.getProfileHandler().getProfileData(player.getUniqueId());
        boolean prefixDisabled = !profileData.getSettings().isRankPrefix();

        event.setCancelled(true);
        String rankColor = profile.getDisplayRank().getName().substring(0, 2);
        TextComponent prefix = new TextComponent((profile.getDisplayRank().isSpaceAfterPrefix() && !prefixDisabled ? rankColor + "[" + rank.getName() + "] " : ""));
        TextComponent matchComponent = new TextComponent("§a[Match] ");

        TextComponent name = new TextComponent(player.getName());
        name.setColor(ChatColor.getByChar(practiceProfile.getNameColor().getCode()).asBungee());

        TextComponent arrow = new TextComponent(" §8§l» ");

        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            TextComponent message = new TextComponent(event.getMessage());
            message.setColor(chatColor.asBungee());

            if (message.getText().startsWith(onlinePlayer.getName()) || message.getText().contains(onlinePlayer.getName() + " ")
                    || message.getText().endsWith(" " + onlinePlayer.getName())) {
                message.setText(message.getText().replace(onlinePlayer.getName(), "§b@" + onlinePlayer.getName() + chatColor));
                onlinePlayer.playSound(onlinePlayer.getLocation(), Sound.NOTE_PLING, 1.0F, 1.0F);
            }

            PracticeProfile onlinePracticeProfile = profileHandler.getProfile(onlinePlayer);
            Match onlinePlayerMatch = onlinePracticeProfile.getMatch();
            if (match != null && onlinePlayerMatch == match) {
                onlinePlayer.spigot().sendMessage(matchComponent, prefix, name, arrow, message);
            } else {
                onlinePlayer.spigot().sendMessage(prefix, name, arrow, message);
            }
        }
    }

    @EventHandler
    public void onLanguage(PlayerLanguageEvent event) {
        Player player = event.getPlayer();
        EnginePracticeProfile profile = profileHandler.getProfile(player.getUniqueId());
        if (profile == null) {
            return;
        }

        if (profile.isInLobby()) {
            profile.refreshInventory();
        }
    }

    @EventHandler
    public void onFreeze(PlayerFreezeEvent event) {
        Player player = event.getPlayer();
        EnginePracticeProfile profile = profileHandler.getProfile(player.getUniqueId());
        if (!profile.isInLobby()) {
            event.setCancelled(true);
            return;
        }

        profile.clearQueues();
        if (profile.getParty() != null) {
            profile.getParty().disband();
        }
        player.closeInventory();
    }
}
