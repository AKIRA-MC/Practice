package fr.akiramc.practice.kit;

import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.match.kits.MatchKit;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Getter
@Setter
public class EngineKit implements Kit {
    private final transient PracticeEngine practiceEngine;

    private String name;
    private Material icon;
    private short data;
    private String headValue = "none";
    private String description;

    private boolean naturalRegen = false;

    private boolean ranked = false;
    private boolean queue = false;

    private boolean canCraft = false;
    private boolean canBeFFA = true;
    private boolean noHunger = false;
    private boolean showHealth = false;
    private boolean obsidianKill = false;
    private ItemStack[] items = new ItemStack[36];
    private ItemStack[] armor = new ItemStack[4];

    private int position = -1;

    private boolean removeStartSit = false;

    private final Map<Material, Double> customDamages = new HashMap<>();

    private final List<MatchKit> kits = new ArrayList<>();

    private List<PotionEffect> potionEffects = new ArrayList<>();

    private int maxMatchMinutes = 5 * 60;

    private String knockbackProfile = "vanilla";

    private int unrankedPower = 0;

    private transient boolean sumo = false;

    public EngineKit() {
        this.practiceEngine = PracticeEngine.getInstance();
    }

    public EngineKit(PracticeEngine practiceEngine, String name, Material icon) {
        this.practiceEngine = practiceEngine;
        this.name = name;
        this.icon = icon;
    }

    @Override
    public boolean isStartSit() {
        return !this.removeStartSit;
    }

    @Override
    public ItemStack getIconStack(Player player) {
        if (!this.headValue.isEmpty() && !this.headValue.equals("none")) {
            try {
                return Heads.valueOf(this.headValue).createItemStack(player);
            } catch (Exception ignored) {
            }
        }

        return new ItemBuilder(this.icon, 1).setDurability(this.data).toItemStack();
    }

    @Override
    public int getPlayingSize() {
        return practiceEngine.getMatchHandler().getMatches().stream()
                .filter(match -> match.getKit().equals(this))
                .mapToInt(match -> match.getMatchPlayers().size())
                .sum();
    }

    @Override
    public String getName() {
        return getName(true);
    }

    @Override
    public String getName(boolean replace) {
        return replace ? name.replace("-", " ") : name;
    }

}
