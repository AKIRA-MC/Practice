package fr.akiramc.practice.kit.menu;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.button.DisplayButton;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.kit.Kit;
import fr.akiramc.practice.season.Season;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;

public abstract class RankedKitMenu extends AbstractKitMenu {
    public RankedKitMenu(PracticeEngine practiceEngine) {
        super(practiceEngine);
    }

    @Override
    public Map<Integer, Button> getButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        Season season = practiceEngine.getSeasonHandler().getCurrentSeason();
        int i = 1;
        int j = 10;
        for (Kit kit : season.getKits()) {
            if (kit.isRanked()) {
                buttons.put(i, new KitButton(kit));
                i++;
            } else {
                buttons.put(j, new KitButton(kit));
                j++;
            }
        }

        buttons.put(0, new DisplayButton(new ItemBuilder(Material.STAINED_GLASS_PANE).setDurability(5).setName("§aGlobal").setLore(
                "§fRegroupe tous les kits qui comptent",
                "§fdans le classement §aglobal§f."
        ).toItemStack()));
        buttons.put(9, new DisplayButton(new ItemBuilder(Material.STAINED_GLASS_PANE).setDurability(7).setName("§7Ranked").setLore(
                "§fRegroupe tous les kits qui ont un ",
                "§7classement§f mais qui ne comptent pas",
                "§fdans le classement §7global§f."
        ).toItemStack()));

        return buttons;
    }

    @Override
    public boolean isShowKitPlayers() {
        return false;
    }
}
