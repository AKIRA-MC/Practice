package fr.akiramc.practice.arena;

import fr.akiramc.practice.kit.EngineKit;
import fr.akiramc.practice.kit.Kit;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Biome;
import org.bukkit.inventory.ItemStack;

import java.util.*;

@Setter
@Getter
public class EngineArena implements Arena {
    private final List<EngineKit> kits = new ArrayList<>();

    private transient List<EngineArenaPosition> arenaPositions;
    private transient Collection<ArenaPosition> freePositions;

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

    public EngineArena(String name, Material icon) {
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
        return arenaPositions == null ? arenaPositions = new ArrayList<>() : arenaPositions;
    }

    @Override
    public List<ArenaPosition> getPositions() {
        return Collections.unmodifiableList(getArenaPositions());
    }

    @Override
    public void setFree(ArenaPosition arenaPosition, boolean free) {
        if (this.freePositions == null) {
            this.freePositions = new HashSet<>(getArenaPositions());
        }

        EngineArenaPosition position = (EngineArenaPosition) arenaPosition;
        position.setFree(free);

        if (free) {
            this.freePositions.add(position);
        } else {
            this.freePositions.remove(position);
        }
    }

    @Override
    public EngineArenaPosition getFreePosition() {
        if (this.freePositions == null) {
            this.freePositions = new HashSet<>(getArenaPositions());
        }

        return (EngineArenaPosition) this.freePositions.stream().findAny().orElse(null);
    }

    @Override
    public void addPosition(ArenaPosition position) {
        getArenaPositions().add((EngineArenaPosition) position);

        if (this.freePositions == null) {
            this.freePositions = new HashSet<>(getArenaPositions());
        }

        this.freePositions.add(position);
    }

    @Override
    public void removePosition(ArenaPosition position) {
        getArenaPositions().remove((EngineArenaPosition) position);
        if (this.freePositions == null) {
            this.freePositions = new HashSet<>(getArenaPositions());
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
