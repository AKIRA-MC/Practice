package fr.akiramc.practice.profile.cosmetics.entity;

import net.minecraft.server.v1_8_R3.*;

public class CustomSpider extends EntitySpider {
    
    private CustomPetController controller;
    
    public CustomSpider(World world) {
        super(world);
        System.out.println("[CustomSpider] Creating CustomSpider entity");
        this.controller = new CustomPetController(this);
        this.persistent = true;
        this.fireProof = true;
        System.out.println("[CustomSpider] CustomSpider created successfully");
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
        return controller;
    }
}