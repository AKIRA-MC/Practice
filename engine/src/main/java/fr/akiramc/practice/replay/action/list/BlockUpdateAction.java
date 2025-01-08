package fr.akiramc.practice.replay.action.list;

import com.github.retrooper.packetevents.util.Vector3i;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerBlockChange;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEffect;
import fr.akiramc.bukkit.util.block.BlockUtils;
import fr.akiramc.bukkit.util.nms.access.NMS;
import fr.akiramc.bukkit.util.particle.ParticleEffect;
import fr.akiramc.practice.replay.MatchReplay;
import fr.akiramc.practice.replay.action.IReplayAction;
import fr.akiramc.practice.replay.action.list.block.BlockAction;
import lombok.RequiredArgsConstructor;
import net.minecraft.server.v1_8_R3.Block;
import net.minecraft.server.v1_8_R3.MathHelper;
import net.minecraft.server.v1_8_R3.World;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.craftbukkit.v1_8_R3.CraftWorld;
import org.bukkit.entity.Player;

@RequiredArgsConstructor
public class BlockUpdateAction implements IReplayAction {
    private final Vector3i position;
    private final int blockId;
    private final byte blockData;
    private final BlockAction blockAction;

    @Override
    public void tick(MatchReplay replay) {
        Player player = replay.getPlayer();
        Location centerPosition = replay.getPosition().getCenter();
        Location bukkitLocation = new Location(player.getWorld(), position.getX() + centerPosition.getBlockX(),
                position.getY() + centerPosition.getBlockY(), position.getZ() + centerPosition.getBlockZ());
        Vector3i position = new Vector3i(bukkitLocation.getBlockX(), bukkitLocation.getBlockY(), bukkitLocation.getBlockZ());
        Material material = blockAction == BlockAction.BREAK ? Material.AIR : Material.getMaterial(blockId);

        if (blockAction == BlockAction.PLACE) {
            Block a = Block.getById(blockId);
            player.playSound(bukkitLocation, a.stepSound.getPlaceSound(), (a.stepSound.getVolume1() + 1.0F) / 2.0F, a.stepSound.getVolume2() * 0.8F);
        } else if (blockAction == BlockAction.BREAK) {
            int realCombinedId = this.blockId + (blockData << 12);
            WrapperPlayServerEffect effect = new WrapperPlayServerEffect(2001, position, realCombinedId, false);
            NMS.getPlayerAccess().sendPacket(player, effect);
        } else if (blockAction == BlockAction.EXPLODE) {
            World world = ((CraftWorld) bukkitLocation.getWorld()).getHandle();

            int posX = position.getX();
            int posY = position.getY();
            int posZ = position.getZ();

            double x = posX + world.random.nextFloat();
            double y = posY + world.random.nextFloat();
            double z = posZ + world.random.nextFloat();
            double deltaX = (x - posX);
            double deltaY = (y - posY);
            double deltaZ = (z - posZ);
            double delta = MathHelper.sqrt(deltaX * deltaX + deltaY * deltaY + deltaZ * deltaZ);

            deltaX /= delta;
            deltaY /= delta;
            deltaZ /= delta;
            double scaleFactor = 0.5D / (delta / 5.0 + 0.1);

            scaleFactor *= world.random.nextFloat() * world.random.nextFloat() + 0.3F;
            deltaX *= scaleFactor;
            deltaY *= scaleFactor;
            deltaZ *= scaleFactor;
            Location location = new Location(player.getWorld(), (x + posX) / 2.0D, (y + posY) / 2.0D, (z + posZ) / 2.0D);
            ParticleEffect.EXPLOSION_NORMAL.display((float) deltaX, (float) deltaY, (float) deltaZ, 0, 0, location, player);
            ParticleEffect.SMOKE_NORMAL.display((float) deltaX, (float) deltaY, (float) deltaZ, 0, 0, location, player);
        } else {
            if (material == Material.COBBLESTONE || material == Material.STONE || material == Material.OBSIDIAN) {
                World world = ((CraftWorld) bukkitLocation.getWorld()).getHandle();
                player.playSound(bukkitLocation, "random.fizz", 0.5F, 2.6F + (world.random.nextFloat() - world.random.nextFloat()) * 0.8F);
            }
        }

        BlockUtils.setBlockInNativeDataPalette(bukkitLocation, material, blockData);
        player.sendBlockChange(bukkitLocation, material, blockData);

        replay.getChangedLocations().add(bukkitLocation);
    }

    @Override
    public void undo(MatchReplay replay) {
        Player player = replay.getPlayer();
        Location centerPosition = replay.getPosition().getCenter();
        Location bukkitLocation = new Location(player.getWorld(), position.getX() + centerPosition.getBlockX(),
                position.getY() + centerPosition.getBlockY(), position.getZ() + centerPosition.getBlockZ());
        Material material = blockAction == BlockAction.BREAK ? Material.getMaterial(blockId) : Material.AIR;

        BlockUtils.setBlockInNativeDataPalette(bukkitLocation, material, blockData);
        player.sendBlockChange(bukkitLocation, material, blockData);

    }
}
