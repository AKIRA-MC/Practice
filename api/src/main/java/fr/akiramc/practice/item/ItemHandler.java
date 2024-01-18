package fr.akiramc.practice.item;

import fr.akiramc.practice.profile.PracticeProfile;
import org.bukkit.inventory.ItemStack;

import java.util.Collection;

public interface ItemHandler {
    Collection<PracticeItem> getItems();

    PracticeItem getItemByItemStack(ItemStack itemStack);

    boolean isApplicable(PracticeItem item, PracticeProfile profile);
}
