package fr.akiramc.practice.match;

import fr.akiramc.practice.Practice;
import fr.akiramc.practice.match.offline.EngineOfflinePlayerData;
import fr.akiramc.practice.profile.PracticeProfile;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;

import java.util.*;

@Getter
@Setter
@RequiredArgsConstructor
public class EngineMatchPlayer implements MatchPlayer {
    private final EngineMatch match;
    private final EngineMatchTeam team;
    private final String name;
    private final UUID uniqueId;

    private int hits = 0;
    private int hitsTaken = 0;
    private int hitsReceived = 0;
    private int blockedHits = 0;
    private int criticalHits = 0;
    private int damageDealt = 0;
    private int damageTaken = 0;
    private int shootingArrows = 0;
    private int overHeal = 0;
    private int foodLevel = 0;
    private int regeneratedHealth = 0;
    private int potionAccuracy = 0;
    private int longestCombo = 0;
    private int deathHealth = 0;

    private boolean isDead = false;
    private ItemStack[] deathInventory = new ItemStack[36];
    private ItemStack[] deathArmor = new ItemStack[4];
    private List<PotionEffect> potionEffects = new ArrayList<>();

    private transient final EngineOfflinePlayerData offlinePlayerData = new EngineOfflinePlayerData();

    @Override
    public Player getPlayer() {
        return Bukkit.getPlayer(uniqueId);
    }

    @Override
    public Collection<PotionEffect> getPotionEffects() {
        return Collections.unmodifiableCollection(potionEffects);
    }

    @Override
    public void setPotionEffects(Collection<PotionEffect> potionEffects) {
        this.potionEffects = new ArrayList<>(potionEffects);
    }

    @Override
    public PracticeProfile getProfile() {
        return Practice.getProfileHandler().getProfile(uniqueId);
    }
}
