package fr.akiramc.practice.match.data;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.util.Vector3i;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerMultiBlockChange;
import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.util.block.BlockUtils;
import fr.akiramc.bukkit.util.schematics.util.*;
import fr.akiramc.practice.Practice;
import lombok.SneakyThrows;
import net.minecraft.server.v1_8_R3.*;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.craftbukkit.v1_8_R3.CraftChunk;
import org.bukkit.craftbukkit.v1_8_R3.CraftWorld;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.FileInputStream;
import java.lang.reflect.Method;
import java.util.*;
import java.util.zip.GZIPInputStream;

public class MatchSchematic {
    private final File schematicFile;
    private final Method nbtCreateTagMethod;
    private final SchematicEvent defEvent = new SchematicEvent();

    @SneakyThrows
    public MatchSchematic(File file) {
        this.schematicFile = file;
        this.nbtCreateTagMethod = NBTBase.class.getDeclaredMethod("createTag", Byte.TYPE);
        this.nbtCreateTagMethod.setAccessible(true);
    }

    public void pasteAsync(Location loc, boolean log, boolean hollow, List<Location> toReplace) {
        Practice.getExecutorService().execute(() -> paste(loc, log, hollow, toReplace));
    }

    @SneakyThrows
    private void paste(Location loc, boolean log, boolean hollow, List<Location> toReplace) {
        long start = System.currentTimeMillis();
        if (log)
            Bukkit.getLogger().info("Pasting " + schematicFile.getAbsolutePath() + "...");

        if (!schematicFile.exists()) {
            defEvent.onFileNotFound();
            return;
        }

        NBTInputStream nbtStream = new NBTInputStream(new GZIPInputStream(new FileInputStream(schematicFile)));

        NamedTag rootTag = nbtStream.readNamedTag();
        nbtStream.close();
        if (!rootTag.getName().equals("Schematic")) {
            throw new DataException("Tag \"Schematic\" does not exist or is not first");
        }

        CompoundTag schematicTag = (CompoundTag) rootTag.getTag();

        // Check
        Map<String, Tag> schematic = schematicTag.getValue();
        if (!schematic.containsKey("Blocks")) {
            throw new DataException("Schematic file is missing a \"Blocks\" tag");
        }

        // Get information
        short width = getChildTag(schematic, "Width", ShortTag.class).getValue();
        short length = getChildTag(schematic, "Length", ShortTag.class).getValue();
        short height = getChildTag(schematic, "Height", ShortTag.class).getValue();

        final byte[] blockId = getChildTag(schematic, "Blocks", ByteArrayTag.class).getValue();
        final byte[] blockData = getChildTag(schematic, "Data", ByteArrayTag.class).getValue();

        byte[] addId = new byte[0];
        short[] blocks = new short[blockId.length]; // Have to later combine IDs

        // We support 4096 block IDs using the same method as vanilla Minecraft, where
        // the highest 4 bits are stored in a separate byte array.
        if (schematic.containsKey("AddBlocks")) {
            addId = getChildTag(schematic, "AddBlocks", ByteArrayTag.class).getValue();
        }

        // Combine the AddBlocks data with the first 8-bit block ID
        for (int index = 0; index < blockId.length; index++) {
            if ((index >> 1) >= addId.length) { // No corresponding AddBlocks index
                blocks[index] = (short) (blockId[index] & 0xFF);
            } else {
                if ((index & 1) == 0) {
                    blocks[index] = (short) (((addId[index >> 1] & 0x0F) << 8) + (blockId[index] & 0xFF));
                } else {
                    blocks[index] = (short) (((addId[index >> 1] & 0xF0) << 4) + (blockId[index] & 0xFF));
                }
            }
        }

        List<Tag> tileEntities = getChildTag(schematic, "TileEntities", ListTag.class).getValue();
        Map<BlockPosition, Map<String, Tag>> tileEntitiesMap = new HashMap<>();

        for (Tag tag : tileEntities) {
            if (!(tag instanceof CompoundTag t)) {
                continue;
            }

            int x = 0;
            int y = 0;
            int z = 0;

            Map<String, Tag> values = new HashMap<>();

            for (Map.Entry<String, Tag> entry : t.getValue().entrySet()) {
                if (!(entry.getValue() instanceof IntTag intTag)) {
                    continue;
                }

                switch (entry.getKey()) {
                    case "x" -> x = intTag.getValue();
                    case "y" -> y = intTag.getValue();
                    case "z" -> z = intTag.getValue();
                }

                values.put(entry.getKey(), entry.getValue());
            }

            BlockPosition vec = new BlockPosition(x, y, z);
            tileEntitiesMap.put(vec, values);
        }

        if (log) {
            Bukkit.getLogger().info("Starting paste of " + (width * height * length) + " blocks");
        }

        Map<Vector3i, List<WrapperPlayServerMultiBlockChange.EncodedBlock>> encodedBlocks = new HashMap<>();
        long lastLog = System.currentTimeMillis();

        for (Location location : toReplace) {
            int x = location.getBlockX() - loc.getBlockX();
            int y = location.getBlockY() - loc.getBlockY();
            int z = location.getBlockZ() - loc.getBlockZ();

            if (x < 0 || x >= width || y < 0 || y >= height || z < 0 || z >= length) {
                Location l = new Location(loc.getWorld(), x + loc.getX(), y + loc.getY(), z + loc.getZ());
                BlockUtils.setBlockInNativeDataPalette(l.getWorld(), l.getBlockX(), l.getBlockY(), l.getBlockZ(), 0, (byte) 0);

                Vector3i chunkPosition = new Vector3i(location.getBlockX() >> 4, 0, location.getBlockZ() >> 4);
                List<WrapperPlayServerMultiBlockChange.EncodedBlock> list = encodedBlocks.getOrDefault(chunkPosition, new ArrayList<>());
                list.add(new WrapperPlayServerMultiBlockChange.EncodedBlock(0, location.getBlockX(), location.getBlockY(), location.getBlockZ()));
                encodedBlocks.put(chunkPosition, list);
                continue;
            }

            int index = y * width * length + z * width + x;
            BlockPosition pt = new BlockPosition(x, y, z);
            Location l = new Location(loc.getWorld(), x + loc.getX(), y + loc.getY(), z + loc.getZ());

            byte d = blockData[index];
            Material m = Material.getMaterial(blocks[index]);
            if (m == Material.AIR && !hollow) {
                continue;
            }

            BlockInfo info = defEvent.onPaste(l, new BlockInfo(m, d));
            if (info != null) {
                m = info.material;
                d = info.data;
            }

            if (info != null && info.material == Material.AIR && !hollow) {
                continue;
            }

            if (m == Material.SIGN || m == Material.SIGN_POST || m == Material.WALL_SIGN) {
                Material finalM = m;
                byte finalD = d;
                Bukkit.getScheduler().runTask(BukkitAPI.getPlugin(), () -> {
                    Block b = l.getBlock();
                    b.setTypeIdAndData(finalM.getId(), finalD, false);
                });
            } else {
                BlockUtils.setBlockInNativeDataPalette(l.getWorld(), l.getBlockX(), l.getBlockY(), l.getBlockZ(), m.getId(), d);

                Vector3i chunkPosition = new Vector3i(location.getBlockX() >> 4, 0, location.getBlockZ() >> 4);
                List<WrapperPlayServerMultiBlockChange.EncodedBlock> list = encodedBlocks.getOrDefault(chunkPosition, new ArrayList<>());
                int globalId = (m.getId() << 4) | (d & 15);
                list.add(new WrapperPlayServerMultiBlockChange.EncodedBlock(globalId, location.getBlockX(), location.getBlockY(), location.getBlockZ()));
                encodedBlocks.put(chunkPosition, list);
            }

            if (tileEntitiesMap.containsKey(pt)) {
                CraftWorld cw = ((CraftWorld) l.getWorld());
                TileEntity tileEntity = cw.getHandle().getTileEntity(new BlockPosition(l.getX(), l.getY(), l.getZ()));
                CompoundTag nativeTag = new CompoundTag(tileEntitiesMap.get(pt));

                if (tileEntity != null) {
                    NBTTagCompound tag = (NBTTagCompound) fromNative(nativeTag);
                    tag.set("x", new NBTTagInt(l.getBlockX()));
                    tag.set("y", new NBTTagInt(l.getBlockY()));
                    tag.set("z", new NBTTagInt(l.getBlockZ()));
                    tileEntity.a(tag);
                }
            }

            if (log && System.currentTimeMillis() - lastLog > 10_000) {
                float paste = (float) (x * height * length + y * length + z);
                float total = (float) (width * height * length);
                float progression = paste / total;
                int remaining = Math.round(((total - paste) / paste) * (System.currentTimeMillis() - start) / 1000);
                Bukkit.getLogger().info("Pasting : " + Math.round(100 * progression) + " % " +
                        "(" + remaining + " seconds remaining)");
                lastLog = System.currentTimeMillis();
            }
        }

        Bukkit.getScheduler().runTask(BukkitAPI.getPlugin(), () -> {
            for (Map.Entry<Vector3i, List<WrapperPlayServerMultiBlockChange.EncodedBlock>> entry : encodedBlocks.entrySet()) {
                Vector3i chunkPosition = entry.getKey();
                WrapperPlayServerMultiBlockChange.EncodedBlock[] encodedBlockList = entry.getValue().toArray(new WrapperPlayServerMultiBlockChange.EncodedBlock[0]);

                Chunk chunk = loc.getWorld().getChunkAt(chunkPosition.getX(), chunkPosition.getZ());
                ((CraftChunk) chunk).getHandle().initLighting();
                WrapperPlayServerMultiBlockChange packet = new WrapperPlayServerMultiBlockChange(chunkPosition, false, encodedBlockList);

                for (Player player : loc.getWorld().getPlayers()) {
                    if (player.getLocation().distance(loc) <= Bukkit.getViewDistance() << 4) {
                        PacketEvents.getAPI().getPlayerManager().sendPacket(player, packet);
                    }
                }
            }
        });


        if (log) {
            Bukkit.getLogger().info("Pasted successfully in " + (System.currentTimeMillis() - start) + " milliseconds.");
        }

        defEvent.onPasteEnd(width, length);
    }

