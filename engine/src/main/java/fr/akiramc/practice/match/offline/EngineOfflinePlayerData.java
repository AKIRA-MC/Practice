package fr.akiramc.practice.match.offline;

import lombok.Getter;
import lombok.Setter;
import org.bukkit.Location;
import org.bukkit.entity.Zombie;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;

import java.util.List;

@Getter
@Setter
public class EngineOfflinePlayerData implements OfflinePlayerData {
    private ItemStack[] inventory;
    private ItemStack[] armor;
    private double health;
    private int foodLevel;
    private float saturation;
    private List<PotionEffect> potionEffects;
    private Location location;
    private long logoutTime;
    private float absorptionHearts;
    private double maxHealth;
    private float fireTicks;
    private Zombie zombie;

    @Override
    public void reset() {
        this.inventory = null;
        this.armor = null;
        this.health = 0;
        this.foodLevel = 0;
        this.saturation = 0;
        this.potionEffects = null;
        this.location = null;
        this.logoutTime = 0;
        this.absorptionHearts = 0;
        this.maxHealth = 0;
        this.fireTicks = 0;
        this.zombie = null;
    }
}
