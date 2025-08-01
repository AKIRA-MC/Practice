package fr.akiramc.practice.profile.listener;

import com.github.retrooper.packetevents.event.PacketListenerAbstract;
import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.protocol.player.DiggingAction;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerBlockPlacement;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerDigging;
import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.event.PlayerFreezeEvent;
import fr.akiramc.bukkit.event.PlayerLanguageEvent;
import fr.akiramc.bukkit.util.SitUtil;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.particle.ParticleEffect;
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
import fr.akiramc.shared.i18n.TranslationLang;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.practice.PracticeSeason;
import fr.akiramc.shared.rank.Rank;
import fr.akiramc.shared.rank.RankWeight;
import fr.akiramc.shared.util.chat.SharedColor;
import fr.akiramc.spigot.AkiraSpigot;
import fr.akiramc.spigot.api.event.player.PlayerTrackerUpdateEvent;
import fr.akiramc.spigot.knockback.Knockback;
import lombok.RequiredArgsConstructor;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.bukkit.entity.Zombie;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.player.*;
import org.bukkit.util.Vector;

import java.text.SimpleDateFormat;
import java.util.Date;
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
                ParticleEffect.SMOKE_NORMAL.display(0.3f, 0.3f, 0.3f, 0, 20, player.getLocation(), 100);
                ParticleEffect.FLAME.display(0.3f, 0.3f, 0.3f, 0, 7, player.getLocation(), 100);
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
        UUID uniqueId = event.getUniqueId();
        Profile profile = API.getProfileHandler().getProfile(uniqueId);
        String name = profile.getName();

        if (practiceEngine.getMatchHandler().isEloRecalculation()) {
            event.disallow(AsyncPlayerPreLoginEvent.Result.KICK_OTHER, "ELO Recalc in progress. Please try again later.");
            return;
        }

        EngineProfileData profileData = (EngineProfileData) profileHandler.loadProfileData(uniqueId);
        EnginePracticeProfile practiceProfile = new EnginePracticeProfile(practiceEngine, uniqueId, name);

        SharedColor color = API.getProfileHandler().getColor(uniqueId);
        practiceProfile.setNameColor(color);

        if (profileData == null) {
            profileData = new EngineProfileData(practiceEngine, uniqueId, name);
            profileHandler.saveProfileData(profileData);
        }

        if (!profileData.getName().equals(name)) {
            profileData.setName(name);
            profileHandler.saveProfileData(profileData);
        }

        profileHandler.getOnlineProfilesData().put(uniqueId, profileData);
        profileHandler.getProfiles().put(uniqueId, practiceProfile);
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
                knockback = AkiraSpigot.getInstance().getKnockbackHandler().getKnockbackProfile("vanilla");
            } else {
                knockback = AkiraSpigot.getInstance().getKnockbackHandler().getKnockbackProfile(engineKit.getKnockbackProfile());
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

        player.sendMessage("§8§m--------------------------------------§1§2§3§4");

        PracticeSeason currentSeason = practiceEngine.getSeasonHandler().getCurrentSeason();
        String seasonStart = formatDate(player, currentSeason.getStartDate());
        String seasonEnd = formatDate(player, currentSeason.getEndDate());

        player.sendMessage(" §f" + CC.translate(player, "season") + "§8: §6" + practiceEngine.getSeasonHandler().getCurrentSeason().getName());
        player.sendMessage(CC.translate(player, "welcome_season_start", seasonStart));
        player.sendMessage(CC.translate(player, "welcome_season_end", seasonEnd));
        player.sendMessage("§8§m--------------------------------------§1§2§3§5");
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

        PracticeProfile practiceProfile = profileHandler.getProfile(player.getUniqueId());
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
    public void onPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        EnginePracticeProfile profile = profileHandler.getProfile(player.getUniqueId());
        if (profile == null || !profile.isPlaying()) {
            event.setCancelled(true);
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
            if (event.getTo().getBlockY() <= 0) {
                profile.teleportToSpawn();
            }

            if (player.getLocation().distance(practiceEngine.getServerHandler().getSpawnLocation()) < 500) {
                if (profile.hasLite(player) && player.isOnGround() && !player.getAllowFlight() && System.currentTimeMillis() - profile.getLastFlightEnabled() > 500) {
                    profile.setLastFlightEnabled(System.currentTimeMillis());
                    player.setAllowFlight(true);
                }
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
        String rankColor = profile.getDisplayRank().getPrefix().substring(0, 2);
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
