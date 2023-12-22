package fr.akiramc.practice.duel.command;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.command.annotations.Command;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.practice.arena.EngineArenaPosition;
import fr.akiramc.practice.duel.EngineDuelHandler;
import fr.akiramc.practice.duel.EngineDuelRequest;
import fr.akiramc.practice.duel.menu.DuelKitMenu;
import fr.akiramc.practice.match.EngineMatch;
import fr.akiramc.practice.match.EngineMatchPlayer;
import fr.akiramc.practice.match.EngineMatchTeam;
import fr.akiramc.practice.profile.EnginePracticeProfile;
import fr.akiramc.practice.profile.PracticeProfile;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;

@RequiredArgsConstructor
public class DuelCommand {
    private final EngineDuelHandler duelHandler;

    @Command(names = "duel", description = "Duel un joueur")
    public void duelPlayer(Player sender, @Param(name = "joueur") Player target) {
        PracticeProfile profile = duelHandler.getPracticeEngine().getProfileHandler().getProfile(sender);
        PracticeProfile targetProfile = duelHandler.getPracticeEngine().getProfileHandler().getProfile(target);

        if (target.equals(sender)) {
            sender.sendMessage(CC.error("Vous ne pouvez pas vous défier vous même."));
            return;
        }

        if (!duelHandler.isValid(sender, target, true)) {
            return;
        }

        if (targetProfile.isInParty()) {
            // todo set the target profile to the party leader
        }

        if (profile.isInParty()) {
            // todo if the profile is in a party but not the leader he can't duel
        }

        BukkitAPI.getMenuHandler().openMenu(sender, new DuelKitMenu(null, target));
    }

    @Command(names = "accept", description = "Accepte une demande de duel")
    public void acceptDuel(Player sender, @Param(name = "joueur") Player target) {
        EnginePracticeProfile profile = duelHandler.getPracticeEngine().getProfileHandler().getProfile(sender);
        EnginePracticeProfile targetProfile = duelHandler.getPracticeEngine().getProfileHandler().getProfile(target);

        if (!duelHandler.isValid(sender, target, false)) {
            return;
        }

        EngineDuelRequest duelRequest = profile.getDuelRequest(targetProfile.getUniqueId());
        if (duelRequest == null) {
            sender.sendMessage(CC.error("Vous n'avez pas reçu de demande de duel de la part de ce joueur."));
            return;
        }

        EngineArenaPosition arenaPosition = duelRequest.getArena().getFreePosition();

        if (arenaPosition == null) {
            sender.sendMessage(CC.error("Il n'y a plus de place dans cette arène."));
            return;
        }

        EngineMatch match = new EngineMatch(duelRequest.getKit(), duelRequest.getArena(), arenaPosition, false, false);

        EngineMatchTeam teamA = new EngineMatchTeam(match, profile.getName());
        teamA.addMatchPlayer(new EngineMatchPlayer(match, teamA, profile.getName(), profile.getUniqueId()));
        match.setTeamA(teamA);

        EngineMatchTeam teamB = new EngineMatchTeam(match, targetProfile.getName());
        teamB.addMatchPlayer(new EngineMatchPlayer(match, teamB, targetProfile.getName(), targetProfile.getUniqueId()));
        match.setTeamB(teamB);

        match.createStartTask();
    }
}
