package fr.akiramc.practice.match;

import com.hazelcast.nio.ObjectDataInput;
import com.hazelcast.nio.ObjectDataOutput;
import com.hazelcast.nio.serialization.DataSerializable;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.item.list.RematchItem;
import fr.akiramc.practice.match.kits.MatchKit;
import fr.akiramc.practice.match.offline.EngineOfflinePlayerData;
import fr.akiramc.practice.profile.PracticeProfile;
import fr.akiramc.practice.profile.data.EngineProfileData;
import fr.akiramc.practice.utils.Base64Inventory;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.util.ObjectDataHelper;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.io.IOException;
import java.util.*;

@Getter
@Setter
public class EngineMatchPlayer implements MatchPlayer, DataSerializable {
    private transient final PracticeEngine practiceEngine;

    private final transient EngineMatch match;
    private final transient EngineMatchTeam team;

    private transient final EngineOfflinePlayerData offlinePlayerData = new EngineOfflinePlayerData();
    private transient long lastPearl = System.currentTimeMillis();

    private MatchKit bannedKit = null;
    private MatchKit selectedKit = null;

    private String name;
    private UUID uniqueId;

    private int hits = 0;
    private int criticalHits = 0;
    private int blockedHits = 0;
    private transient int currentCombo = 0;
    private int longestCombo = 0;

    private double damageDealt = 0D;
    private double damageTaken = 0;

    private int shotArrows = 0;
    private int takenArrows = 0;

    private transient int potionHits = 0;
    private double potionAccuracy = -1D;
    private int leftPotions = 0;
    private double overHeal = 0;
    private int regeneratedHealth = 0;

    private int foodLevel = 0;
    private int deathHealth = 0;
    private boolean isDead = false;

    private ItemStack[] deathInventory = new ItemStack[36];
    private ItemStack[] deathArmor = new ItemStack[4];
    private List<PotionEffect> potionEffects = new ArrayList<>();

    private Map<EntityDamageEvent.DamageCause, Double> damageCauses = new HashMap<>();

    public EngineMatchPlayer(PracticeEngine practiceEngine, EngineMatch match, EngineMatchTeam team) {
        this.practiceEngine = practiceEngine;
        this.match = match;
        this.team = team;
    }

    public EngineMatchPlayer(PracticeEngine practiceEngine, EngineMatch match, EngineMatchTeam team, String name, UUID uniqueId) {
        this(practiceEngine, match, team);
        this.name = name;
        this.uniqueId = uniqueId;

        if (!match.isRanked()) {
            lastPearl = 0;
        }
    }

    @Override
    public String getName() {
        Profile profile = API.getProfileHandler().getProfile(uniqueId);
        if (profile == null) {
            return name;
        }

        return profile.getDisplayName();
    }

    @Override
    public void setDeathInventory(ItemStack[] deathInventory) {
        this.deathInventory = deathInventory;

        if (deathInventory != null) {
            for (ItemStack itemStack : deathInventory) {
                if (itemStack != null && itemStack.getType() == Material.POTION && itemStack.getDurability() == 16421) {
                    leftPotions++;
                }
            }
        }
    }

    @Override
    public void writeData(ObjectDataOutput output) throws IOException {
        ObjectDataHelper.writeString(output, name);
        output.writeLong(uniqueId.getMostSignificantBits());
        output.writeLong(uniqueId.getLeastSignificantBits());

        ObjectDataHelper.writeString(output, bannedKit == null ? "null" : bannedKit.name());
        ObjectDataHelper.writeString(output, selectedKit == null ? "null" : selectedKit.name());

        output.writeInt(hits);
        output.writeInt(blockedHits);
        output.writeInt(criticalHits);
        output.writeDouble(damageDealt);
        output.writeDouble(damageTaken);
        output.writeInt(shotArrows);
        output.writeInt(takenArrows);
        output.writeDouble(overHeal);
        output.writeInt(foodLevel);
        output.writeInt(regeneratedHealth);
        output.writeDouble(potionAccuracy);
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

        if (damageCauses == null) {
            output.writeInt(0);
        } else {
            output.writeInt(damageCauses.size());
            for (Map.Entry<EntityDamageEvent.DamageCause, Double> entry : damageCauses.entrySet()) {
                output.writeInt(entry.getKey().ordinal());
                output.writeDouble(entry.getValue());
            }
        }
    }

