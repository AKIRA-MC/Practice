package fr.akiramc.practice.profile.command;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.command.annotations.Command;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.menu.defaults.ConfirmationMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.profile.data.EngineProfileData;
import fr.akiramc.shared.API;
import fr.akiramc.shared.rank.RankWeight;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;

import java.util.UUID;

@RequiredArgsConstructor
public class ProfileCommand {
    private final PracticeEngine practiceEngine;

    @Command(names = "elorecalculation", weight = RankWeight.ADMIN)
    public void startEloRecalculation(Player sender) {
        BukkitAPI.getMenuHandler().openMenu(sender, new ConfirmationMenu("Elo Recalculation", null, null,
                player -> practiceEngine.getMatchHandler().getEloRecalculationProcess().start()));
    }

    @Command(names = "forcestatsreset", weight = RankWeight.RESP, async = true)
    public void forceStatsResetCommand(Player sender, @Param(name = "joueur", completePlayers = true) String target,
                                       @Param(name = "reset") boolean reset) {
        UUID targetUUID = API.getProfileHandler().getUniqueId(target);
        if (targetUUID == null) {
            sender.sendMessage(CC.error("Le joueur §4" + target + "§c n'existe pas."));
            return;
        }

        EngineProfileData profileData = (EngineProfileData) practiceEngine.getProfileHandler().loadProfileData(targetUUID);
        profileData.setStatsReset(reset);
        practiceEngine.getProfileHandler().saveProfileData(profileData);

        if (reset) {
            sender.sendMessage(CC.prefix("Les statistiques de §a" + profileData.getName() + "§f seront réinitialisées lors " +
                    "de l'elo recalculation."));
        } else {
            sender.sendMessage(CC.prefix("Les statistiques de §a" + profileData.getName() + "§f ne seront pas réinitialisées lors " +
                    "de l'elo recalculation."));
        }
    }
}
