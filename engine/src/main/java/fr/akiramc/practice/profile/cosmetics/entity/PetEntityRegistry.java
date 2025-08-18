package fr.akiramc.practice.profile.cosmetics.entity;

import net.minecraft.server.v1_8_R3.EntityTypes;
import org.bukkit.entity.EntityType;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

public class PetEntityRegistry {
    
    private static boolean registered = false;
    
    public static void registerEntities() {
        if (registered) {
            return; // Prevent double registration
        }
        
        System.out.println("[PetRegistry] Starting custom pet entity registration...");
        
        // Register each custom entity
        registerEntity("Bat", 65, EntityType.BAT, CustomBat.class);
        registerEntity("Chicken", 93, EntityType.CHICKEN, CustomChicken.class);
        registerEntity("Wolf", 95, EntityType.WOLF, CustomWolf.class);
        registerEntity("Ocelot", 98, EntityType.OCELOT, CustomOcelot.class);
        registerEntity("Rabbit", 101, EntityType.RABBIT, CustomRabbit.class);
        registerEntity("LavaSlime", 62, EntityType.MAGMA_CUBE, CustomMagmaCube.class);
        registerEntity("Spider", 52, EntityType.SPIDER, CustomSpider.class);
        registerEntity("Pig", 90, EntityType.PIG, CustomPig.class);
        registerEntity("Sheep", 91, EntityType.SHEEP, CustomSheep.class);
        registerEntity("Cow", 92, EntityType.COW, CustomCow.class);
        registerEntity("MushroomCow", 96, EntityType.MUSHROOM_COW, CustomMooshroom.class);
        registerEntity("VillagerGolem", 99, EntityType.IRON_GOLEM, CustomIronGolem.class);
        registerEntity("EntityHorse", 100, EntityType.HORSE, CustomSkeletonHorse.class);
        registerEntity("Slime", 55, EntityType.SLIME, CustomSlime.class);
        registerEntity("CaveSpider", 59, EntityType.CAVE_SPIDER, CustomCaveSpider.class);
        
        registered = true;
        System.out.println("[PetRegistry] Custom pet entity registration complete!");
    }
    
    @SuppressWarnings("unchecked")
    private static void registerEntity(String name, int id, EntityType entityType, Class<?> customClass) {
        try {
            System.out.println("[PetRegistry] Registering " + name + " (ID: " + id + ") -> " + customClass.getSimpleName());
            
            // Get the registry maps from EntityTypes
            Field cField = EntityTypes.class.getDeclaredField("c"); // name -> class
            Field dField = EntityTypes.class.getDeclaredField("d"); // class -> name
            Field eField = EntityTypes.class.getDeclaredField("e"); // id -> class
            Field fField = EntityTypes.class.getDeclaredField("f"); // class -> id
            Field gField = EntityTypes.class.getDeclaredField("g"); // name -> id
            
            cField.setAccessible(true);
            dField.setAccessible(true);
            eField.setAccessible(true);
            fField.setAccessible(true);
            gField.setAccessible(true);
            
            Map<String, Class<?>> c = (Map<String, Class<?>>) cField.get(null);
            Map<Class<?>, String> d = (Map<Class<?>, String>) dField.get(null);
            Map<Integer, Class<?>> e = (Map<Integer, Class<?>>) eField.get(null);
            Map<Class<?>, Integer> f = (Map<Class<?>, Integer>) fField.get(null);
            Map<String, Integer> g = (Map<String, Integer>) gField.get(null);
            
            // Store the old class for debugging
            Class<?> oldClass = c.get(name);
            if (oldClass != null) {
                System.out.println("[PetRegistry]   - Replacing " + oldClass.getName());
            }
            
            // Remove old entries if they exist
            if (c.containsKey(name)) {
                Class<?> old = c.get(name);
                d.remove(old);
                f.remove(old);
            }
            if (e.containsKey(id)) {
                Class<?> old = e.get(id);
                d.remove(old);
                f.remove(old);
            }
            
            // Register the new entity
            c.put(name, customClass);
            d.put(customClass, name);
            e.put(id, customClass);
            f.put(customClass, id);
            g.put(name, id);
            
            System.out.println("[PetRegistry]   - Successfully registered " + name);
            
        } catch (Exception ex) {
            System.err.println("[PetRegistry] Failed to register " + name + ": " + ex.getMessage());
            ex.printStackTrace();
        }
    }
}