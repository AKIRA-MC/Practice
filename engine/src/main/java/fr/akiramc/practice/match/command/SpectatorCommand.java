package fr.akiramc.practice.match.command;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.command.annotations.Command;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.match.Match;
import fr.akiramc.practice.match.menu.SpectatorMenu;
import fr.akiramc.practice.profile.PracticeProfile;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;

@RequiredArgsConstructor
public class SpectatorCommand {
    private final PracticeEngine practiceEngine;

    @Command(names = {"spec", "spectator"})
    public void spectatorCommand(Player sender, @Param(name = "player", baseValue = "self") Player target) {
        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(sender);
        if (!practiceProfile.isInLobby() && !practiceProfile.isSpectating()) {
            sender.sendMessage(CC.error("Vous ne pouvez pas rejoindre un match en étant en jeu."));
            return;
        }

        if (target.equals(sender)) {
            if (!practiceProfile.isSpectating()) {
                sender.sendMessage(CC.usage("spec", "<joueur>"));
                return;
            }
            sender.sendMessage(CC.error("Vous avez quitté le mode §4spectateur§c."));
            practiceProfile.getSpectatingMatch().removeSpectator(practiceProfile, false);
            return;
        }

        PracticeProfile targetProfile = practiceEngine.getProfileHandler().getProfile(target);
        if (!targetProfile.isPlaying()) {
            sender.sendMessage(CC.error("Ce joueur n'est pas en jeu."));
            return;
        }

        if (practiceProfile.isPlaying()) {
            sender.sendMessage(CC.error("Vous ne pouvez pas être en jeu ou en groupe pour regarder un match."));
            return;
        }

        if (practiceProfile.isSpectating() && practiceProfile.getSpectatingMatch().equals(targetProfile.getMatch())) {
            practiceProfile.getSpectatingMatch().removeSpectator(practiceProfile, false);
            return;
        }

        Match targetMatch = targetProfile.getMatch();
        if (targetMatch == null) {
            sender.sendMessage(CC.error("Ce joueur n'est pas en jeu."));
            return;
        }

        if (practiceProfile.isSpectating()) {
            Match spectatingMatch = practiceProfile.getSpectatingMatch();
            spectatingMatch.removeSpectator(practiceProfile, true);
        }

        targetMatch.addSpectator(practiceProfile);
    }

    @Command(names = "matches")
    public void matchesCommand(Player player) {
        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player);
        if (!practiceProfile.isInLobby() && !practiceProfile.isSpectating()) {
            player.sendMessage(CC.error("Vous ne pouvez pas rejoindre un match en étant en jeu."));
            return;
        }

        BukkitAPI.getMenuHandler().openMenu(player, new SpectatorMenu(practiceEngine));
    }
}
