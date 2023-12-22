package fr.akiramc.practice.item;

import fr.akiramc.practice.profile.PracticeProfile;
import org.bukkit.inventory.ItemStack;

import java.util.Collection;

public interface ItemHandler {
    Collection<Item> getItems();

    Item getItemByItemStack(ItemStack itemStack);

    boolean isApplicable(Item item, PracticeProfile profile);
}
