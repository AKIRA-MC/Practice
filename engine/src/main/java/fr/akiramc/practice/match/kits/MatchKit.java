package fr.akiramc.practice.match.kits;

import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.match.kits.impl.hg.*;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.SneakyThrows;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

@Getter
@RequiredArgsConstructor
public enum MatchKit {
    NINJA("Ninja", ChatColor.GREEN, "kits.ninja", new ItemStack(Material.EMERALD), NinjaKit.class),
    SCOUT("Scout", ChatColor.AQUA, "kits.scout", new ItemStack(Material.POTION, 1, (byte) 8194), ScoutKit.class),
    SNAIL("Snail", ChatColor.DARK_AQUA, "kits.snail", new ItemStack(Material.SOUL_SAND), SnailKit.class),
    ANCHOR("Anchor", ChatColor.RED, "kits.anchor", new ItemStack(Material.ANVIL), AnchorKit.class),
    MAGMA("Magma", ChatColor.GOLD, "kits.magma", new ItemStack(Material.MAGMA_CREAM), MagmaKit.class),
    VIPER("Viper", ChatColor.DARK_GREEN, "kits.viper", new ItemStack(Material.SPIDER_EYE), ViperKit.class),
    MONK("Monk", ChatColor.YELLOW, "kits.monk", new ItemStack(Material.BLAZE_ROD), MonkKit.class),
    BOXER("Boxer", ChatColor.YELLOW, "kits.boxer", new ItemStack(Material.STONE_SWORD), BoxerKit.class);

    private final String name;
    private final ChatColor color;
    private final String descriptionKey;
    private final ItemStack itemStack;
    private final Class<? extends AbstractMatchKit> kitClazz;

    @Setter
    private AbstractMatchKit kit;

    @SneakyThrows
    public static void initKits(PracticeEngine practiceEngine) {
        for (MatchKit kit : values()) {
            if (kit.getKitClazz() != null) {
                kit.setKit(kit.getKitClazz().getConstructor(PracticeEngine.class).newInstance(practiceEngine));
            }
        }
    }
}
