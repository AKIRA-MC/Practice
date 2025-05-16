package fr.akiramc.practice.duel.command;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.command.annotations.Command;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.practice.PracticeEngine;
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
    private final PracticeEngine practiceEngine;
    private final EngineDuelHandler duelHandler;

    @Command(names = "duel", description = "Duel un joueur")
    public void duelPlayer(Player sender, @Param(name = "joueur") Player target) {
        PracticeProfile profile = duelHandler.getPracticeEngine().getProfileHandler().getProfile(sender);
        PracticeProfile targetProfile = duelHandler.getPracticeEngine().getProfileHandler().getProfile(target);

        if (target.equals(sender)) {
            sender.sendMessage(CC.prefix("§cVous ne pouvez pas vous défier vous même.", CC.AKIRA_PREFIX));
            return;
        }

        if (!duelHandler.isValid(sender, target, true)) {
            return;
        }

        if (targetProfile.isInParty()) {
            targetProfile = duelHandler.getPracticeEngine().getProfileHandler().getProfile(targetProfile.getParty().getLeader().getUniqueId());
        }

        if (profile.isInParty() && !profile.getParty().getPartyMember(sender.getUniqueId()).isLeader()) {
            sender.sendMessage(CC.prefix("§cVous devez être le leader de votre party pour défier un joueur.", CC.AKIRA_PREFIX));
            return;
        }

        BukkitAPI.getMenuHandler().openMenu(sender, new DuelKitMenu(practiceEngine, null, targetProfile));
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
            sender.sendMessage(CC.prefix("§cVous n'avez pas reçu de demande de duel de la part de ce joueur.", CC.AKIRA_PREFIX));
            return;
        }

        EngineArenaPosition arenaPosition = duelRequest.getArena().getFreePosition();
        if (arenaPosition == null) {
            sender.sendMessage(CC.prefix("§cIl n'y a plus de place dans cette arène.", CC.AKIRA_PREFIX));
            return;
        }

        if (targetProfile.isInParty() && !targetProfile.getParty().getPartyMember(targetProfile.getUniqueId()).isLeader()) {
            sender.sendMessage(CC.prefix("§cVous devez être le leader de votre party pour accepter un duel.", CC.AKIRA_PREFIX));
            return;
        }

        if (targetProfile.equals(profile)) {
            sender.sendMessage(CC.prefix("§cVous ne pouvez pas vous défier vous même.", CC.AKIRA_PREFIX));
            return;
        }

        if (!duelHandler.isValid(sender, target, false)) {
            return;
        }

        boolean party = profile.isInParty() && targetProfile.isInParty();
        EngineMatch match = new EngineMatch(practiceEngine, duelRequest.getKit(), duelRequest.getArena(), arenaPosition, false, false, duelRequest.getBestOf(), duelRequest.isRandomArena());

        EngineMatchTeam teamA = new EngineMatchTeam(practiceEngine, match, profile.getDisplayName());
        if (party) {
            profile.getParty().getMembers().forEach(partyMember ->
                    teamA.addMatchPlayer(new EngineMatchPlayer(practiceEngine, match, teamA, profile.getName(), partyMember.getUniqueId())));
        } else {
            teamA.addMatchPlayer(new EngineMatchPlayer(practiceEngine, match, teamA, profile.getName(), profile.getUniqueId()));
        }
        match.setTeamA(teamA);

        EngineMatchTeam teamB = new EngineMatchTeam(practiceEngine, match, targetProfile.getDisplayName());
        if (party) {
            targetProfile.getParty().getMembers().forEach(partyMember ->
                    teamB.addMatchPlayer(new EngineMatchPlayer(practiceEngine, match, teamB, targetProfile.getName(), partyMember.getUniqueId())));
        } else {
            teamB.addMatchPlayer(new EngineMatchPlayer(practiceEngine, match, teamB, targetProfile.getName(), targetProfile.getUniqueId()));
        }
        match.setTeamB(teamB);

        profile.removeDuelRequest(targetProfile.getUniqueId());
        targetProfile.removeDuelRequest(profile.getUniqueId());

        match.createStartTask();
    }
}
