package fr.akiramc.practice.item;

import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.practice.profile.PracticeProfile;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Collection;

public interface PracticeItem {
    default ItemStack getItemStack() {
        ItemBuilder itemBuilder = new ItemBuilder(getMaterial()).setDurability(getData()).setCoolName(getName());

        if (hasGlow()) {
            itemBuilder.addEnchant(Enchantment.DURABILITY, 1);
        }

        return itemBuilder.hideItemFlags().toItemStack();
    }

    Material getMaterial();

    default int getData() {
        return 0;
    }

    default boolean hasGlow() {
        return false;
    }

    String getName();

    void onClick(PracticeProfile profile, Player player);

    int getSlot(PracticeProfile profile, Player player);

    Collection<ItemState> getStates();
}
