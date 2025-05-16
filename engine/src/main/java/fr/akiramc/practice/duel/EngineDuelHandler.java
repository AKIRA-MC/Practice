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
import fr.akiramc.practice.profile.data.ProfileData;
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
    public void sendDuelRequest(Player player, Player target, Kit kit, Arena arena, int bestOf, boolean randomArena) {
        EngineDuelRequest duelRequest = new EngineDuelRequest(practiceEngine, player.getUniqueId(), target.getUniqueId(),
                (EngineArena) arena, (EngineKit) kit, bestOf, randomArena);
        duelRequest.send(player, target);
    }

    @Override
    public boolean isValid(Player player, Player target, boolean request) {
        PracticeProfile profile = practiceEngine.getProfileHandler().getProfile(player);
        PracticeProfile targetProfile = practiceEngine.getProfileHandler().getProfile(target);

        ProfileData targetProfileData = practiceEngine.getProfileHandler().getProfileData(target.getUniqueId());
        if (!targetProfileData.getSettings().isDuelRequests()) {
            player.sendMessage(CC.prefix("§cCe joueur n'accepte pas les demandes de duel.", CC.AKIRA_PREFIX));
            return false;
        }

        if (!target.isOnline()) {
            player.sendMessage(CC.prefix("§cCe joueur n'est plus en ligne.", CC.AKIRA_PREFIX));
            return false;
        }

        if (profile.getMatch() != null) {
            player.sendMessage(CC.prefix("§cVous ne pouvez pas duel un joueur en étant en match.", CC.AKIRA_PREFIX));
            return false;
        }

        if (targetProfile.getMatch() != null) {
            player.sendMessage(CC.prefix("§cCe joueur est déjà en match.", CC.AKIRA_PREFIX));
            return false;
        }

        if (targetProfile.isInParty() && !profile.isInParty()) {
            player.sendMessage(CC.prefix("§cVous devez être en groupe pour pouvoir duel ce joueur.", CC.AKIRA_PREFIX));
            return false;
        } else if (!targetProfile.isInParty() && profile.isInParty()) {
            player.sendMessage(CC.prefix("§cCe joueur doit être en groupe pour pouvoir duel ce joueur.", CC.AKIRA_PREFIX));
            return false;
        }

        if (profile.isInParty()) {
            Party party = profile.getParty();
            for (PartyMember member : party.getMembers()) {
                PracticeProfile memberProfile = practiceEngine.getProfileHandler().getProfile(member.getUniqueId());
                if (!memberProfile.isInLobby()) {
                    player.sendMessage(CC.prefix("§cUns des membres de votre groupe n'est pas dans le lobby.", CC.AKIRA_PREFIX));
                    return false;
                }
            }
        }

        if (targetProfile.isInParty()) {
            Party party = targetProfile.getParty();
            for (PartyMember member : party.getMembers()) {
                PracticeProfile memberProfile = practiceEngine.getProfileHandler().getProfile(member.getUniqueId());
                if (!memberProfile.isInLobby()) {
                    player.sendMessage(CC.prefix("§cUns des membres de ce groupe n'est pas dans le lobby.", CC.AKIRA_PREFIX));
                    return false;
                }
            }
        }

        return true;
    }
}
