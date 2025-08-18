package fr.akiramc.practice.profile.cosmetics.entity;

import net.minecraft.server.v1_8_R3.*;

public class CustomOcelot extends EntityOcelot {
    
    private CustomPetController controller;
    
    public CustomOcelot(World world) {
        super(world);
        this.controller = new CustomPetController(this);
        this.persistent = true;
        this.fireProof = true;
        this.setTamed(true);
        this.setSitting(false);
        this.setCatType(1);
    }
    
    @Override
    public void setSitting(boolean sitting) {
        // Always force to not sitting
        super.setSitting(false);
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