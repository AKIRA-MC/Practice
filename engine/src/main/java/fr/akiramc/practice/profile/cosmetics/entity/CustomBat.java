package fr.akiramc.practice.profile.cosmetics.entity;

import net.minecraft.server.v1_8_R3.*;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.craftbukkit.v1_8_R3.util.UnsafeList;
import java.lang.reflect.Field;

public class CustomBat extends EntityBat {
    
    private Player owner;
    private PathfinderGoalFlyingFollowOwner followGoal;
    
    public CustomBat(World world) {
        super(world);
        this.setAsleep(false);
        this.persistent = true;
        this.fireProof = true;
        clearAI();
        setupBatAI();
    }
    
    private void clearAI() {
        try {
            Field bField = PathfinderGoalSelector.class.getDeclaredField("b");
            Field cField = PathfinderGoalSelector.class.getDeclaredField("c");
            bField.setAccessible(true);
            cField.setAccessible(true);
            
            UnsafeList<?> goalB = (UnsafeList<?>) bField.get(this.goalSelector);
            UnsafeList<?> goalC = (UnsafeList<?>) cField.get(this.goalSelector);
            goalB.clear();
            goalC.clear();
            
            UnsafeList<?> targetB = (UnsafeList<?>) bField.get(this.targetSelector);
            UnsafeList<?> targetC = (UnsafeList<?>) cField.get(this.targetSelector);
            targetB.clear();
            targetC.clear();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void setupBatAI() {
        followGoal = new PathfinderGoalFlyingFollowOwner(this, 0.3);
        this.goalSelector.a(0, followGoal);
    }
    
    public void setOwner(Player owner, String displayName) {
        this.owner = owner;
        this.setCustomName(displayName);
        this.setCustomNameVisible(true);
        if (followGoal != null) {
            followGoal.setOwner(owner);
        }
    }
    
    @Override
    public void m() {
        super.m();
        this.setAsleep(false); // Keep bat flying
        
        if (owner == null || !owner.isOnline()) {
            this.die();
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
    public boolean damageEntity(DamageSource damagesource, float f) {
        return false; // Invulnerable
    }
    
    public CustomPetController getController() {
        // Return a dummy controller for compatibility
        return new CustomPetController(this) {
            @Override
            public void setOwner(Player owner, String displayName) {
                CustomBat.this.setOwner(owner, displayName);
            }
        };
    }
}