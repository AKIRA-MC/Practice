package fr.akiramc.practice.item;

import fr.akiramc.practice.profile.PracticeProfile;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Collection;

public interface ItemHandler {
    Collection<PracticeItem> getItems();

    <T extends PracticeItem> T getItem(Class<T> itemClass);

    PracticeItem getItemByItemStack(PracticeProfile profile, Player player, ItemStack itemStack);

    boolean isApplicable(PracticeItem item, PracticeProfile profile);
}
