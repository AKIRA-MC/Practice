package fr.akiramc.practice.arena;

import fr.akiramc.practice.kit.EngineKit;
import fr.akiramc.practice.kit.Kit;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

@Setter
@Getter
public class EngineArena implements Arena {
    private final List<EngineKit> kits = new ArrayList<>();
    private final List<EngineArenaPosition> positions = new ArrayList<>();

    private String name;
    private Material icon;
    private short data;
    private transient ItemStack iconStack;
    private int maxHeight = 0;

    private boolean canBreakBlocks = false;
    private String schematicName;

    private boolean glassBorders = false;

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
    public List<ArenaPosition> getPositions() {
        return Collections.unmodifiableList(positions);
    }

    @Override
    public EngineArenaPosition getFreePosition() {
        return this.positions.stream().filter(ArenaPosition::isFree).findFirst().orElse(null);
    }

    @Override
    public void addPosition(ArenaPosition position) {
        this.positions.add((EngineArenaPosition) position);
    }

    @Override
    public void removePosition(ArenaPosition position) {
        this.positions.remove((EngineArenaPosition) position);
    }

    @Override
    public ItemStack getIconStack() {
        if (this.iconStack == null) {
            this.iconStack = new ItemStack(this.icon, 1, this.data);
        }

        return this.iconStack;
    }
}
