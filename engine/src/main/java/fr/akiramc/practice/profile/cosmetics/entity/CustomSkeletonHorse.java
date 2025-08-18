package fr.akiramc.practice.profile.cosmetics.entity;

import net.minecraft.server.v1_8_R3.EntityHorse;
import net.minecraft.server.v1_8_R3.World;
import net.minecraft.server.v1_8_R3.GenericAttributes;

public class CustomSkeletonHorse extends EntityHorse {
    
    private final CustomPetController controller;
    
    public CustomSkeletonHorse(World world) {
        super(world);
        // Controller automatically clears AI and sets up pet behavior in its constructor
        this.controller = new CustomPetController(this);
        
        // Set as skeleton horse variant
        this.setType(4); // 4 = Skeleton horse in 1.8
        this.setTame(true);
        this.setAge(0); // Adult horse
        this.persistent = true;
        this.fireProof = true;
        
        // Set horse attributes for skeleton horse
        this.getAttributeInstance(GenericAttributes.maxHealth).setValue(15.0D);
        this.getAttributeInstance(GenericAttributes.MOVEMENT_SPEED).setValue(0.2D);
        this.setHealth(15.0F);
    }
    
    public CustomPetController getController() {
        return controller;
    }
    
    @Override
    protected String z() {
        return null; // No idle sound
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
    public boolean cn() {
        return true; // Always adult
    }
    
    @Override
    public boolean isTame() {
        return true; // Always tame
    }
}