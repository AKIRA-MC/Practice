package fr.akiramc.practice.profile.cosmetics.entity;

import net.minecraft.server.v1_8_R3.*;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;

public class PathfinderGoalSlimeFollowOwner extends PathfinderGoal {
    
    private final EntitySlime slime;
    private Player owner;
    private int jumpCooldown;
    
    public PathfinderGoalSlimeFollowOwner(EntitySlime slime) {
        this.slime = slime;
        this.a(5); // Set mutex bits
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
    public void c() {
        this.jumpCooldown = 0;
    }
    
    @Override
    public void e() {
        if (owner == null || !owner.isOnline()) {
            return;
        }
        
        EntityLiving ownerEntity = ((CraftPlayer) owner).getHandle();
        slime.a(ownerEntity, 10.0F, 10.0F); // Look at owner
        
        Location ownerLoc = owner.getLocation();
        Location slimeLoc = slime.getBukkitEntity().getLocation();
        double distance = slimeLoc.distance(ownerLoc);
        
        // Don't move if close enough
        if (distance < 3) {
            return;
        }
        
        // Only jump when on ground and cooldown is done
        if (slime.onGround && --this.jumpCooldown <= 0) {
            this.jumpCooldown = 10 + slime.bc().nextInt(10); // Random jump delay
            
            // Calculate direction to owner
            double dx = ownerLoc.getX() - slime.locX;
            double dz = ownerLoc.getZ() - slime.locZ;
            
            double horizontalDistance = Math.sqrt(dx * dx + dz * dz);
            if (horizontalDistance > 0) {
                // Normalize and apply jump velocity
                double jumpStrength = Math.min(horizontalDistance * 0.1, 0.4);
                
                slime.motX = (dx / horizontalDistance) * jumpStrength;
                slime.motZ = (dz / horizontalDistance) * jumpStrength;
                slime.motY = 0.42; // Jump height
                
                // Update yaw to face owner
                float yaw = (float) (Math.atan2(-dx, dz) * 180.0 / Math.PI);
                slime.yaw = yaw;
                slime.aK = yaw;
                
                // Play slime jump animation (without sound)
                slime.getControllerJump().a();
            }
        }
    }
}