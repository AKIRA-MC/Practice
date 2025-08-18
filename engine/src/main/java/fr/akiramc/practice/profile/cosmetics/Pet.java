package fr.akiramc.practice.profile.cosmetics;

import fr.akiramc.practice.profile.EnginePracticeProfile;
import fr.akiramc.practice.profile.cosmetics.entity.*;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.minecraft.server.v1_8_R3.EntityInsentient;
import net.minecraft.server.v1_8_R3.World;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.craftbukkit.v1_8_R3.CraftWorld;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.ItemStack;

import java.util.function.Function;

@Getter
@RequiredArgsConstructor
public enum Pet {
    CHICKEN("§cChicken", 93, 2500, false, EntityType.CHICKEN, CustomChicken::new),
    WOLF("§7Wolf", 95, 3000, false, EntityType.WOLF, CustomWolf::new),
    OCELOT("§bOcelot", 98, 3000, false, EntityType.OCELOT, CustomOcelot::new),
    RABBIT("§fRabbit", 101, 3000, false, EntityType.RABBIT, CustomRabbit::new),
    MAGMA_CUBE("§cMagma Cube", 62, 3500, true, EntityType.MAGMA_CUBE, CustomMagmaCube::new),
    SLIME("§aSlime", 55, 3500, true, EntityType.SLIME, CustomSlime::new),
    SPIDER("§cSpider", 52, 5000, true, EntityType.SPIDER, CustomSpider::new),
    PIG("§dPig", 90, 5000, true, EntityType.PIG, CustomPig::new),
    SHEEP("§fSheep", 91, 5000, true, EntityType.SHEEP, CustomSheep::new),
    COW("§7Cow", 92, 5000, true, EntityType.COW, CustomCow::new),
    CAVE_SPIDER("§5Cave Spider", 59, 5500, true, EntityType.CAVE_SPIDER, CustomCaveSpider::new),
    MOOSHROOM("§cMooshroom", 96, 7500, true, EntityType.MUSHROOM_COW, CustomMooshroom::new),
    IRON_GOLEM("§7Iron Golem", -1, 10000, true, EntityType.IRON_GOLEM, CustomIronGolem::new),
    SKELETON_HORSE("§fSkeleton Horse", 100, 12500, true, EntityType.HORSE, CustomSkeletonHorse::new);

    private final String name;
    private final int eggData;
    private final int cost;
    private final boolean rideable;
    private final EntityType entityType;
    private final Function<World, ? extends EntityInsentient> entityFactory;

    public ItemStack getItemStack() {
        return switch (this) {
            case IRON_GOLEM -> new ItemStack(Material.PUMPKIN);
            case SKELETON_HORSE -> new ItemStack(Material.BONE);
            case SLIME -> new ItemStack(Material.SLIME_BALL);
            case CAVE_SPIDER -> new ItemStack(Material.SPIDER_EYE);
            default -> new ItemStack(Material.MONSTER_EGG, 1, (short) this.eggData);
        };
    }

    public LivingEntity spawn(Location location, EnginePracticeProfile profile) {
        Location spawnLocation = findSafeSpawnLocation(location);
        World nmsWorld = ((CraftWorld) spawnLocation.getWorld()).getHandle();
        
        System.out.println("[Pet] Spawning pet: " + this.name() + " at " + spawnLocation);
        
        EntityInsentient customEntity;
        try {
            customEntity = entityFactory.apply(nmsWorld);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
        
        customEntity.setPosition(spawnLocation.getX(), spawnLocation.getY(), spawnLocation.getZ());
        
        String petName = profile.getNameColor() + profile.getDisplayName() + "'s pet";

        switch (customEntity) {
            case CustomChicken customChicken -> customChicken.getController().setOwner(profile.getPlayer(), petName);
            case CustomWolf customWolf -> customWolf.getController().setOwner(profile.getPlayer(), petName);
            case CustomOcelot customOcelot -> customOcelot.getController().setOwner(profile.getPlayer(), petName);
            case CustomRabbit customRabbit -> customRabbit.getController().setOwner(profile.getPlayer(), petName);
            case CustomMagmaCube customMagmaCube -> customMagmaCube.getController().setOwner(profile.getPlayer(), petName);
            case CustomSpider customSpider -> customSpider.getController().setOwner(profile.getPlayer(), petName);
            case CustomPig customPig -> customPig.getController().setOwner(profile.getPlayer(), petName);
            case CustomSheep customSheep -> customSheep.getController().setOwner(profile.getPlayer(), petName);
            case CustomCow customCow -> customCow.getController().setOwner(profile.getPlayer(), petName);
            case CustomMooshroom customMooshroom -> customMooshroom.getController().setOwner(profile.getPlayer(), petName);
            case CustomIronGolem customIronGolem -> customIronGolem.getController().setOwner(profile.getPlayer(), petName);
            case CustomSkeletonHorse customSkeletonHorse -> customSkeletonHorse.getController().setOwner(profile.getPlayer(), petName);
            case CustomSlime customSlime -> customSlime.getController().setOwner(profile.getPlayer(), petName);
            case CustomCaveSpider customCaveSpider -> customCaveSpider.getController().setOwner(profile.getPlayer(), petName);
            default -> {
            }
        }
        
        try {
            nmsWorld.addEntity(customEntity, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.CUSTOM);
        } catch (Exception e) {
            nmsWorld.addEntity(customEntity);
        }
        
        return (LivingEntity) customEntity.getBukkitEntity();
    }

    private Location findSafeSpawnLocation(Location playerLocation) {
        Location baseLocation = playerLocation.clone();

        for (int attempt = 0; attempt < 5; attempt++) {
            double angle = Math.random() * Math.PI * 2;
            double distance = 2 + Math.random();

            double offsetX = Math.cos(angle) * distance;
            double offsetZ = Math.sin(angle) * distance;

            Location testLocation = baseLocation.clone().add(offsetX, 0, offsetZ);

            if (isSafeLocation(testLocation)) {
                testLocation.setY(getGroundY(testLocation));
                return testLocation;
            }
        }

        return baseLocation;
    }

    private boolean isSafeLocation(Location location) {
        Block block = location.getBlock();
        Block blockAbove = block.getRelative(BlockFace.UP);
        Block blockBelow = block.getRelative(BlockFace.DOWN);

        return blockBelow.getType().isSolid() &&
                !block.getType().isSolid() &&
                !blockAbove.getType().isSolid() &&
                !block.isLiquid() &&
                !blockAbove.isLiquid();
    }

    private double getGroundY(Location location) {
        Location checkLoc = location.clone();

        for (int i = 0; i < 5; i++) {
            Block block = checkLoc.getBlock();
            Block blockBelow = block.getRelative(BlockFace.DOWN);

            if (blockBelow.getType().isSolid() && !block.getType().isSolid()) {
                return checkLoc.getY();
            }

            checkLoc.subtract(0, 1, 0);
        }

        checkLoc = location.clone();
        for (int i = 0; i < 5; i++) {
            checkLoc.add(0, 1, 0);
            Block block = checkLoc.getBlock();
            Block blockBelow = block.getRelative(BlockFace.DOWN);

            if (blockBelow.getType().isSolid() && !block.getType().isSolid()) {
                return checkLoc.getY();
            }
        }

        return location.getY();
    }
}
