package fr.akiramc.practice.kit;

import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.practice.PracticeEngine;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

@Getter
@Setter
public class EngineKit implements Kit {
    private final transient PracticeEngine practiceEngine;

    private String name;
    private Material icon;
    private short data;
    private String description;

    private transient ItemStack iconStack;

    private boolean naturalRegen = false;

    private boolean ranked = false;
    private boolean queue = false;

    private boolean canBeFFA = true;
    private boolean noHunger = false;
    private boolean showHealth = false;
    private ItemStack[] items = new ItemStack[36];
    private ItemStack[] armor = new ItemStack[4];

    public EngineKit() {
        this.practiceEngine = PracticeEngine.getInstance();
    }

    public EngineKit(PracticeEngine practiceEngine, String name, Material icon) {
        this.practiceEngine = practiceEngine;
        this.name = name;
        this.icon = icon;
    }

    @Override
    public ItemStack getIconStack() {
        return new ItemBuilder(this.icon, 1).setDurability(this.data).hideItemFlags().toItemStack();
    }

    @Override
    public int getPlayingSize() {
        return practiceEngine.getMatchHandler().getMatches().stream()
                .filter(match -> match.getKit().equals(this))
                .mapToInt(match -> match.getMatchPlayers().size())
                .sum();
    }
}
