package fr.akiramc.practice.arena;

import fr.akiramc.practice.kit.Kit;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.Collection;
import java.util.List;

public interface Arena {
    String getName();

    void setName(String name);

    Material getIcon();

    void setIcon(Material icon);

    short getData();

    void setData(short data);

    boolean isGlassBorders();

    void setGlassBorders(boolean glassBorders);

    ItemStack getIconStack();

    String getFormattedName();

    Collection<Kit> getKits();

    void addKit(Kit kit);

    void removeKit(Kit kit);

    List<ArenaPosition> getPositions();

    void setFree(ArenaPosition arenaPosition, boolean free);

    ArenaPosition getFreePosition();

    void addPosition(ArenaPosition position);

    void removePosition(ArenaPosition position);

    boolean isCanBreakBlocks();

    void setCanBreakBlocks(boolean canBreakBlocks);

    String getSchematicName();

    void setSchematicName(String schematicName);

    int getMaxHeight();

    void setMaxHeight(int maxHeight);
}
