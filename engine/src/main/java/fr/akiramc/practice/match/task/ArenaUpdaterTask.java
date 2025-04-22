package fr.akiramc.practice.match.task;

import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.match.EngineMatchHandler;
import net.minecraft.server.v1_8_R3.BlockPosition;
import net.minecraft.server.v1_8_R3.IBlockData;
import org.apache.commons.lang3.tuple.Triple;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.craftbukkit.v1_8_R3.CraftWorld;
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
        for (int i = 0; i < 500; i++) {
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
        setBlockInNativeChunk(location.getWorld(), location, material, data);
    }

    public static void setBlockInNativeChunk(World world, Location location, Material material, byte data) {
        net.minecraft.server.v1_8_R3.World nmsWorld = ((CraftWorld) world).getHandle();
        net.minecraft.server.v1_8_R3.Chunk nmsChunk = nmsWorld.getChunkAt(location.getBlockX() >> 4, location.getBlockZ() >> 4);
        BlockPosition bp = new BlockPosition(location.getBlockX(), location.getBlockY(), location.getBlockZ());
        IBlockData ibd = net.minecraft.server.v1_8_R3.Block.getByCombinedId(material.getId() + (data << 12));
        nmsChunk.a(bp, ibd);
    }
}
