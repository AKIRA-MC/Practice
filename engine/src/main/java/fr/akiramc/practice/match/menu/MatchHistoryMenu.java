package fr.akiramc.practice.match.menu;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.pagination.normal.PaginatedMenu;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RequiredArgsConstructor
public class MatchHistoryMenu extends PaginatedMenu {
    private final String name;
    private final Collection<UUID> playedMatches;

    @Override
    public String getPrePaginatedTitle(Player p0) {
        return "Historique de " + name;
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player p0) {
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.
                putAll();

        return buttons;
    }
}
