package fr.akiramc.practice.profile.task;

import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.profile.EnginePracticeProfile;
import fr.akiramc.practice.profile.cosmetics.BlockTrail;
import fr.akiramc.practice.profile.cosmetics.Pet;
import fr.akiramc.practice.profile.data.EngineProfileData;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.scheduler.BukkitRunnable;

public class CosmeticsTask extends BukkitRunnable {
    private final PracticeEngine practiceEngine;

    public CosmeticsTask(PracticeEngine practiceEngine) {
        this.practiceEngine = practiceEngine;

        this.runTaskTimer(practiceEngine, 0, 3L);
    }

    @Override
    public void run() {
        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            EnginePracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(onlinePlayer);
            EngineProfileData profileData = (EngineProfileData) practiceEngine.getProfileHandler().getProfileData(onlinePlayer.getUniqueId());

            if (practiceProfile == null || profileData == null) {
                continue;
            }

            handlePet(onlinePlayer, practiceProfile, profileData);
            handleBlockTrail(onlinePlayer, practiceProfile, profileData);
        }
    }

    private void handleBlockTrail(Player player, EnginePracticeProfile profile, EngineProfileData profileData) {
        if (profileData.getBlockTrail() == null || !profile.isInLobby()) {
            return;
        }

        if (player.getLocation().distance(practiceEngine.getServerHandler().getSpawnLocation()) >= 500) {
            return;
        }

        BlockTrail blockTrail = profileData.getBlockTrail();
        Block underBlock = player.getLocation().getBlock().getRelative(BlockFace.DOWN);
        if (isValidBlock(underBlock)) {
            underBlock.setMetadata("BLOCK_TRAIL", new FixedMetadataValue(practiceEngine, true));

            Material oldType = underBlock.getType();
            byte oldData = underBlock.getData();

            Material newType = Material.STAINED_GLASS;
            byte newData;

            if (blockTrail == BlockTrail.RAINBOW) {
                int random = (int) (Math.random() * 15);
                newData = (byte) random;
            } else {
                newData = blockTrail.getColor().getData();
            }

            changeBlock(underBlock, newType, newData);
            Bukkit.getScheduler().runTaskLater(practiceEngine, () -> {
                if (underBlock.hasMetadata("BLOCK_TRAIL")) {
                    underBlock.removeMetadata("BLOCK_TRAIL", practiceEngine);
                    changeBlock(underBlock, oldType, oldData);
                }
            }, 30L);
        }
    }

    private void changeBlock(Block block, Material material, byte data) {
        for (Entity nearbyEntity : block.getWorld().getNearbyEntities(block.getLocation(), 40, 40, 40)) {
            if (nearbyEntity instanceof Player player) {
                player.sendBlockChange(block.getLocation(), material, data);
            }
        }
    }

    private boolean isValidBlock(Block block) {
        return block != null && block.getType().isSolid() && !block.hasMetadata("BLOCK_TRAIL") && block.getType().isOccluding();
    }

    private void handlePet(Player player, EnginePracticeProfile profile, EngineProfileData profileData) {
        Pet spawnedPet = profile.getSpawnedPet();
        LivingEntity spawnedEntity = profile.getSpawnedEntity();
        Pet selectedPet = profileData.getPet();
        int distance = (int) player.getLocation().distance(practiceEngine.getServerHandler().getSpawnLocation());
        if (distance >= 500) {
            if (spawnedPet != null) {
                profile.setSpawnedPet(null);
            }
            if (spawnedEntity != null) {
                spawnedEntity.remove();
                profile.setSpawnedEntity(null);
            }
            return;
        }

        if (spawnedPet == selectedPet) {
            // Check if pet is too far and needs teleporting
            if (spawnedEntity != null && spawnedEntity.isValid()) {
                double petDistance = player.getLocation().distance(spawnedEntity.getLocation());
                if (petDistance > 40) {
                    Location teleportLoc = findSafeTeleportLocation(player.getLocation());
                    spawnedEntity.teleport(teleportLoc);
                }
            }
            return;
        }

        if (spawnedEntity != null) {
            spawnedEntity.remove();
            profile.setSpawnedEntity(null);
        }

        if (selectedPet == null) {
            profile.setSpawnedPet(null);
            return;
        }

        LivingEntity entity = selectedPet.spawn(player.getLocation(), profile);
        if (entity == null) {
            profile.setSpawnedPet(null);
            player.playSound(player.getLocation(), Sound.VILLAGER_NO, 1f, 1f);
            return;
        }

        entity.setMetadata("PRACTICE_PET", new FixedMetadataValue(practiceEngine, true));
        profile.setSpawnedPet(selectedPet);
        profile.setSpawnedEntity(entity);
    }

    private Location findSafeTeleportLocation(Location playerLoc) {
        for (int i = 0; i < 10; i++) {
            double angle = Math.random() * Math.PI * 2;
            double distance = 2 + Math.random() * 2; // 2-4 blocks away

            double x = playerLoc.getX() + Math.cos(angle) * distance;
            double z = playerLoc.getZ() + Math.sin(angle) * distance;
            double y = playerLoc.getY();

            Location testLoc = new Location(playerLoc.getWorld(), x, y, z);

            if (testLoc.getBlock().getType().isTransparent()) {
                return testLoc;
            }
        }

        return playerLoc.clone().add(1, 0, 1);
    }
}
