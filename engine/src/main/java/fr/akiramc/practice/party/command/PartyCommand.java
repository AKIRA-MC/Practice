package fr.akiramc.practice.party.command;

import fr.akiramc.bukkit.command.annotations.MainCommand;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.command.annotations.SubCommand;
import fr.akiramc.bukkit.command.help.HelpCommand;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.party.*;
import fr.akiramc.practice.profile.PracticeProfile;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import lombok.RequiredArgsConstructor;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.entity.Player;

import java.util.List;

@RequiredArgsConstructor
@MainCommand(names = {"party", "p"}, displayName = "Party", helpCommand = "help")
public class PartyCommand {
    private final PracticeEngine practiceEngine;
    private final EnginePartyHandler partyHandler;

    @SubCommand(names = "create", description = "Créer une partie", priority = 1)
    public void createParty(Player sender) {
        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(sender.getUniqueId());
        if (practiceProfile.getMatch() != null || practiceProfile.getSpectatingMatch() != null) {
            sender.sendMessage(CC.error("Vous ne pouvez pas créer de party pour le moment."));
            return;
        }

        if (practiceProfile.isInParty()) {
            sender.sendMessage(CC.error("Vous êtes déjà dans une party."));
            return;
        }

        partyHandler.createParty(sender);
    }

    @SubCommand(names = {"info", "list"}, description = "Informations d'une partie", priority = 2)
    public void partyInfo(Player sender, @Param(name = "joueur", baseValue = "self") Player target) {
        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(target.getUniqueId());
        if (!practiceProfile.isInParty()) {
            sender.sendMessage(CC.error("Cette partie n'existe pas."));
            return;
        }

        Party party = practiceProfile.getParty();
        sender.sendMessage(HelpCommand.getEmptyLine());
        sender.sendMessage(" §8» §6Joueurs: §e" + party.getMembers().size() + "§8/§e20");
        sender.sendMessage(" §8» §6Leader: §e" + party.getLeader().getName());
        List<PartyMember> validMembers = party.getMembers().stream().filter(member -> !member.isLeader()).toList();
        if (!validMembers.isEmpty()) {
            sender.sendMessage(" §8» §6Membres: §e" + String.join("§8, §e", validMembers.stream().map(PartyMember::getName).toList()));
        }
        sender.sendMessage(HelpCommand.getEmptyLine());
    }

    @SubCommand(names = "invite", description = "Inviter un joueur dans la partie", priority = 3)
    public void invitePlayer(Player sender, @Param(name = "joueur") Player target) {
        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(sender.getUniqueId());
        if (!practiceProfile.isInParty()) {
            sender.sendMessage(CC.error("Vous n'êtes pas dans une party."));
            return;
        }

        if (!practiceProfile.getParty().getLeader().getUniqueId().equals(sender.getUniqueId())) {
            sender.sendMessage(CC.error("Vous n'êtes pas le leader de la party."));
            return;
        }

        if (practiceProfile.getParty().getInvites().containsKey(target.getUniqueId())) {
            sender.sendMessage(CC.error("Ce joueur a déjà été invité."));
            return;
        }

        PracticeProfile targetPracticeProfile = practiceEngine.getProfileHandler().getProfile(target.getUniqueId());
        if (targetPracticeProfile.isInParty()) {
            sender.sendMessage(CC.error("Ce joueur est déjà dans une party."));
            return;
        }

        if (!targetPracticeProfile.isInLobby()) {
            sender.sendMessage(CC.error("Ce joueur n'est pas dans le lobby."));
            return;
        }

        practiceProfile.getParty().addInvite(target.getUniqueId());

        Profile leaderProfile = API.getProfileHandler().getProfile(sender.getUniqueId());
        TextComponent textComponent = new TextComponent(CC.prefix(leaderProfile.getDisplayPrefix().substring(0, 2) + leaderProfile.getDisplayName() +
                " §fvous a invité dans sa §dparty§f. §a[§2§l✔ §aAccepter]"));
        textComponent.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/party join " + sender.getName()));
        target.spigot().sendMessage(textComponent);
        sender.sendMessage(CC.prefix("Vous venez d'inviter §e" + target.getName() + " §fdans votre party."));
    }

