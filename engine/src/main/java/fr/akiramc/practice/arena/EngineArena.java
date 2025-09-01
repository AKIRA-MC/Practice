package fr.akiramc.practice.arena;

import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.kit.EngineKit;
import fr.akiramc.practice.kit.Kit;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Biome;
import org.bukkit.inventory.ItemStack;
import org.imanity.imanityspigot.arena.v2.api.ArenaAPI;
import org.imanity.imanityspigot.arena.v2.snapshot.ArenaInstance;

import java.util.*;

@Setter
@Getter
public class EngineArena implements Arena {
    private final transient PracticeEngine practiceEngine;

    private final List<EngineKit> kits = new ArrayList<>();

    private transient EngineArenaPosition arenaPosition;
    private transient List<ArenaPosition> freePositions;

    private String name;
    private Material icon;
    private short data;
    private transient ItemStack iconStack;
    private int maxHeight = 0;

    private boolean canBreakBlocks = false;
    private String schematicName;

    private boolean glassBorders = false;
    private boolean automaticPositions = false;

    private Location corner1;
    private Location corner2;
    private Location center;
    private Location spawn1;
    private Location spawn2;
    private Location pasteLocation;

    private Biome customBiome = null;

    public EngineArena() {
        this.practiceEngine = PracticeEngine.getInstance();
    }

    public EngineArena(PracticeEngine practiceEngine, String name, Material icon) {
        this.practiceEngine = practiceEngine;
        this.name = name;
        this.icon = icon;
    }

    @Override
    public String getFormattedName() {
        return name.replace("_", " ");
    }

    @Override
    public Collection<Kit> getKits() {
        return Collections.unmodifiableCollection(kits);
    }

    @Override
    public void addKit(Kit kit) {
        this.kits.add((EngineKit) kit);
    }

    @Override
    public void removeKit(Kit kit) {
        this.kits.remove((EngineKit) kit);
    }

    @Override
    public boolean isValid() {
        return ((spawn1 != null && spawn2 != null) || automaticPositions) && schematicName != null && pasteLocation != null;
    }

    public List<EngineArenaPosition> getArenaPositions() {
        return new ArrayList<>();
    }

    @Override
    public List<ArenaPosition> getPositions() {
        return Collections.unmodifiableList(getArenaPositions());
    }

    @Override
    public void setFree(ArenaPosition arenaPosition, boolean free) {
        if (this.freePositions == null) {
            this.freePositions = new ArrayList<>(getArenaPositions());
        }

        EngineArenaPosition position = (EngineArenaPosition) arenaPosition;
        position.setFree(free);

        if (free) {
            if (position.getArenaInstance() != null) {
                practiceEngine.getExecutorService().execute(() -> ArenaAPI.deleteInstance(position.getArenaInstance()));
            }
        } else {
            this.freePositions.remove(position);
        }
    }

    @Override
    public List<ArenaPosition> getFreePositions() {
        if (this.freePositions == null) {
            this.freePositions = new ArrayList<>(getArenaPositions());
        }

        return Collections.unmodifiableList(this.freePositions);
    }

    @Override
    public EngineArenaPosition getFreePosition() {
        if (this.freePositions == null) {
            this.freePositions = new ArrayList<>(getArenaPositions());
        }

        return (EngineArenaPosition) this.freePositions.stream().findAny().orElse(null);
    }

    @Override
    public ArenaPosition createNewPosition() {
        ArenaInstance instance = ArenaAPI.applySnapshotWithGrid(arenaPosition.getSnapshot(), practiceEngine.getServerHandler().getArenasWorld());
        Location spawnLocation = instance.getSpawnLocation();
        int offsetX = spawnLocation.getBlockX() - arenaPosition.getSchematicSpawn().getBlockX();
        int offsetY = 0;
        int offsetZ = spawnLocation.getBlockZ() - arenaPosition.getSchematicSpawn().getBlockZ();
        World arenasWorld = practiceEngine.getServerHandler().getArenasWorld();

        Location newCenter = arenaPosition.getCenter().clone().add(offsetX, offsetY, offsetZ);
        newCenter.setWorld(arenasWorld);
        EngineArenaPosition newPosition = new EngineArenaPosition(practiceEngine, newCenter);
        newPosition.setArenaInstance(instance);

        if (arenaPosition.getCorner1() != null) {
            newPosition.setCorner1(arenaPosition.getCorner1().clone().add(offsetX, offsetY, offsetZ));
            newPosition.getCorner1().setWorld(arenasWorld);
        }

        if (arenaPosition.getCorner2() != null) {
            newPosition.setCorner2(arenaPosition.getCorner2().clone().add(offsetX, offsetY, offsetZ));
            newPosition.getCorner2().setWorld(arenasWorld);
        }

        newPosition.setSpawn1(arenaPosition.getSpawn1().clone().add(offsetX, offsetY, offsetZ));
        newPosition.getSpawn1().setWorld(arenasWorld);
        newPosition.setSpawn2(arenaPosition.getSpawn2().clone().add(offsetX, offsetY, offsetZ));
        newPosition.getSpawn2().setWorld(arenasWorld);
        newPosition.setPasteLocation(arenaPosition.getPasteLocation().clone().add(offsetX, offsetY, offsetZ));
        newPosition.getPasteLocation().setWorld(arenasWorld);
        return newPosition;
    }

    @Override
    public void addPosition(ArenaPosition position) {
        getArenaPositions().add((EngineArenaPosition) position);

        if (this.freePositions == null) {
            this.freePositions = new ArrayList<>(getArenaPositions());
        }

        this.freePositions.add(position);
    }

    @Override
    public void removePosition(ArenaPosition position) {
        getArenaPositions().remove((EngineArenaPosition) position);
        if (this.freePositions == null) {
            this.freePositions = new ArrayList<>(getArenaPositions());
        }

        this.freePositions.remove(position);
    }

    @Override
    public ItemStack getIconStack() {
        if (this.iconStack == null) {
            this.iconStack = new ItemStack(this.icon, 1, this.data);
        }

        return this.iconStack;
    }
}
