package fr.akiramc.practice.match.menu;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.pagination.small.SmallPaginatedMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.practice.match.EngineMatchPlayer;
import fr.akiramc.practice.match.MatchPlayer;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.tuple.Pair;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;

import java.text.DecimalFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
public class MatchOverviewPlayerDamageMenu extends SmallPaginatedMenu {

    private final MatchPlayer matchPlayer;
    private final Menu oldMenu;

    @Override
    public String getPrePaginatedTitle(Player player) {
        return CC.translateOrDefault(player, "match_overview_player_damage_menu_title", "Match Damage Overview");
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        EngineMatchPlayer engineMatchPlayer = (EngineMatchPlayer) matchPlayer;
        Map<Integer, Button> buttons = new HashMap<>();



        return buttons;
    }

    @Override
    public Menu getOldMenu() {
        return oldMenu;
    }
}
