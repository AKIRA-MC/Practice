package fr.akiramc.practice.match.kits;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

@Getter
@RequiredArgsConstructor
public enum MatchKit {
    NINJA("Ninja", ChatColor.GREEN, "kits.ninja", new ItemStack(Material.EMERALD)),
    SCOUT("Scout", ChatColor.AQUA, "kits.scout", new ItemStack(Material.POTION, 1, (byte) 8194)),
    SNAIL("Snail", ChatColor.DARK_AQUA, "kits.snail", new ItemStack(Material.SOUL_SAND)),
    ANCHOR("Anchor", ChatColor.RED, "kits.anchor", new ItemStack(Material.ANVIL)),
    MAGMA("Magma", ChatColor.GOLD, "kits.magma", new ItemStack(Material.MAGMA_CREAM));

    private final String name;
    private final ChatColor color;
    private final String descriptionKey;
    private final ItemStack itemStack;
}
