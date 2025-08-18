package fr.akiramc.practice.profile.cosmetics;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.DyeColor;

@Getter
@RequiredArgsConstructor
public enum BlockTrail {
    WHITE(DyeColor.WHITE, "§fWhite", 2000),
    GRAY(DyeColor.GRAY, "§7Gray", 2000),
    ORANGE(DyeColor.ORANGE, "§6Orange", 2500),
    MAGENTA(DyeColor.MAGENTA, "§dMagenta", 2500),
    LIGHT_BLUE(DyeColor.LIGHT_BLUE, "§bLight Blue", 2500),
    YELLOW(DyeColor.YELLOW, "§eYellow", 2500),
    LIME(DyeColor.LIME, "§aLime", 2500),
    PINK(DyeColor.PINK, "§dPink", 2500),
    CYAN(DyeColor.CYAN, "§3Cyan", 3000),
    PURPLE(DyeColor.PURPLE, "§5Purple", 3000),
    BLUE(DyeColor.BLUE, "§9Blue", 3000),
    BROWN(DyeColor.BROWN, "§8Brown", 3000),
    GREEN(DyeColor.GREEN, "§2Green", 3000),
    RED(DyeColor.RED, "§cRed", 3000),
    BLACK(DyeColor.BLACK, "§0Black", 3000),
    RAINBOW(null, "§l§cR§6A§eI§aN§bB§9O§dW", 7500);

    private final DyeColor color;
    private final String name;
    private final int cost;
}
