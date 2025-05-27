package fr.akiramc.practice.match.command;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.command.annotations.Command;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.match.Match;
import fr.akiramc.practice.match.menu.SpectatorMenu;
import fr.akiramc.practice.profile.EnginePracticeProfile;
import fr.akiramc.practice.profile.PracticeProfile;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;

@RequiredArgsConstructor
public class SpectatorCommand {
    private final PracticeEngine practiceEngine;

    @Command(names = {"follow"})
    public void followCommand(Player sender, @Param(name = "player") Player target) {
        EnginePracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(sender);
        if (!practiceProfile.isInLobby() && !practiceProfile.isSpectating()) {
            sender.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, sender, "match_spectator_cannot_join_ingame", "§cVous ne pouvez pas rejoindre un match en étant en jeu."));
            return;
        }

        if (target.equals(sender)) {
            sender.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, sender, "match_follow_self", "§cVous ne pouvez pas vous suivre vous-même."));
            return;
        }

        EnginePracticeProfile targetProfile = practiceEngine.getProfileHandler().getProfile(target);
        practiceProfile.setFollowingPlayer(targetProfile);

        if (targetProfile.isPlaying()) {
            Match targetMatch = targetProfile.getMatch();
            if (!targetMatch.equals(practiceProfile.getSpectatingMatch())) {
                targetMatch.addSpectator(practiceProfile);
            }
        }

        sender.sendMessage(CC.translate(CC.AKIRA_PREFIX, sender, "follow_player", target.getName()));
    }

    @Command(names = {"unfollow"})
    public void unfollowCommand(Player sender) {
        EnginePracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(sender);
        if (!practiceProfile.isInLobby() && !practiceProfile.isSpectating()) {
            sender.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, sender, "match_spectator_cannot_join_ingame", "§cVous ne pouvez pas rejoindre un match en étant en jeu."));
            return;
        }

        if (practiceProfile.getFollowingPlayer() == null) {
            sender.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, sender, "match_follow_no_player", "§cVous ne suivez aucun joueur."));
            return;
        }

        sender.sendMessage(CC.translate(CC.AKIRA_PREFIX, sender, "unfollowed_player", practiceProfile.getFollowingPlayer().getName()));
        practiceProfile.setFollowingPlayer(null);
    }

    @Command(names = {"spec", "spectator", "spectate"})
    public void spectatorCommand(Player sender, @Param(name = "player", baseValue = "self") Player target) {
        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(sender);
        if (!practiceProfile.isInLobby() && !practiceProfile.isSpectating()) {
            sender.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, sender, "match_spectator_cannot_join_ingame", "§cVous ne pouvez pas rejoindre un match en étant en jeu."));
            return;
        }

        if (target.equals(sender)) {
            if (!practiceProfile.isSpectating()) {
                sender.sendMessage(CC.usage("spec", "<joueur>"));
                return;
            }
            sender.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, sender, "match_spectator_left_mode", "§cVous avez quitté le mode §4spectateur§c."));
            practiceProfile.getSpectatingMatch().removeSpectator(practiceProfile, false);
            return;
        }

        PracticeProfile targetProfile = practiceEngine.getProfileHandler().getProfile(target);
        if (!targetProfile.isPlaying()) {
            sender.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, sender, "match_spectator_player_not_ingame", "§cCe joueur n'est pas en jeu."));
            return;
        }

        if (practiceProfile.isPlaying()) {
            sender.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, sender, "match_spectator_cannot_spectate_while_ingame", "§cVous ne pouvez pas être en jeu ou en groupe pour regarder un match."));
            return;
        }

        if (practiceProfile.isSpectating() && practiceProfile.getSpectatingMatch().equals(targetProfile.getMatch())) {
            practiceProfile.getSpectatingMatch().removeSpectator(practiceProfile, false);
            return;
        }

        Match targetMatch = targetProfile.getMatch();
        if (targetMatch == null) {
            sender.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, sender, "match_spectator_player_not_ingame", "§cCe joueur n'est pas en jeu."));
            return;
        }

        if (practiceProfile.isSpectating()) {
            Match spectatingMatch = practiceProfile.getSpectatingMatch();
            spectatingMatch.removeSpectator(practiceProfile, true);
        }

        targetMatch.addSpectator(practiceProfile);
    }

    @Command(names = {"currentmatches", "matches"})
    public void matchesCommand(Player player) {
        BukkitAPI.getMenuHandler().openMenu(player, new SpectatorMenu(practiceEngine));
    }
}
