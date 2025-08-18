package fr.akiramc.practice.profile.cosmetics.entity;

import net.minecraft.server.v1_8_R3.*;
import org.bukkit.entity.EntityType;

public class CustomMagmaCubeAlternative extends EntityZombie {
    
    private CustomPetController controller;
    
    public CustomMagmaCubeAlternative(World world) {
        super(world);
        System.out.println("[CustomMagmaCubeAlt] Creating Alternative MagmaCube entity");
        this.controller = new CustomPetController(this);
        this.persistent = true;
        this.fireProof = true;
        this.setBaby(false);
        
        // Make it look like a magma cube by setting the data
        this.setInvisible(false);
        this.setCustomName("§cMagma Cube");
        this.setCustomNameVisible(false);
        
        System.out.println("[CustomMagmaCubeAlt] Alternative MagmaCube created successfully");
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
        return controller;
    }
}