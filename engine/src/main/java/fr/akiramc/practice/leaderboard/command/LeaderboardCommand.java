package fr.akiramc.practice.leaderboard.command;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.command.annotations.Command;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.leaderboard.EngineLeaderboardHandler;
import fr.akiramc.practice.leaderboard.menu.LeaderboardsMenu;
import fr.akiramc.shared.profile.practice.PracticeSeason;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;

@RequiredArgsConstructor
public class LeaderboardCommand {
    private final PracticeEngine practiceEngine;
    private final EngineLeaderboardHandler leaderboardHandler;

    @Command(names = {"leaderboard", "leaderboards", "lb"})
    public void leaderboardCommand(Player sender) {
        PracticeSeason currentSeason = practiceEngine.getSeasonHandler().getCurrentSeason();

        BukkitAPI.getMenuHandler().openMenu(sender, new LeaderboardsMenu(practiceEngine, currentSeason, leaderboardHandler, false));
    }
}
