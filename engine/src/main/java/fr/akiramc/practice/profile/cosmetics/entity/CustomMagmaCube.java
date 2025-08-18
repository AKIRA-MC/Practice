package fr.akiramc.practice.profile.cosmetics.entity;

import net.minecraft.server.v1_8_R3.*;
import org.bukkit.Location;
import org.bukkit.entity.Player;

public class CustomMagmaCube extends EntityMagmaCube {
    
    private Player owner;
    private String displayName;
    private int jumpCooldown = 0;
    
    public CustomMagmaCube(World world) {
        super(world);
        System.out.println("[CustomMagmaCube] Creating CustomMagmaCube entity");
        this.setSize(2);
        this.persistent = true;
        this.fireProof = true;
        System.out.println("[CustomMagmaCube] CustomMagmaCube created successfully");
    }
    
    public void setOwner(Player owner, String displayName) {
        this.owner = owner;
        this.displayName = displayName;
        this.setCustomName(displayName);
        this.setCustomNameVisible(true);
        System.out.println("[CustomMagmaCube] Owner set: " + owner.getName());
    }
    
    @Override
    public void m() {
        // Call super to handle basic entity updates
        super.m();
        
        if (owner == null || !owner.isOnline()) {
            this.die();
            return;
        }
        
        // Custom follow logic with jumping
        Location ownerLoc = owner.getLocation();
        Location myLoc = this.getBukkitEntity().getLocation();
        double distance = myLoc.distance(ownerLoc);
        
        // Don't move if close enough
        if (distance < 3) {
            return;
        }
        
        // Jump towards owner when on ground
        if (this.onGround && --this.jumpCooldown <= 0) {
            this.jumpCooldown = 5 + this.random.nextInt(10); // Faster jump delay (0.25-0.75 seconds)
            
            // Calculate direction to owner
            double dx = ownerLoc.getX() - this.locX;
            double dz = ownerLoc.getZ() - this.locZ;
            
            double horizontalDistance = Math.sqrt(dx * dx + dz * dz);
            if (horizontalDistance > 0 && horizontalDistance < 40) { // Only jump if within reasonable distance
                // Normalize and apply jump velocity - INCREASED SPEED
                double jumpStrength = Math.min(horizontalDistance * 0.3, 1.2); // Doubled the strength
                
                this.motX = (dx / horizontalDistance) * jumpStrength;
                this.motZ = (dz / horizontalDistance) * jumpStrength;
                this.motY = 0.5; // Higher jump for more distance
                
                // Update yaw to face owner
                float yaw = (float) (Math.atan2(-dx, dz) * 180.0 / Math.PI);
                this.yaw = yaw;
                this.aK = yaw;
                
                // Trigger jump animation
                this.getControllerJump().a();
                
                System.out.println("[CustomMagmaCube] Jumping towards owner (distance: " + distance + ")");
            }
        }
    }
    
    @Override
    protected String z() {
        return null; // No ambient sound
    }
    
    @Override
    protected String bo() {
        return null; // No hurt sound
    }
    
    @Override
    protected String bp() {
        return null; // No death sound
    }
    
    @Override
    public void makeSound(String s, float f, float f1) {
        // Override to prevent all sounds
    }
    
    @Override
    public boolean damageEntity(DamageSource damagesource, float f) {
        return false; // Invulnerable
    }
    
    public CustomPetController getController() {
        // Return a dummy controller for compatibility
        return new CustomPetController(this) {
            @Override
            public void setOwner(Player owner, String displayName) {
                CustomMagmaCube.this.setOwner(owner, displayName);
            }
        };
    }
}