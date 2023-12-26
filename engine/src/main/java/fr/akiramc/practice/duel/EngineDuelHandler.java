package fr.akiramc.practice.duel;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.command.CommandHandler;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.arena.Arena;
import fr.akiramc.practice.arena.EngineArena;
import fr.akiramc.practice.duel.command.DuelCommand;
import fr.akiramc.practice.kit.EngineKit;
import fr.akiramc.practice.kit.Kit;
import fr.akiramc.practice.party.Party;
import fr.akiramc.practice.party.PartyMember;
import fr.akiramc.practice.profile.PracticeProfile;
import lombok.Getter;
import org.bukkit.entity.Player;

@Getter
public class EngineDuelHandler implements DuelHandler {
    private final PracticeEngine practiceEngine;

    public EngineDuelHandler(PracticeEngine practiceEngine) {
        this.practiceEngine = practiceEngine;

        CommandHandler commandHandler = BukkitAPI.getCommandHandler();
        commandHandler.registerCommands(new DuelCommand(practiceEngine, this));
    }

    @Override
    public void sendDuelRequest(Player player, Player target, Kit kit, Arena arena) {
        EngineDuelRequest duelRequest = new EngineDuelRequest(practiceEngine, player.getUniqueId(), target.getUniqueId(),
                (EngineArena) arena, (EngineKit) kit);
        duelRequest.send(player, target);
    }

    @Override
    public boolean isValid(Player player, Player target, boolean request) {
        PracticeProfile profile = practiceEngine.getProfileHandler().getProfile(player);
        PracticeProfile targetProfile = practiceEngine.getProfileHandler().getProfile(target);

        if (!target.isOnline()) {
            player.sendMessage(CC.error("Ce joueur n'est plus en ligne."));
            return false;
        }

        if (profile.getMatch() != null || profile.getSpectatingMatch() != null) {
            player.sendMessage(CC.error("Vous ne pouvez pas duel un joueur en étant en match."));
            return false;
        }

        if (targetProfile.getMatch() != null || targetProfile.getSpectatingMatch() != null) {
            player.sendMessage(CC.error("Ce joueur est déjà en match."));
            return false;
        }

        if (targetProfile.isInParty() && !profile.isInParty()) {
            player.sendMessage(CC.error("Vous devez être en groupe pour pouvoir duel ce joueur."));
            return false;
        } else if (!targetProfile.isInParty() && profile.isInParty()) {
            player.sendMessage(CC.error("Ce joueur doit être en groupe pour pouvoir duel ce joueur."));
            return false;
        }

        if (profile.isInParty()) {
            Party party = profile.getParty();
            for (PartyMember member : party.getMembers()) {
                PracticeProfile memberProfile = practiceEngine.getProfileHandler().getProfile(member.getUniqueId());
                if (!memberProfile.isInLobby()) {
                    player.sendMessage(CC.error("Uns des membres de votre groupe n'est pas dans le lobby."));
                    return false;
                }
            }
        }

        if (targetProfile.isInParty()) {
            Party party = targetProfile.getParty();
            for (PartyMember member : party.getMembers()) {
                PracticeProfile memberProfile = practiceEngine.getProfileHandler().getProfile(member.getUniqueId());
                if (!memberProfile.isInLobby()) {
                    player.sendMessage(CC.error("Uns des membres de ce groupe n'est pas dans le lobby."));
                    return false;
                }
            }
        }

        if (request) {
            if (targetProfile.hasDuelRequest(profile.getUniqueId())) {
                player.sendMessage(CC.error("Vous avez déjà envoyé une demande de duel à ce joueur."));
                return false;
            }
        }

        return true;
    }
}
