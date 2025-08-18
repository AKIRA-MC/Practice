package fr.akiramc.practice.profile.menu.cosmetics;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

@Getter
@RequiredArgsConstructor
public enum CosmeticType {
    KILL_EFFECTS("cosmetics_kill_effects", new ItemStack(Material.DIAMOND_SWORD), 11),
    PETS("cosmetics_pets", new ItemStack(Material.MONSTER_EGG, 1, (short) 90), 6),
    BLOCK_TRAILS("cosmetics_blocktrails", new ItemStack(Material.STAINED_GLASS, 1, (short) 5), 5);

    private final String keyName;
    private final ItemStack itemStack;
    private final int glassData;
}
