package fr.akiramc.practice.kit;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Map;

public interface Kit {
    String getName();

    String getName(boolean replace);

    void setName(String name);

    Material getIcon();

    void setIcon(Material icon);

    String getHeadValue();

    void setHeadValue(String headValue);

    short getData();

    void setData(short data);

    ItemStack getIconStack(Player player);

    boolean isRanked();

    void setRanked(boolean ranked);

    boolean isNoHunger();

    void setNoHunger(boolean noHunger);

    boolean isCanCraft();

    void setCanCraft(boolean craft);

    boolean isShowHealth();

    void setShowHealth(boolean showHealth);

    ItemStack[] getItems();

    void setItems(ItemStack[] items);

    ItemStack[] getArmor();

    void setArmor(ItemStack[] armor);

    String getDescription();

    void setDescription(String description);

    int getPlayingSize();

    boolean isNaturalRegen();

    void setNaturalRegen(boolean naturalRegen);

    boolean isQueue();

    void setQueue(boolean queue);

    int getPosition();

    void setPosition(int position);

    Map<Material, Double> getCustomDamages();

    boolean isStartSit();

    int getUnrankedPower();

    boolean isSumo();
}
