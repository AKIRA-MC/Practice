package fr.akiramc.practice.profile.cosmetics.entity;

import net.minecraft.server.v1_8_R3.*;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;

public class PathfinderGoalFollowOwner extends PathfinderGoal {
    
    private final EntityInsentient entity;
    private Player owner;
    private final double speed;
    private final float maxDistance;
    private final float minDistance;
    private int cooldown;
    
    public PathfinderGoalFollowOwner(EntityInsentient entity, double speed, float minDistance, float maxDistance) {
        this.entity = entity;
        this.speed = speed;
        this.minDistance = minDistance;
        this.maxDistance = maxDistance;
        this.a(1); // Set mutex bits to 1 for movement priority
    }
    
    public void setOwner(Player owner) {
        this.owner = owner;
    }
    
    @Override
    public boolean a() {
        if (owner == null || !owner.isOnline()) {
            return false;
        }
        
        EntityLiving ownerEntity = ((CraftPlayer) owner).getHandle();
        double distance = entity.h(ownerEntity);
        
        return distance > (minDistance * minDistance) && distance < (maxDistance * maxDistance);
    }
    
    @Override
    public boolean b() {
        if (owner == null || !owner.isOnline()) {
            return false;
        }
        
        EntityLiving ownerEntity = ((CraftPlayer) owner).getHandle();
        return !entity.getNavigation().m() && entity.h(ownerEntity) > (minDistance * minDistance);
    }
    
    @Override
    public void c() {
        this.cooldown = 0;
    }
    
    @Override
    public void d() {
        entity.getNavigation().n();
    }
    
    @Override
    public void e() {
        if (owner == null || !owner.isOnline()) {
            return;
        }
        
        entity.getControllerLook().a(((CraftPlayer) owner).getHandle(), 10.0F, (float) entity.bQ());
        
        if (--this.cooldown <= 0) {
            this.cooldown = 10;
            EntityLiving ownerEntity = ((CraftPlayer) owner).getHandle();
            double distance = entity.h(ownerEntity);
            
            // Teleport if distance is more than 40 blocks
            if (distance > (40 * 40)) {
                teleportToOwner();
            } else if (distance > (minDistance * minDistance)) {
                entity.getNavigation().a(ownerEntity, speed);
            }
        }
    }
    
    private void teleportToOwner() {
        Location ownerLoc = owner.getLocation();
        Location teleportLoc = findSafeTeleportLocation(ownerLoc);
        entity.setPosition(teleportLoc.getX(), teleportLoc.getY(), teleportLoc.getZ());
    }
    
    private Location findSafeTeleportLocation(Location playerLoc) {
        // Try to find a safe location around the player
        for (int i = 0; i < 10; i++) {
            double angle = Math.random() * Math.PI * 2;
            double distance = 2 + Math.random() * 2; // 2-4 blocks away
            
            double x = playerLoc.getX() + Math.cos(angle) * distance;
            double z = playerLoc.getZ() + Math.sin(angle) * distance;
            double y = playerLoc.getY();
            
            Location testLoc = new Location(playerLoc.getWorld(), x, y, z);
            
            // Check if location is safe (not in a block)
            if (testLoc.getBlock().getType().isTransparent() && 
                testLoc.clone().add(0, 1, 0).getBlock().getType().isTransparent()) {
                // Find ground level
                while (testLoc.getY() > 0 && testLoc.clone().subtract(0, 1, 0).getBlock().getType().isTransparent()) {
                    testLoc.subtract(0, 1, 0);
                }
                
                // Make sure we're not too far below
                if (Math.abs(testLoc.getY() - playerLoc.getY()) < 5) {
                    return testLoc.add(0, 1, 0); // Add 1 to be above ground
                }
            }
        }
        
        // Fallback to player location if no safe spot found
        return playerLoc.clone().add(1, 0, 1);
    }
}