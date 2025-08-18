package fr.akiramc.practice.profile.cosmetics.entity;

import net.minecraft.server.v1_8_R3.*;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.craftbukkit.v1_8_R3.util.UnsafeList;

import java.lang.reflect.Field;

public class CustomPetController {
    
    private final EntityInsentient entity;
    private Player owner;
    private String displayName;
    private PathfinderGoalFollowOwner followGoal;
    
    public CustomPetController(EntityInsentient entity) {
        this.entity = entity;
        clearAI();
        setupPetAI();
        entity.persistent = true;
    }
    
    public void setOwner(Player owner, String displayName) {
        this.owner = owner;
        this.displayName = displayName;
        entity.setCustomName(displayName);
        entity.setCustomNameVisible(true);
        
        if (followGoal != null) {
            followGoal.setOwner(owner);
            System.out.println("[CustomPetController] Owner set for " + entity.getClass().getSimpleName() + " - Owner: " + owner.getName());
        } else {
            System.err.println("[CustomPetController] followGoal is null for " + entity.getClass().getSimpleName());
        }
    }
    
    private void clearAI() {
        try {
            // Clear pathfinder goals - using UnsafeList instead of Set
            Field bField = PathfinderGoalSelector.class.getDeclaredField("b");
            Field cField = PathfinderGoalSelector.class.getDeclaredField("c");
            bField.setAccessible(true);
            cField.setAccessible(true);
            
            UnsafeList<?> goalB = (UnsafeList<?>) bField.get(entity.goalSelector);
            UnsafeList<?> goalC = (UnsafeList<?>) cField.get(entity.goalSelector);
            goalB.clear();
            goalC.clear();
            
            UnsafeList<?> targetB = (UnsafeList<?>) bField.get(entity.targetSelector);
            UnsafeList<?> targetC = (UnsafeList<?>) cField.get(entity.targetSelector);
            targetB.clear();
            targetC.clear();
            
            // Clear navigation paths
            entity.getNavigation().n();
            entity.setGoalTarget(null);
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void setupPetAI() {
        // Add basic pathfinder goals for pet behavior
        entity.goalSelector.a(0, new PathfinderGoalFloat(entity));
        
        // Add follow owner goal with 40 blocks max distance
        followGoal = new PathfinderGoalFollowOwner(entity, 1.2D, 3.0F, 40.0F);
        entity.goalSelector.a(1, followGoal);
        
        // Add look at player goal
        entity.goalSelector.a(2, new PathfinderGoalLookAtPlayer(entity, EntityHuman.class, 8.0F));
        entity.goalSelector.a(3, new PathfinderGoalRandomLookaround(entity));
    }
    
    public void tick() {
        if (owner == null || !owner.isOnline()) {
            entity.die();
            return;
        }
    }
    
    public Player getOwner() {
        return owner;
    }
}