package fr.akiramc.practice.profile.cosmetics.entity;

import net.minecraft.server.v1_8_R3.Entity;
import net.minecraft.server.v1_8_R3.EntityCaveSpider;
import net.minecraft.server.v1_8_R3.World;

public class CustomCaveSpider extends EntityCaveSpider {
    
    private final CustomPetController controller;
    
    public CustomCaveSpider(World world) {
        super(world);
        // Controller automatically clears AI and sets up pet behavior in its constructor
        this.controller = new CustomPetController(this);
        this.persistent = true;
        this.fireProof = true;
        // Cave spider is smaller than regular spider
        this.setSize(0.7F, 0.5F);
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
    public boolean r(Entity entity) {
        // Override attack to prevent poison effect
        return false;
    }
}