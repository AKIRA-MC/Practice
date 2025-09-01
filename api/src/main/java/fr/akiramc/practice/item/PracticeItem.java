package fr.akiramc.practice.item;

import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.practice.profile.PracticeProfile;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Collection;

public interface PracticeItem {
    default ItemStack getItemStack(PracticeProfile profile, Player player) {
        String name = getName(profile, player);
        if (name == null) {
            return null;
        }

        ItemBuilder itemBuilder = new ItemBuilder(getMaterial()).setDurability(getData());
        setCoolName(itemBuilder, player, name);
        if (hasGlow()) {
            itemBuilder.addEnchant(Enchantment.DURABILITY, 1);
        }

        return itemBuilder.toItemStack();
    }

    default void setCoolName(ItemBuilder itemBuilder, Player player, String name) {
        itemBuilder.setName(name + CC.translate(player, "right_click"));
    }

    default boolean isHead() {
        return false;
    }

    Material getMaterial();

    default int getData() {
        return 0;
    }

    default boolean hasGlow() {
        return false;
    }

    String getName(PracticeProfile profile, Player player);

    void onClick(PracticeProfile profile, Player player);

    int getSlot(PracticeProfile profile, Player player);

    Collection<ItemState> getStates();
}
