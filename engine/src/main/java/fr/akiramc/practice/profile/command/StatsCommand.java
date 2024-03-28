package fr.akiramc.practice.profile.command;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.command.annotations.Command;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.profile.EngineProfileHandler;
import fr.akiramc.practice.profile.data.ProfileData;
import fr.akiramc.practice.profile.menu.PracticeStatsMenu;
import fr.akiramc.practice.season.Season;
import fr.akiramc.shared.API;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;

import java.util.UUID;

@RequiredArgsConstructor
public class StatsCommand {
    private final PracticeEngine practiceEngine;
    private final EngineProfileHandler profileHandler;

    @Command(names = {"stats"}, async = true)
    public void showStats(Player player, @Param(name = "player", baseValue = "self", completePlayers = true) String searchName) {
        UUID target;
        if (!searchName.equalsIgnoreCase("self")) {
            target = API.getProfileHandler().getUniqueId(searchName);

            if (target == null) {
                player.sendMessage(CC.error("Ce joueur n'existe pas."));
                return;
            }
        } else {
            target = player.getUniqueId();
        }

        if (target == null) {
            player.sendMessage(CC.error("Ce joueur n'existe pas."));
            return;
        }

        ProfileData profileData = profileHandler.loadProfileData(target);
        if (profileData == null) {
            player.sendMessage(CC.error("Ce joueur n'existe pas."));
            return;
        }

        Season currentSeason = practiceEngine.getSeasonHandler().getCurrentSeason();
        BukkitAPI.getMenuHandler().openMenu(player, new PracticeStatsMenu(null, practiceEngine, profileData, currentSeason));
    }
}