    private <T extends Tag> T getChildTag(Map<String, Tag> items, String key, Class<T> expected) throws IllegalArgumentException {
        if (!items.containsKey(key)) {
            throw new IllegalArgumentException("Schematic file is missing a \"" + key + "\" tag");
        }

        Tag tag = items.get(key);
        if (!expected.isInstance(tag)) {
            throw new IllegalArgumentException(key + " tag is not of tag type " + expected.getName());
        }

        return expected.cast(tag);
    }

    private NBTBase fromNative(Tag foreign) {
        if (foreign == null) {
            return null;
        }

        if (foreign instanceof CompoundTag) {
            NBTTagCompound tag = new NBTTagCompound();
            for (Map.Entry<String, Tag> entry : ((CompoundTag) foreign).getValue().entrySet()) {
                tag.set(entry.getKey(), fromNative(entry.getValue()));
            }
            return tag;
        }

        if (foreign instanceof ByteTag byteTag) {
            return new NBTTagByte(byteTag.getValue());
        }

        if (foreign instanceof ByteArrayTag byteArrayTag) {
            return new NBTTagByteArray(byteArrayTag.getValue());
        }

        if (foreign instanceof DoubleTag doubleTag) {
            return new NBTTagDouble(doubleTag.getValue());
        }

        if (foreign instanceof FloatTag floatTag) {
            return new NBTTagFloat(floatTag.getValue());
        }

        if (foreign instanceof IntTag intTag) {
            return new NBTTagInt(intTag.getValue());
        }

        if (foreign instanceof IntArrayTag intArrayTag) {
            return new NBTTagIntArray(intArrayTag.getValue());
        }

        if (foreign instanceof ListTag foreignList) {
            NBTTagList tag = new NBTTagList();
            for (Tag t : foreignList.getValue()) {
                tag.add(fromNative(t));
            }
            return tag;
        }

        if (foreign instanceof LongTag longTag) {
            return new NBTTagLong(longTag.getValue());
        }

        if (foreign instanceof ShortTag shortTag) {
            return new NBTTagShort(shortTag.getValue());
        }

        if (foreign instanceof StringTag stringTag) {
            return new NBTTagString(stringTag.getValue());
        }

        if (foreign instanceof EndTag) {
            try {
                return (NBTBase) this.nbtCreateTagMethod.invoke(null, new Object[]{(byte) 0});
            } catch (Exception e) {
                return null;
            }
        }

        throw new IllegalArgumentException("Don't know how to make NMS " + foreign.getClass().getCanonicalName());
    }

    public static class SchematicEvent {
        public BlockInfo onPaste(Location loc, BlockInfo info) {
            return info;
        }

        public void onPasteEnd(Short width, Short length) {
        }

        public void onFileNotFound() {
        }
    }

    public static class BlockInfo {
        public Material material;
        public byte data;

        public BlockInfo(Material mat, byte data) {
            this.material = mat;
            this.data = data;
        }
    }
}
