package fr.akiramc.practice.kit;

import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.practice.Practice;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

@Getter
@Setter
public class EngineKit implements Kit {
    private String name;
    private Material icon;
    private short data;
    private String description;

    private transient ItemStack iconStack;

    private boolean ranked = false;
    private boolean noHunger = false;
    private boolean showHealth = false;
    private ItemStack[] items = new ItemStack[36];
    private ItemStack[] armor = new ItemStack[4];

    public EngineKit(String name, Material icon) {
        this.name = name;
        this.icon = icon;
    }

    @Override
    public ItemStack getIconStack() {
        return new ItemBuilder(this.icon, 1).setDurability(this.data).hideItemFlags().toItemStack();
    }

    @Override
    public int getPlayingSize() {
        return Practice.getMatchHandler().getMatches().stream()
                .filter(match -> match.getKit().equals(this))
                .mapToInt(match -> match.getMatchPlayers().size())
                .sum();
    }
}
