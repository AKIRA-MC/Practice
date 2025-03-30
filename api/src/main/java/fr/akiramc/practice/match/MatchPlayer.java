package fr.akiramc.practice.match;

import fr.akiramc.practice.match.offline.OfflinePlayerData;
import fr.akiramc.practice.profile.PracticeProfile;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;

import java.util.Collection;
import java.util.UUID;

public interface MatchPlayer {
    MatchTeam getTeam();

    Match getMatch();

    String getName();

    UUID getUniqueId();

    void handleDeath(Player player, Player killer);

    Player getPlayer();

    boolean isDead();

    void setDead(boolean dead);

    int getHits();

    void setHits(int hits);

    int getBlockedHits();

    void setBlockedHits(int blockedHits);

    int getCriticalHits();

    void setCriticalHits(int criticalHits);

    double getDamageDealt();

    void setDamageDealt(double damageDealt);

    double getDamageTaken();

    void setDamageTaken(double damageTaken);

    int getLeftPotions();

    void setLeftPotions(int leftPotions);

    int getShotArrows();

    void setShotArrows(int shotArrow);

    int getTakenArrows();

    void setTakenArrows(int takenArrow);

    double getOverHeal();

    void setOverHeal(double overHeal);

    int getFoodLevel();

    void setFoodLevel(int foodLevel);

    Collection<PotionEffect> getPotionEffects();

    void setPotionEffects(Collection<PotionEffect> potionEffects);

    int getRegeneratedHealth();

    void setRegeneratedHealth(int regeneratedHealth);

    double getPotionAccuracy();

    void setPotionAccuracy(double potionAccuracy);

    int getLongestCombo();

    void setLongestCombo(int longestCombo);

    int getDeathHealth();

    void setDeathHealth(int deathHealth);

    ItemStack[] getDeathInventory();

    void setDeathInventory(ItemStack[] deathInventory);

    ItemStack[] getDeathArmor();

    void setDeathArmor(ItemStack[] deathArmor);

    PracticeProfile getProfile();

    OfflinePlayerData getOfflinePlayerData();
}
