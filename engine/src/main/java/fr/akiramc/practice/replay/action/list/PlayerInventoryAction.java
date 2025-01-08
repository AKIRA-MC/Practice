package fr.akiramc.practice.replay.action.list;

import com.github.retrooper.packetevents.protocol.player.EquipmentSlot;
import fr.akiramc.bukkit.effect.entity.defaults.EngineHumanFakeEntity;
import fr.akiramc.practice.replay.MatchReplay;
import fr.akiramc.practice.replay.action.IReplayAction;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;

import java.util.UUID;

@Getter
@RequiredArgsConstructor
public class PlayerInventoryAction implements IReplayAction {
    private final UUID uniqueId;
    private final EquipmentSlot slot;
    private final Material material;
    private final byte data;
    private final boolean enchanted;

    @Override
    public void tick(MatchReplay replay) {
        EngineHumanFakeEntity entity = replay.getFakeEntities().get(uniqueId);
        if (entity == null) {
            return;
        }

        ItemStack itemStack = new ItemStack(material, 1, data);
        if (enchanted) {
            itemStack.addEnchantment(Enchantment.DURABILITY, 1);
        }
        entity.setEquipment(slot, itemStack);
    }

    @Override
    public void undo(MatchReplay replay) {
        this.tick(replay);
    }
}
