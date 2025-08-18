package fr.akiramc.practice.profile.cosmetics.entity;

import net.minecraft.server.v1_8_R3.*;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_8_R3.CraftWorld;
import org.bukkit.entity.Player;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;

public abstract class CustomPetEntity extends EntityCreature {
    
    protected Player owner;
    protected String displayName;
    private int followTicks = 0;
    
    public CustomPetEntity(World world) {
        super(world);
        this.persistent = true;
        clearPathfinders();
        setupNoAI();
    }
    
    public void setOwner(Player owner, String displayName) {
        this.owner = owner;
        this.displayName = displayName;
        setCustomName(displayName);
        setCustomNameVisible(true);
    }
    
    private void clearPathfinders() {
        try {
            this.goalSelector.a(0, new PathfinderGoalFloat(this));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void setupNoAI() {
        this.noclip = false;
        this.fireProof = true;
    }
    
    @Override
    public void g(float sideMot, float forMot) {
        // Disable vanilla movement
    }
    
    @Override
    public void m() {
        super.m();
        
        if (owner == null || !owner.isOnline()) {
            this.die();
            return;
        }
        
        followTicks++;
        if (followTicks % 2 == 0) { 
            followOwner();
        }
    }
    
    private void followOwner() {
        if (owner == null) return;
        
        Location ownerLoc = owner.getLocation();
        Location petLoc = this.getBukkitEntity().getLocation();
        double distance = petLoc.distance(ownerLoc);
        
        if (distance > 50) {
            teleportToOwner();
            return;
        }
        
        if (distance > 3) {
            double speed = 0.3;
            
            double dx = ownerLoc.getX() - petLoc.getX();
            double dy = ownerLoc.getY() - petLoc.getY();
            double dz = ownerLoc.getZ() - petLoc.getZ();
            
            double horizontalDistance = Math.sqrt(dx * dx + dz * dz);
            
            if (horizontalDistance > 0) {
                dx /= horizontalDistance;
                dz /= horizontalDistance;
                
                dx *= speed;
                dz *= speed;
                
                this.motX = dx;
                this.motZ = dz;
                
                if (Math.abs(dy) > 0.5) {
                    this.motY = dy > 0 ? 0.2 : -0.2;
                } else {
                    this.motY = 0;
                }
                
                float yaw = (float) (Math.atan2(-dx, dz) * 180.0 / Math.PI);
                this.yaw = yaw;
                this.lastYaw = yaw;
                this.aK = yaw;
            }
        } else {
            this.motX = 0;
            this.motZ = 0;
            this.motY = 0;
        }
        
        this.move(this.motX, this.motY, this.motZ);
    }
    
    private void teleportToOwner() {
        Location ownerLoc = owner.getLocation();
        Location teleportLoc = ownerLoc.clone().add(
            Math.random() * 2 - 1,
            0,
            Math.random() * 2 - 1
        );
        this.setPosition(teleportLoc.getX(), teleportLoc.getY(), teleportLoc.getZ());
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
    public void collide(Entity entity) {
        // Disable collision
    }
    
    @Override
    public boolean d(NBTTagCompound nbttagcompound) {
        return false; // Don't save
    }
    
    @Override
    public void a(NBTTagCompound nbttagcompound) {
        // Don't load
    }
    
    public void spawn(Location location) {
        this.setPosition(location.getX(), location.getY(), location.getZ());
        ((CraftWorld) location.getWorld()).getHandle().addEntity(this);
    }
}