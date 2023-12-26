package fr.akiramc.practice.utils;

import net.minecraft.server.v1_8_R3.*;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.craftbukkit.v1_8_R3.CraftWorld;
import org.bukkit.entity.Player;

public class BlockUtils {
    public static void setBlockInNativeDataPalette(org.bukkit.World world, int x, int y, int z, int blockId, byte data) {
        World nmsWorld = ((CraftWorld) world).getHandle();
        Chunk nmsChunk = nmsWorld.getChunkAt(x >> 4, z >> 4);
        IBlockData ibd = Block.getByCombinedId(blockId + (data << 12));

        ChunkSection cs = nmsChunk.getSections()[y >> 4];
        if (cs == null) {
            cs = new ChunkSection(y >> 4 << 4, !nmsWorld.worldProvider.o());
            nmsChunk.getSections()[y >> 4] = cs;
        }

        cs.setType(x & 15, y & 15, z & 15, ibd);
        world.getNearbyEntities(new Location(world, x, y, z), 128, 128, 128).forEach(entity -> {
            if (entity instanceof Player player) {
                player.sendBlockChange(new Location(world, x, y, z), Material.getMaterial(blockId), data);
            }
        });
    }
}
