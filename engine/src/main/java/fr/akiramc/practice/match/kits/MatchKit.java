package fr.akiramc.practice.match.kits;

import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.match.kits.advanced.head.AllStarsHeads;
import fr.akiramc.practice.match.kits.advanced.impl.ErenKit;
import fr.akiramc.practice.match.kits.advanced.impl.NatsuKit;
import fr.akiramc.practice.match.kits.impl.*;
import lombok.*;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

@Getter
@RequiredArgsConstructor
public enum MatchKit {
    /* HG Kits */
    NINJA("Ninja", ChatColor.GREEN, "kits.ninja", new ItemStack(Material.EMERALD), NinjaKit.class),
    SCOUT("Scout", ChatColor.AQUA, "kits.scout", new ItemStack(Material.POTION, 1, (byte) 8194), ScoutKit.class),
    SNAIL("Snail", ChatColor.DARK_AQUA, "kits.snail", new ItemStack(Material.SOUL_SAND), SnailKit.class),
    ANCHOR("Anchor", ChatColor.RED, "kits.anchor", new ItemStack(Material.ANVIL), AnchorKit.class),
    MAGMA("Magma", ChatColor.GOLD, "kits.magma", new ItemStack(Material.MAGMA_CREAM), MagmaKit.class),
    VIPER("Viper", ChatColor.DARK_GREEN, "kits.viper", new ItemStack(Material.SPIDER_EYE), ViperKit.class),
    MONK("Monk", ChatColor.YELLOW, "kits.monk", new ItemStack(Material.BLAZE_ROD), MonkKit.class),
    BOXER("Boxer", ChatColor.YELLOW, "kits.boxer", new ItemStack(Material.STONE_SWORD), BoxerKit.class),

    /* AllStar Kits */
    EREN("Eren", ChatColor.RED, "kits.eren", AllStarsHeads.EREN, ErenKit.class),
    NATSU("Natsu", ChatColor.LIGHT_PURPLE, "kits.natsu", AllStarsHeads.NATSU, NatsuKit.class)
    ;

    private final String name;
    private final ChatColor color;
    private final String descriptionKey;
    private final AllStarsHeads head;
    @Getter(value = AccessLevel.NONE)
    private final ItemStack itemStack;
    private final Class<? extends AbstractMatchKit> kitClazz;

    MatchKit(String name, ChatColor color, String descriptionKey, ItemStack itemStack, Class<? extends AbstractMatchKit> kitClazz) {
        this.name = name;
        this.color = color;
        this.descriptionKey = descriptionKey;
        this.itemStack = itemStack;
        this.kitClazz = kitClazz;
        this.head = null;
    }

    MatchKit(String name, ChatColor color, String descriptionKey, AllStarsHeads head, Class<? extends AbstractMatchKit> kitClazz) {
        this.name = name;
        this.color = color;
        this.descriptionKey = descriptionKey;
        this.head = head;
        this.kitClazz = kitClazz;
        this.itemStack = null;
    }

    public ItemStack getItemStack(Player player) {
        return head == null ? itemStack : head.createItemStack(player);
    }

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
