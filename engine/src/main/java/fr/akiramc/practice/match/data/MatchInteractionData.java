package fr.akiramc.practice.match.data;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.util.schematics.Schematic;
import fr.akiramc.practice.match.EngineMatch;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.bukkit.Location;
import org.bukkit.entity.Item;
import org.bukkit.entity.Projectile;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@RequiredArgsConstructor
public class MatchInteractionData {
    private final EngineMatch match;

    private final List<Projectile> projectiles = new ArrayList<>();
    private final List<Item> droppedItems = new ArrayList<>();
    private final List<Location> placedBlocks = new ArrayList<>();

    public void endMatch() {
        this.projectiles.forEach(Projectile::remove);
        this.droppedItems.forEach(Item::remove);
        this.pasteArena();
    }

    private void pasteArena() {
        MatchSchematic schematic = new MatchSchematic(new File(BukkitAPI.getPlugin().getDataFolder().getAbsolutePath() + "/schematics/" +
                match.getArena().getSchematicName() + ".schematic"));
        schematic.pasteAsync(match.getPosition().getPasteLocation(), false, true, new ArrayList<>(placedBlocks));

        this.placedBlocks.clear();
        this.projectiles.clear();
        this.droppedItems.clear();
    }
}
