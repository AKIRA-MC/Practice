package fr.akiramc.practice.match.listener;

import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.match.EngineMatch;
import fr.akiramc.practice.match.EngineMatchHandler;
import fr.akiramc.practice.match.Match;
import fr.akiramc.practice.match.MatchPlayer;
import fr.akiramc.practice.match.offline.OfflinePlayerData;
import fr.akiramc.practice.profile.EnginePracticeProfile;
import fr.akiramc.practice.profile.PracticeProfile;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.Zombie;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.ArrayList;

@RequiredArgsConstructor
public class MatchListener implements Listener {
    private final PracticeEngine practiceEngine;
    private final EngineMatchHandler matchHandler;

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
            offlinePlayerData.setLogoutTime(System.currentTimeMillis());

            Zombie zombie = (Zombie) player.getWorld().spawnEntity(player.getLocation(), EntityType.ZOMBIE);
            zombie.setBaby(false);
            zombie.setCustomName("§4✗ §c" + player.getName());
            zombie.setCustomNameVisible(true);
            zombie.setCanPickupItems(false);
            zombie.setRemoveWhenFarAway(false);
            zombie.setMaxHealth(player.getMaxHealth());
            zombie.setHealth(player.getHealth());
            zombie.getEquipment().setArmorContents(player.getInventory().getArmorContents());
            zombie.getEquipment().setItemInHand(player.getInventory().getItemInHand());
            zombie.getEquipment().setArmorContents(player.getInventory().getArmorContents());

            offlinePlayerData.setZombie(zombie);
        }
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());

        if (practiceProfile.getMatch() != null) {
            Match match = practiceProfile.getMatch();
            MatchPlayer matchPlayer = match.getMatchPlayer(player.getUniqueId());

            event.setKeepInventory(true);
            event.setKeepLevel(true);
            event.setDeathMessage(null);

            matchPlayer.handleDeath(player, player.getKiller());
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
