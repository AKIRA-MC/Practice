package fr.akiramc.practice.replay.action.list;

import com.github.retrooper.packetevents.util.Vector3d;
import com.github.retrooper.packetevents.util.Vector3i;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEffect;
import fr.akiramc.bukkit.util.nms.access.NMS;
import fr.akiramc.bukkit.util.particle.ParticleEffect;
import fr.akiramc.practice.replay.MatchReplay;
import fr.akiramc.practice.replay.action.IReplayAction;
import fr.akiramc.practice.replay.action.list.block.GlobalAction;
import lombok.RequiredArgsConstructor;
import net.minecraft.server.v1_8_R3.MathHelper;
import net.minecraft.server.v1_8_R3.World;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.craftbukkit.v1_8_R3.CraftWorld;
import org.bukkit.entity.Player;


@RequiredArgsConstructor
public class PlayerCustomAction implements IReplayAction {
    private final GlobalAction globalAction;
    private final Vector3d vector3d;
    private final double data;

    @Override
    public void tick(MatchReplay replay) {
        Player player = replay.getPlayer();

        Location centerPosition = replay.getPosition().getCenter();
        Vector3d vector3d = new Vector3d(this.vector3d.getX() + centerPosition.getX(), this.vector3d.getY() + centerPosition.getY(),
                this.vector3d.getZ() + centerPosition.getZ());

        if (globalAction == GlobalAction.FINISHED_EATING) {
            Location location = new Location(player.getWorld(), vector3d.getX(), vector3d.getY(), vector3d.getZ());
            World world = ((CraftWorld) location.getWorld()).getHandle();
            player.playSound(location, "random.burp", 0.5F, world.random.nextFloat() * 0.1F + 0.9F);
        }

        if (globalAction == GlobalAction.EXPLOSION) {
            World world = ((CraftWorld) player.getWorld()).getHandle();
            double posX = vector3d.getX();
            double posY = vector3d.getY();
            double posZ = vector3d.getZ();

            player.playSound(player.getLocation(), Sound.EXPLODE, 4.0F, (1.0F + (world.random.nextFloat() - world.random.nextFloat()) * 0.2F) * 0.7F);
            ParticleEffect.EXPLOSION_HUGE.display(0, 0, 0, 1, 1, new Location(player.getWorld(), posX, posY, posZ), player);}

        if (globalAction == GlobalAction.POTION_SPLASH) {
            Vector3i vector3i = new Vector3i((int) vector3d.getX(), (int) vector3d.getY(), (int) vector3d.getZ());
            WrapperPlayServerEffect effect = new WrapperPlayServerEffect(2002, vector3i, (int) data, false);
            NMS.getPlayerAccess().sendPacket(player, effect);
        }
    }

    @Override
    public void undo(MatchReplay replay) {
        this.tick(replay);
    }
}
