package fr.akiramc.practice.profile.data.statistics;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

@Getter
@RequiredArgsConstructor
public enum EloRank {
    SILVER(Integer.MIN_VALUE, 1499, ChatColor.GRAY, ChatColor.DARK_GRAY, "Silver", null),
    GOLD(1500, 1599, ChatColor.GOLD, ChatColor.GOLD, "Gold", new ItemStack(Material.GOLD_INGOT)),
    PLATINIUM(1600, 1699, ChatColor.WHITE, ChatColor.GRAY, "Platinium", new ItemStack(Material.IRON_INGOT)),
    EMERALD(1700, 1799, ChatColor.GREEN, ChatColor.DARK_GREEN, "Emerald", new ItemStack(Material.EMERALD)),
    SAPPHIRE(1800, 1899, ChatColor.BLUE, ChatColor.DARK_BLUE, "Sapphire", new ItemStack(Material.INK_SACK, 1, (short) 4)),
    DIAMOND(1900, 1999, ChatColor.AQUA, ChatColor.BLUE, "Diamond", new ItemStack(Material.DIAMOND)),
    MASTER(2000, 2099, ChatColor.DARK_PURPLE, ChatColor.DARK_PURPLE, "Master", new ItemStack(Material.GOLDEN_APPLE)),
    GRANDMASTER(2100, 2199, ChatColor.RED, ChatColor.DARK_RED, "Grandmaster", new ItemStack(Material.INK_SACK, 1, (short) 1)),
    CHALLENGER(2200, Integer.MAX_VALUE, ChatColor.DARK_RED, ChatColor.DARK_RED, "Challenger", new ItemStack(Material.NETHER_STAR));

    private final int minElo;
    private final int maxElo;
    private final ChatColor color;
    private final ChatColor darkColor;
    private final String name;
    private final ItemStack itemStack;

    public static EloRank getRank(int elo) {
        EloRank rank = null;
        for (EloRank eloRank : values()) {
            if (elo >= eloRank.getMinElo() && elo <= eloRank.getMaxElo()) {
                rank = eloRank;
            }
        }
        return rank;
    }

    public ItemStack getItemStack() {
        return itemStack == null ? null : itemStack.clone();
    }

    public String getFullName() {
        return this.color + this.name;
    }
}
