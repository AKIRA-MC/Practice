package fr.akiramc.practice.profile.data;

import com.hazelcast.nio.ObjectDataInput;
import com.hazelcast.nio.ObjectDataOutput;
import com.hazelcast.nio.serialization.DataSerializable;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.util.ObjectDataHelper;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.io.IOException;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class ItemData implements DataSerializable {
    private int materialId;
    private int amount;
    private int slot;
    private short data;
    private String customName;

    public ItemStack getItemStack() {
        ItemStack itemStack = new ItemStack(materialId, amount, data);

        if (customName != null) {
            return new ItemBuilder(itemStack).setName(customName).toItemStack();
        }
        return itemStack;
    }

    @Override
    public void writeData(ObjectDataOutput output) throws IOException {
        output.writeInt(materialId);
        output.writeInt(amount);
        output.writeInt(slot);
        output.writeShort(data);

        ObjectDataHelper.writeString(output, customName == null ? "" : customName);
    }

    @Override
    public void readData(ObjectDataInput input) throws IOException {
        this.materialId = input.readInt();
        this.amount = input.readInt();
        this.slot = input.readInt();
        this.data = input.readShort();

        this.customName = ObjectDataHelper.readString(input);
        if (customName.isEmpty()) {
            customName = null;
        }
    }
}