    @Override
    public void readData(ObjectDataInput input) throws IOException {
        this.name = ObjectDataHelper.readString(input);
        this.uniqueId = new UUID(input.readLong(), input.readLong());

        String bannedKitName = input.readString();
        this.bannedKit = bannedKitName == null || bannedKitName.equals("null") ? null : MatchKit.valueOf(bannedKitName);

        String selectedKitName = input.readString();
        this.selectedKit = selectedKitName == null || selectedKitName.equals("null") ? null : MatchKit.valueOf(selectedKitName);

        this.hits = input.readInt();
        this.blockedHits = input.readInt();
        this.criticalHits = input.readInt();
        this.damageDealt = input.readDouble();
        this.damageTaken = input.readDouble();
        this.shotArrows = input.readInt();
        this.takenArrows = input.readInt();
        this.overHeal = input.readDouble();
        this.foodLevel = input.readInt();
        this.regeneratedHealth = input.readInt();
        this.potionAccuracy = input.readDouble();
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

        int damageCausesSize = input.readInt();
        for (int i = 0; i < damageCausesSize; i++) {
            EntityDamageEvent.DamageCause damageCause = EntityDamageEvent.DamageCause.values()[input.readInt()];
            double value = input.readDouble();
            this.damageCauses.put(damageCause, value);
        }
    }

    @Override
    public void handleDeath(Player player, Player killer) {
        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(uniqueId);
        Location deathLocation;

        this.isDead = true;

        match.testEnd();
        match.sendDeathMessage(this, player, killer);

        if (player == null || !player.isOnline()) {
            deathArmor = offlinePlayerData.getArmor();
            setDeathInventory(offlinePlayerData.getInventory());
            deathLocation = offlinePlayerData.getLocation();
            foodLevel = 20;
            potionEffects = offlinePlayerData.getPotionEffects();

            offlinePlayerData.reset();
        } else {
            deathArmor = player.getInventory().getArmorContents();
            setDeathInventory(player.getInventory().getContents());
            deathLocation = player.getLocation();
            foodLevel = player.getFoodLevel();
            potionEffects = new ArrayList<>(player.getActivePotionEffects());

            player.setWalkSpeed(0.0F);
            player.setHealth(19.9);
            player.setHealth(20);
        }
        if (killer != null) {
            EngineProfileData killerProfile = (EngineProfileData) practiceEngine.getProfileHandler().getProfileData(killer.getUniqueId());
            if (killerProfile != null && killerProfile.getKillEffect() != null && killerProfile.getKillEffect().getEffectConsumer() != null) {
                killerProfile.getKillEffect().getEffectConsumer().accept(killer, deathLocation);
            }
        }
        deathHealth = 0;

        if (!match.isFinished()) {
            for (ItemStack content : deathInventory) {
                if (content != null && content.getType() != Material.AIR) {
                    Item item = deathLocation.getWorld().dropItemNaturally(deathLocation, content);
                    match.getInteractionData().getDroppedItems().add(item);
                }
            }
            for (ItemStack content : deathArmor) {
                if (content != null && content.getType() != Material.AIR) {
                    Item item = deathLocation.getWorld().dropItemNaturally(deathLocation, content);
                    match.getInteractionData().getDroppedItems().add(item);
                }
            }
        } else {
            match.endMatch();
        }

        if (player != null) {
            player.setFireTicks(0);
            player.closeInventory();
            player.getInventory().clear();
            player.getInventory().setArmorContents(null);
            player.getActivePotionEffects().forEach(potionEffect -> player.removePotionEffect(potionEffect.getType()));
            player.addPotionEffect(new PotionEffect(PotionEffectType.JUMP, Integer.MAX_VALUE, 200, false, false));

            practiceProfile.setMatch(null);
            practiceProfile.setFakingDeath(true);

            Bukkit.getScheduler().runTaskLater(practiceEngine, () -> {
                if (practiceProfile.getMatch() == null) {
                    if (match.isFinished()) {
                        player.setWalkSpeed(0.2F);
                        player.setHealth(20);
                        player.removePotionEffect(PotionEffectType.JUMP);

                        player.teleport(player.getLocation().clone().add(0, 0.2, 0));
                        player.setAllowFlight(true);
                        player.setFlying(true);
                        player.setItemInHand(practiceEngine.getItemHandler().getItem(RematchItem.class).getItemStack(practiceProfile, player));
                    } else {
                        match.addSpectator(practiceProfile, true);
                        practiceProfile.refreshInventory();
                    }
                }
                practiceProfile.setFakingDeath(false);
            }, 20);

            Bukkit.getScheduler().runTaskLater(practiceEngine, () -> {
                if (practiceProfile.getMatch() == null) {
                    if (match.isFinished()) {
                        practiceProfile.refreshInventory();
                        practiceProfile.teleportToSpawn();
                        practiceProfile.refreshLobbyVisibility();
                    }
                }
                practiceProfile.setFakingDeath(false);
            }, 4 * 20);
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
        return practiceEngine.getProfileHandler().getProfile(uniqueId);
    }
}
