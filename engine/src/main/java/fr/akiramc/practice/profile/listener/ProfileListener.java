package fr.akiramc.practice.profile.listener;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.practice.Practice;
import fr.akiramc.practice.match.Match;
import fr.akiramc.practice.match.MatchPlayer;
import fr.akiramc.practice.match.offline.OfflinePlayerData;
import fr.akiramc.practice.profile.EnginePracticeProfile;
import fr.akiramc.practice.profile.EngineProfileHandler;
import fr.akiramc.practice.profile.data.EngineProfileData;
import fr.akiramc.practice.profile.data.ProfileData;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.*;

import java.util.UUID;

@RequiredArgsConstructor
public class ProfileListener implements Listener {
    private final EngineProfileHandler profileHandler;

    @EventHandler
    public void onLogin(AsyncPlayerPreLoginEvent event) {
        UUID uniqueId = event.getUniqueId();
        String name = event.getName();

        EngineProfileData profileData = (EngineProfileData) profileHandler.loadProfileData(uniqueId);
        EnginePracticeProfile profile = new EnginePracticeProfile(profileData, uniqueId, name);

        if (profileData == null) {
            profileData = new EngineProfileData(uniqueId, name);
            profileHandler.saveProfileData(profileData);
        }

        profileHandler.getOnlineProfilesData().put(uniqueId, profileData);
        profileHandler.getProfiles().put(uniqueId, profile);
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        EnginePracticeProfile profile = profileHandler.getProfile(player.getUniqueId());
        ProfileData profileData = profileHandler.getProfileData(player.getUniqueId());

        event.setJoinMessage(null);

        if (profile == null || profileData == null) {
            player.kickPlayer("Une erreur est survenue lors de la récupération de votre profil.");
            return;
        }

        for (Match match : Practice.getMatchHandler().getMatches()) {
            if (match.getMatchPlayer(player.getUniqueId()) == null) {
                continue;
            }
            OfflinePlayerData offlinePlayerData = match.getMatchPlayer(player.getUniqueId()).getOfflinePlayerData();
            if (offlinePlayerData.getLocation() == null || offlinePlayerData.getInventory() == null || offlinePlayerData.getZombie() == null) {
                continue;
            }

            BukkitAPI.getPlayerHandler().getPlayer(player).clearInventory();

            player.teleport(offlinePlayerData.getLocation());
            player.getInventory().setContents(offlinePlayerData.getInventory());
            player.getInventory().setArmorContents(offlinePlayerData.getArmor());
            player.addPotionEffects(offlinePlayerData.getPotionEffects());
            player.setFoodLevel(offlinePlayerData.getFoodLevel());
            player.setHealth(offlinePlayerData.getZombie().getHealth());
            player.setSaturation(offlinePlayerData.getSaturation());
            player.setFireTicks(0);

            profile.setMatch(match);

            offlinePlayerData.getZombie().remove();

            Bukkit.getScheduler().runTaskLater(Practice.getPlugin(), () -> {
                for (MatchPlayer matchPlayer : match.getMatchPlayers()) {
                    Player target = matchPlayer.getPlayer();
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
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();

        event.setQuitMessage(null);

        profileHandler.getProfiles().remove(player.getUniqueId());
        profileHandler.savePersistentProfileData(profileHandler.getProfileData(player.getUniqueId()));
        profileHandler.getOnlineProfilesData().remove(player.getUniqueId());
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
        if (profile == null || !profile.isPlaying()) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        EnginePracticeProfile profile = profileHandler.getProfile(player.getUniqueId());
        if (profile == null || !profile.isPlaying()) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        EnginePracticeProfile profile = profileHandler.getProfile(player.getUniqueId());
        if (profile == null || !profile.isPlaying()) {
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
        } else if (profile.isPlaying()) {
            Match match = profile.getMatch();

            if (!match.getArena().isCanBreakBlocks()) {
                event.setCancelled(true);
            }
        }
    }
}
