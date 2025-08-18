package fr.akiramc.practice.profile.cosmetics.entity;

import net.minecraft.server.v1_8_R3.*;

public class CustomIronGolem extends EntityIronGolem {
    
    private CustomPetController controller;
    
    public CustomIronGolem(World world) {
        super(world);
        this.controller = new CustomPetController(this);
        this.persistent = true;
        this.fireProof = true;
        this.setPlayerCreated(true);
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
    
    @Override
    public boolean a(EntityHuman entityhuman) {
        return false; // Prevent giving roses
    }
    
    public CustomPetController getController() {
        return controller;
    }
}