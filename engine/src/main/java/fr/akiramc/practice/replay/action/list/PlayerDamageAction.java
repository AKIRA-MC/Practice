package fr.akiramc.practice.replay.action.list;

import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityAnimation;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerHurtAnimation;
import fr.akiramc.bukkit.effect.entity.defaults.EngineHumanFakeEntity;
import fr.akiramc.bukkit.util.nms.access.NMS;
import fr.akiramc.bukkit.util.particle.ParticleEffect;
import fr.akiramc.practice.replay.MatchReplay;
import fr.akiramc.practice.replay.action.IReplayAction;
import lombok.RequiredArgsConstructor;
import org.bukkit.Sound;

import java.util.UUID;

@RequiredArgsConstructor
public class PlayerDamageAction implements IReplayAction {
    private final UUID uniqueId;
    private final boolean sharpness;
    private final boolean critical;

    @Override
    public void tick(MatchReplay replay) {
        EngineHumanFakeEntity entity = replay.getFakeEntities().get(uniqueId);
        if (entity == null) {
            return;
        }

        WrapperPlayServerEntityAnimation animationPacket = new WrapperPlayServerEntityAnimation(entity.getEntityId(), WrapperPlayServerEntityAnimation.EntityAnimationType.HURT);
        NMS.getPlayerAccess().sendPacket(replay.getPlayer(), animationPacket);

        if (replay.getDamageTicks().get(uniqueId) == null || replay.getDamageTicks().get(uniqueId) <= 0) {
            replay.getPlayer().playSound(entity.getLocation(), Sound.HURT_FLESH, 0.5f, 1f);
            replay.getDamageTicks().put(uniqueId, 18 / 2);
        }

        if (sharpness) {
            WrapperPlayServerEntityAnimation animationPacket2 = new WrapperPlayServerEntityAnimation(entity.getEntityId(), WrapperPlayServerEntityAnimation.EntityAnimationType.MAGIC_CRITICAL_HIT);
            NMS.getPlayerAccess().sendPacket(replay.getPlayer(), animationPacket2);
        }

        if (critical) {
            WrapperPlayServerEntityAnimation animationPacket3 = new WrapperPlayServerEntityAnimation(entity.getEntityId(), WrapperPlayServerEntityAnimation.EntityAnimationType.CRITICAL_HIT);
            NMS.getPlayerAccess().sendPacket(replay.getPlayer(), animationPacket3);
        }
    }

    @Override
    public void undo(MatchReplay replay) {
        this.tick(replay);
    }
}
