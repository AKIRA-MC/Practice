package fr.akiramc.practice.profile.cosmetics.entity;

import net.minecraft.server.v1_8_R3.*;

public class CustomPig extends EntityPig {
    
    private CustomPetController controller;
    
    public CustomPig(World world) {
        super(world);
        this.controller = new CustomPetController(this);
        this.persistent = true;
        this.fireProof = true;
        this.setSaddle(false);
    }
    
    @Override
    protected String z() {
        return null;
    }
    
    @Override
    protected String bo() {
        return null;
    }
    
    @Override
    protected String bp() {
        return null;
    }
    
    @Override
    public boolean damageEntity(DamageSource damagesource, float f) {
        return false;
    }
    
    @Override
    public boolean a(EntityHuman entityhuman) {
        return false; // Prevent riding
    }
    
    public CustomPetController getController() {
        return controller;
    }
}