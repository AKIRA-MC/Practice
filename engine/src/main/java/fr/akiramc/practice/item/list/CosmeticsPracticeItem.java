package fr.akiramc.practice.item.list;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.item.ItemState;
import fr.akiramc.practice.item.PracticeItem;
import fr.akiramc.practice.profile.EnginePracticeProfile;
import fr.akiramc.practice.profile.PracticeProfile;
import fr.akiramc.practice.profile.menu.cosmetics.CosmeticsMenu;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Collection;
import java.util.List;

@RequiredArgsConstructor
public class CosmeticsPracticeItem implements PracticeItem {
    private final PracticeEngine practiceEngine;

    @Override
    public Material getMaterial() {
        return null;
    }

    @Override
    public ItemStack getItemStack(PracticeProfile profile, Player player) {
        String name = getName(profile, player);
        if (name == null) {
            return null;
        }

        ItemBuilder itemBuilder = new ItemBuilder(Heads.CHEST.createItemStack(player));
        setCoolName(itemBuilder, player, name);
        return itemBuilder.hideItemFlags().toItemStack();
    }

    @Override
    public boolean isHead() {
        return true;
    }

    @Override
    public String getName(PracticeProfile profile, Player player) {
        return "§6§l" + CC.translate(player, "item_cosmetics");
    }

    @Override
    public boolean hasGlow() {
        return true;
    }

    @Override
    public void onClick(PracticeProfile profile, Player player) {
        EnginePracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player);
        BukkitAPI.getMenuHandler().openMenu(player, new CosmeticsMenu(practiceEngine, practiceProfile.getSelectedCosmeticType()));
    }

    @Override
    public int getSlot(PracticeProfile profile, Player player) {
        return 4;
    }

    @Override
    public Collection<ItemState> getStates() {
        return List.of(ItemState.PARTY, ItemState.NORMAL);
    }
}
