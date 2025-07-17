package fr.akiramc.practice.item.list;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.item.ItemState;
import fr.akiramc.practice.item.PracticeItem;
import fr.akiramc.practice.leaderboard.EngineLeaderboardHandler;
import fr.akiramc.practice.leaderboard.menu.LeaderboardsMenu;
import fr.akiramc.practice.profile.PracticeProfile;
import fr.akiramc.shared.profile.practice.PracticeSeason;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.List;

@RequiredArgsConstructor
public class LeaderboardsPracticeItem implements PracticeItem {
    private final PracticeEngine practiceEngine;

    @Override
    public Material getMaterial() {
        return Material.ITEM_FRAME;
    }

    @Override
    public String getName(PracticeProfile profile, Player player) {
        return "§c§lLeaderboards";
    }

    @Override
    public void onClick(PracticeProfile profile, Player player) {
        EngineLeaderboardHandler leaderboardHandler = practiceEngine.getLeaderboardHandler();
        PracticeSeason currentSeason = practiceEngine.getSeasonHandler().getCurrentSeason();
        BukkitAPI.getMenuHandler().openMenu(player, new LeaderboardsMenu(practiceEngine, currentSeason, leaderboardHandler, true));
    }

    @Override
    public int getSlot(PracticeProfile profile, Player player) {
        return 8;
    }

    @Override
    public Collection<ItemState> getStates() {
        return List.of(ItemState.NORMAL);
    }
}
