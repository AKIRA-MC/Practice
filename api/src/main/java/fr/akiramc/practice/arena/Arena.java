package fr.akiramc.practice.arena;

import fr.akiramc.practice.kit.Kit;
import org.bukkit.Location;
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

    boolean isValid();

    List<ArenaPosition> getPositions();

    void setFree(ArenaPosition arenaPosition, boolean free);

    List<ArenaPosition> getFreePositions();

    ArenaPosition getFreePosition();

    ArenaPosition createNewPosition();

    void addPosition(ArenaPosition position);

    void removePosition(ArenaPosition position);

    boolean isCanBreakBlocks();

    void setCanBreakBlocks(boolean canBreakBlocks);

    String getSchematicName();

    void setSchematicName(String schematicName);

    int getMaxHeight();

    void setMaxHeight(int maxHeight);

    Location getPasteLocation();

    void setPasteLocation(Location pasteLocation);

    Location getCorner1();

    void setCorner1(Location corner1);

    Location getCorner2();

    void setCorner2(Location corner2);

    Location getCenter();

    void setCenter(Location center);

    Location getSpawn1();

    void setSpawn1(Location spawn1);

    Location getSpawn2();

    void setSpawn2(Location spawn2);
}