    @SubCommand(names = {"join", "accept"}, description = "Rejoindre une partie", priority = 4)
    public void joinParty(Player sender, @Param(name = "joueur") Player target) {
        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(sender.getUniqueId());
        if (practiceProfile.isInParty()) {
            sender.sendMessage(CC.error("Vous êtes déjà dans une party."));
            return;
        }

        PracticeProfile targetPracticeProfile = practiceEngine.getProfileHandler().getProfile(target.getUniqueId());
        if (!targetPracticeProfile.isInParty()) {
            sender.sendMessage(CC.error("Ce joueur n'est pas dans une party."));
            return;
        }

        Party party = targetPracticeProfile.getParty();
        party.refreshInvites();
        if (!party.getInvites().containsKey(sender.getUniqueId())) {
            sender.sendMessage(CC.error("Vous n'avez pas été invité dans cette party."));
            return;
        }

        party.removeInvite(sender.getUniqueId());
        party.addPlayer(new EnginePartyMember(sender, (EngineParty) party, false));

        sender.sendMessage(CC.prefix("Vous venez de rejoindre la party de §e" + target.getName() + "§f."));
        party.sendMessage(CC.prefix("§a" + sender.getName() + " §fa rejoint la party."));

        practiceProfile.setParty(party);
        if (practiceProfile.isInLobby()) {
            practiceProfile.refreshInventory();
        }
    }

    @SubCommand(names = "leave", description = "Quitter la partie", priority = 5)
    public void leaveParty(Player sender) {
        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(sender.getUniqueId());
        if (!practiceProfile.isInParty()) {
            sender.sendMessage(CC.error("Vous n'êtes pas dans une party."));
            return;
        }

        Party party = practiceProfile.getParty();
        PartyMember partyMember = party.getPartyMember(sender.getUniqueId());
        if (partyMember.isLeader()) {
            sender.sendMessage(CC.error("Vous ne pouvez pas quitter la party car vous êtes le leader."));
            return;
        }

        practiceProfile.setParty(null);
        party.removePlayer(partyMember);
        if (practiceProfile.isInLobby()) {
            practiceProfile.refreshInventory();
        }

        sender.sendMessage(CC.error("Vous venez de quitter la party."));
        party.sendMessage(CC.prefix("§c" + sender.getName() + " §fa quitté la party."));
    }

    @SubCommand(names = "kick", description = "Expulser un joueur de la partie", priority = 6)
    public void kickPlayer(Player sender, @Param(name = "joueur") Player target) {
        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(sender.getUniqueId());
        if (!practiceProfile.isInParty()) {
            sender.sendMessage(CC.error("Vous n'êtes pas dans une party."));
            return;
        }

        if (!practiceProfile.getParty().getLeader().getUniqueId().equals(sender.getUniqueId())) {
            sender.sendMessage(CC.error("Vous n'êtes pas le leader de la party."));
            return;
        }

        PracticeProfile targetPracticeProfile = practiceEngine.getProfileHandler().getProfile(target.getUniqueId());
        if (!targetPracticeProfile.isInParty()) {
            sender.sendMessage(CC.error("Ce joueur n'est pas dans une party."));
            return;
        }

        Party party = practiceProfile.getParty();
        PartyMember partyMember = party.getPartyMember(target.getUniqueId());
        if (partyMember == null) {
            sender.sendMessage(CC.error("Ce joueur n'est pas dans votre party."));
            return;
        }

        if (partyMember.isLeader()) {
            sender.sendMessage(CC.error("Vous ne pouvez pas expulser le leader de la party."));
            return;
        }

        targetPracticeProfile.setParty(null);
        party.removePlayer(partyMember);
        if (targetPracticeProfile.isInLobby()) {
            targetPracticeProfile.refreshInventory();
        }

        party.sendMessage(CC.prefix("§c" + target.getName() + " §fa été expulsé de la party."));
        target.sendMessage(CC.prefix("Vous avez été expulsé de la party."));
    }

    @SubCommand(names = "disband", description = "Supprimer une partie", priority = 7)
    public void disbandParty(Player sender) {
        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(sender.getUniqueId());
        if (!practiceProfile.isInParty()) {
            sender.sendMessage(CC.error("Vous n'êtes pas dans une party."));
            return;
        }

        practiceProfile.getParty().disband();
    }
}
