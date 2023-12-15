package fr.akiramc.practice.profile.data;

import fr.akiramc.bukkit.util.item.ItemBuilder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

@Getter
@RequiredArgsConstructor
public class ItemData {
    private final int materialId;
    private final int amount;
    private final int slot;
    private final short data;
    private final String customName;

    public ItemStack getItemStack() {
        ItemStack itemStack = new ItemStack(materialId, amount, data);

        if (customName != null) {
            return new ItemBuilder(itemStack).setName(customName).toItemStack();
        }
        return itemStack;
    }
}
