package fr.akiramc.practice.match.listener;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.player.BukkitPlayer;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.match.EngineMatchHandler;
import fr.akiramc.practice.match.Match;
import fr.akiramc.practice.match.MatchPlayer;
import fr.akiramc.practice.match.offline.OfflinePlayerData;
import fr.akiramc.practice.profile.PracticeProfile;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.Zombie;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;

@RequiredArgsConstructor
public class MatchListener implements Listener {
    private final PracticeEngine practiceEngine;
    private final EngineMatchHandler matchHandler;

    @EventHandler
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
            BukkitPlayer bukkitPlayer = BukkitAPI.getPlayerHandler().getPlayer(player);

            matchPlayer.setDead(true);
            matchPlayer.setDeathArmor(player.getInventory().getArmorContents());
            matchPlayer.setDeathInventory(player.getInventory().getContents());
            matchPlayer.setDeathHealth(0);
            match.testEnd();

            if (!match.isFinished()) {
                for (ItemStack content : player.getInventory().getContents()) {
                    if (content.getType() == Material.AIR) {
                        continue;
                    }

                    player.getWorld().dropItemNaturally(player.getLocation(), content);
                }
                for (ItemStack content : player.getInventory().getArmorContents()) {
                    if (content.getType() == Material.AIR) {
                        continue;
                    }

                    player.getWorld().dropItemNaturally(player.getLocation(), content);
                }
            } else {
                
            }

            bukkitPlayer.clearInventory();
            practiceProfile.setMatch(null);
        }
    }
}
