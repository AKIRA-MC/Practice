package fr.akiramc.practice.profile.data.statistics;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public enum EloRank {
    SILVER(Integer.MIN_VALUE, 1499, ChatColor.GRAY, "Silver", null),
    GOLD(1500, 1599, ChatColor.GOLD, "Gold", new ItemStack(Material.GOLD_INGOT)),
    PLATINIUM(1600, 1699, ChatColor.WHITE, "Platinium", new ItemStack(Material.IRON_INGOT)),
    EMERALD(1700, 1799, ChatColor.GREEN, "Emerald", new ItemStack(Material.EMERALD)),
    SAPPHIRE(1800, 1899, ChatColor.BLUE, "Sapphire", new ItemStack(Material.INK_SACK, 1, (short) 4)),
    DIAMOND(1900, 1999, ChatColor.AQUA, "Diamond", new ItemStack(Material.DIAMOND)),
    NETHERITE(2000, 2099, ChatColor.DARK_PURPLE, "Netherite", new ItemStack(Material.EYE_OF_ENDER)),
    MASTER(2100, 2199, ChatColor.RED, "Master", new ItemStack(Material.INK_SACK, 1, (short) 1)),
    GRANDMASTER(2200, Integer.MAX_VALUE, ChatColor.DARK_RED, "Grandmaster", new ItemStack(Material.NETHER_STAR));

    private final int minElo;
    private final int maxElo;
    private final ChatColor color;
    private final String name;
    private final ItemStack itemStack;

    EloRank(int minElo, int maxElo, ChatColor color, String name, ItemStack itemStack) {
        this.minElo = minElo;
        this.maxElo = maxElo;
        this.color = color;
        this.name = name;
        this.itemStack = itemStack;
    }

    public static EloRank getRank(int elo) {
        EloRank rank = null;
        for (EloRank eloRank : values()) {
            if (elo >= eloRank.getMinElo() && elo <= eloRank.getMaxElo()) {
                rank = eloRank;
            }
        }
        return rank;
    }

    public int getMinElo() {
        return minElo;
    }

    public int getMaxElo() {
        return maxElo;
    }

    public ChatColor getColor() {
        return color;
    }

    public String getName() {
        return name;
    }

    public ItemStack getItemStack() {
        return itemStack == null ? null : itemStack.clone();
    }

    public String getFullName() {
        return this.color + this.name;
    }
}
