package fr.akiramc.practice.match;

import com.google.gson.annotations.Expose;
import com.hazelcast.nio.ObjectDataInput;
import com.hazelcast.nio.ObjectDataOutput;
import com.hazelcast.nio.serialization.DataSerializable;
import fr.akiramc.practice.Practice;
import fr.akiramc.practice.match.offline.EngineOfflinePlayerData;
import fr.akiramc.practice.profile.PracticeProfile;
import fr.akiramc.practice.utils.Base64Inventory;
import fr.akiramc.shared.util.ObjectDataHelper;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.io.IOException;
import java.util.*;

@Getter
@Setter
public class EngineMatchPlayer implements MatchPlayer, DataSerializable {
    private final transient EngineMatch match;
    private final transient EngineMatchTeam team;

    private transient final EngineOfflinePlayerData offlinePlayerData = new EngineOfflinePlayerData();

    private String name;
    private UUID uniqueId;

    private int hits = 0;
    private int criticalHits = 0;
    private int blockedHits = 0;
    private int longestCombo = 0;

    private int damageDealt = 0;
    private int damageTaken = 0;

    private int shotArrows = 0;
    private int takenArrows = 0;

    private int potionAccuracy = -1;
    private int leftPotions = 0;
    private int overHeal = 0;
    private int regeneratedHealth = 0;

    private int foodLevel = 0;
    private int deathHealth = 0;
    private boolean isDead = false;

    private ItemStack[] deathInventory = new ItemStack[36];
    private ItemStack[] deathArmor = new ItemStack[4];
    private List<PotionEffect> potionEffects = new ArrayList<>();

    public EngineMatchPlayer(EngineMatch match, EngineMatchTeam team) {
        this.match = match;
        this.team = team;
    }

    public EngineMatchPlayer(EngineMatch match, EngineMatchTeam team, String name, UUID uniqueId) {
        this.match = match;
        this.team = team;
        this.name = name;
        this.uniqueId = uniqueId;
    }

    @Override
    public void writeData(ObjectDataOutput output) throws IOException {
        ObjectDataHelper.writeString(output, name);
        output.writeLong(uniqueId.getMostSignificantBits());
        output.writeLong(uniqueId.getLeastSignificantBits());

        output.writeInt(hits);
        output.writeInt(blockedHits);
        output.writeInt(criticalHits);
        output.writeInt(damageDealt);
        output.writeInt(damageTaken);
        output.writeInt(shotArrows);
        output.writeInt(takenArrows);
        output.writeInt(overHeal);
        output.writeInt(foodLevel);
        output.writeInt(regeneratedHealth);
        output.writeInt(potionAccuracy);
        output.writeInt(longestCombo);
        output.writeInt(deathHealth);
        output.writeInt(leftPotions);
        output.writeBoolean(isDead);

        output.writeInt(deathInventory.length);
        for (ItemStack itemStack : deathInventory) {
            ObjectDataHelper.writeString(output, Base64Inventory.itemStackToBase64(itemStack));
        }

        output.writeInt(deathArmor.length);
        for (ItemStack itemStack : deathArmor) {
            ObjectDataHelper.writeString(output, Base64Inventory.itemStackToBase64(itemStack));
        }

        output.writeInt(potionEffects.size());
        for (PotionEffect potionEffect : potionEffects) {
            output.writeInt(potionEffect.getType().getId());
            output.writeInt(potionEffect.getDuration());
            output.writeInt(potionEffect.getAmplifier());
        }
    }

    @Override
    public void readData(ObjectDataInput input) throws IOException {
        this.name = ObjectDataHelper.readString(input);
        this.uniqueId = new UUID(input.readLong(), input.readLong());

        this.hits = input.readInt();
        this.blockedHits = input.readInt();
        this.criticalHits = input.readInt();
        this.damageDealt = input.readInt();
        this.damageTaken = input.readInt();
        this.shotArrows = input.readInt();
        this.takenArrows = input.readInt();
        this.overHeal = input.readInt();
        this.foodLevel = input.readInt();
        this.regeneratedHealth = input.readInt();
        this.potionAccuracy = input.readInt();
        this.longestCombo = input.readInt();
        this.deathHealth = input.readInt();
        this.leftPotions = input.readInt();
        this.isDead = input.readBoolean();

        int deathInventorySize = input.readInt();
        for (int i = 0; i < deathInventorySize; i++) {
            deathInventory[i] = Base64Inventory.itemStackFromBase64(ObjectDataHelper.readString(input));
        }

        int deathArmorSize = input.readInt();
        for (int i = 0; i < deathArmorSize; i++) {
            deathArmor[i] = Base64Inventory.itemStackFromBase64(ObjectDataHelper.readString(input));
        }

        int potionEffectsSize = input.readInt();
        for (int i = 0; i < potionEffectsSize; i++) {
            PotionEffect potionEffect = new PotionEffect(PotionEffectType.getById(input.readInt()), input.readInt(), input.readInt());
            this.potionEffects.add(potionEffect);
        }
    }

    @Override
    public void handleDeath(Player player, Player killer) {
        PracticeProfile practiceProfile = Practice.getProfileHandler().getProfile(uniqueId);
        Location deathLocation;

        this.isDead = true;

        match.testEnd();
        match.sendDeathMessage(this, player, killer);

        if (player == null || !player.isOnline()) {
            deathArmor = offlinePlayerData.getArmor();
            deathInventory = offlinePlayerData.getInventory();
            deathLocation = offlinePlayerData.getLocation();
            foodLevel = 20;
            potionEffects = offlinePlayerData.getPotionEffects();

            offlinePlayerData.reset();
        } else {
            deathArmor = player.getInventory().getArmorContents();
            deathInventory = player.getInventory().getContents();
            deathLocation = player.getLocation();
            foodLevel = player.getFoodLevel();
            potionEffects = new ArrayList<>(player.getActivePotionEffects());
        }
        deathHealth = 0;

        if (!match.isFinished()) {
            for (ItemStack content : deathInventory) {
                if (content != null && content.getType() != Material.AIR) {
                    deathLocation.getWorld().dropItemNaturally(deathLocation, content);
                }
            }
            for (ItemStack content : deathArmor) {
                if (content != null && content.getType() != Material.AIR) {
                    deathLocation.getWorld().dropItemNaturally(deathLocation, content);
                }
            }
        } else {
            match.endMatch();
        }

        if (player != null) {
            player.getInventory().clear();
            player.getInventory().setArmorContents(null);
            player.getActivePotionEffects().forEach(potionEffect -> player.removePotionEffect(potionEffect.getType()));

            practiceProfile.setMatch(null);

            Bukkit.getScheduler().runTaskLater(Practice.getPlugin(), () -> {
                player.spigot().respawn();
                practiceProfile.teleportToSpawn();
                practiceProfile.refreshInventory();
            }, 20);
        }
    }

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
