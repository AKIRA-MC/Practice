package fr.akiramc.practice.replay.action.list;

import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityAnimation;
import fr.akiramc.bukkit.effect.entity.defaults.EngineHumanFakeEntity;
import fr.akiramc.bukkit.util.nms.access.NMS;
import fr.akiramc.practice.replay.MatchReplay;
import fr.akiramc.practice.replay.action.IReplayAction;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

@RequiredArgsConstructor
public class PlayerSwingAction implements IReplayAction {
    private final UUID uniqueId;

    @Override
    public void tick(MatchReplay replay) {
        EngineHumanFakeEntity entity = replay.getFakeEntities().get(uniqueId);
        if (entity == null) {
            return;
        }

        WrapperPlayServerEntityAnimation animationPacket = new WrapperPlayServerEntityAnimation(entity.getEntityId(), WrapperPlayServerEntityAnimation.EntityAnimationType.SWING_MAIN_ARM);
        NMS.getPlayerAccess().sendPacket(replay.getPlayer(), animationPacket);
    }

    @Override
    public void undo(MatchReplay replay) {
        tick(replay);
    }
}
