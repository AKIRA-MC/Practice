package fr.akiramc.practice.profile.cosmetics.entity;

import net.minecraft.server.v1_8_R3.*;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;

public class PathfinderGoalFlyingFollowOwner extends PathfinderGoal {
    
    private final EntityInsentient entity;
    private Player owner;
    private final double speed;
    private int cooldown;
    
    public PathfinderGoalFlyingFollowOwner(EntityInsentient entity, double speed) {
        this.entity = entity;
        this.speed = speed;
        this.a(1); // Set mutex bits
    }
    
    public void setOwner(Player owner) {
        this.owner = owner;
    }
    
    @Override
    public boolean a() {
        return owner != null && owner.isOnline();
    }
    
    @Override
    public boolean b() {
        return owner != null && owner.isOnline();
    }
    
    @Override
    public void e() {
        if (owner == null || !owner.isOnline()) {
            return;
        }
        
        if (--this.cooldown <= 0) {
            this.cooldown = 3; // Update more frequently for flying
            
            Location ownerLoc = owner.getLocation();
            Location petLoc = entity.getBukkitEntity().getLocation();
            double distance = petLoc.distance(ownerLoc);
            
            // Teleport if too far
            if (distance > 40) {
                teleportToOwner();
                return;
            }
            
            // Follow if not close enough
            if (distance > 3) {
                // Target position is slightly above the player for flying pets
                double targetX = ownerLoc.getX();
                double targetY = ownerLoc.getY() + 2; // 2 blocks above player
                double targetZ = ownerLoc.getZ();
                
                double dx = targetX - entity.locX;
                double dy = targetY - entity.locY;
                double dz = targetZ - entity.locZ;
                
                double horizontalDistance = Math.sqrt(dx * dx + dz * dz);
                
                if (horizontalDistance > 0) {
                    // Normalize and apply speed
                    dx = (dx / horizontalDistance) * speed;
                    dz = (dz / horizontalDistance) * speed;
                    
                    entity.motX = dx;
                    entity.motZ = dz;
                    
                    // Vertical movement
                    if (Math.abs(dy) > 0.5) {
                        entity.motY = dy > 0 ? 0.2 : -0.2;
                    } else {
                        entity.motY = 0;
                    }
                    
                    // Update yaw to face direction of movement
                    float yaw = (float) (Math.atan2(-dx, dz) * 180.0 / Math.PI);
                    entity.yaw = yaw;
                    entity.aK = yaw;
                }
            } else {
                // Stop movement when close
                entity.motX = 0;
                entity.motY = 0;
                entity.motZ = 0;
            }
        }
    }
    
    private void teleportToOwner() {
        Location ownerLoc = owner.getLocation();
        Location teleportLoc = ownerLoc.clone().add(
            Math.random() * 2 - 1,
            2, // 2 blocks above for flying pets
            Math.random() * 2 - 1
        );
        entity.setPosition(teleportLoc.getX(), teleportLoc.getY(), teleportLoc.getZ());
    }
}