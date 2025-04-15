package fr.akiramc.practice.match.task;

import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.match.EngineMatchHandler;
import org.apache.commons.lang3.tuple.Triple;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.List;

public class ArenaUpdaterTask extends BukkitRunnable {
    private final PracticeEngine practiceEngine;
    private final EngineMatchHandler matchHandler;

    public ArenaUpdaterTask(PracticeEngine practiceEngine, EngineMatchHandler matchHandler) {
        this.practiceEngine = practiceEngine;
        this.matchHandler = matchHandler;

        this.runTaskTimer(practiceEngine, 0L, 1L);
    }

    @Override
    public void run() {
        for (int i = 0; i < 20; i++) {
            removeBlock();
        }
    }

    private void removeBlock() {
        List<Triple<Location, Material, Byte>> arenaUpdaterBlocks = matchHandler.getArenaUpdaterBlocks();
        if (arenaUpdaterBlocks.isEmpty()) {
            return;
        }

        Triple<Location, Material, Byte> blockData = arenaUpdaterBlocks.removeFirst();
        Location location = blockData.getLeft();
        Material material = blockData.getMiddle();
        Byte data = blockData.getRight();

        Block block = location.getBlock();
        block.setTypeIdAndData(material.getId(), data, false);
    }
}
