package fr.akiramc.practice.match.offline;

import org.bukkit.Location;
import org.bukkit.entity.Zombie;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;

import java.util.List;

public interface OfflinePlayerData {
    ItemStack[] getInventory();

    void setInventory(ItemStack[] inventory);

    ItemStack[] getArmor();

    void setArmor(ItemStack[] armor);

    double getHealth();

    void setHealth(double health);

    int getFoodLevel();

    void setFoodLevel(int foodLevel);

    float getSaturation();

    void setSaturation(float saturation);

    List<PotionEffect> getPotionEffects();

    void setPotionEffects(List<PotionEffect> potionEffects);

    Location getLocation();

    void setLocation(Location location);

    Zombie getZombie();

    void setZombie(Zombie zombie);

    long getLogoutTime();

    void setLogoutTime(long logoutTime);

    float getAbsorptionHearts();

    void setAbsorptionHearts(float absorptionHearts);

    double getMaxHealth();

    void setMaxHealth(double maxHealth);

    float getFireTicks();

    void setFireTicks(float fireTicks);

    void reset();
}
