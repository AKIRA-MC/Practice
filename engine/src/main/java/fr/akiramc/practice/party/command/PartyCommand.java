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
            sender.sendMessage(CC.prefix("§cVous ne pouvez pas créer de party pour le moment.", CC.AKIRA_PREFIX));
            return;
        }

        if (practiceProfile.isInParty()) {
            sender.sendMessage(CC.prefix("§cVous êtes déjà dans une party.", CC.AKIRA_PREFIX));
            return;
        }

        partyHandler.createParty(sender);
    }

    @SubCommand(names = {"info", "list"}, description = "Informations d'une partie", priority = 2)
    public void partyInfo(Player sender, @Param(name = "joueur", baseValue = "self") Player target) {
        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(target.getUniqueId());
        if (!practiceProfile.isInParty()) {
            sender.sendMessage(CC.prefix("§cCette partie n'existe pas.", CC.AKIRA_PREFIX));
            return;
        }

        Party party = practiceProfile.getParty();
        sender.sendMessage("!! (refaire ce message)");
        sender.sendMessage(" §8» §6Joueurs: §e" + party.getMembers().size() + "§8/§e20");
        sender.sendMessage(" §8» §6Leader: §e" + party.getLeader().getName());
        List<PartyMember> validMembers = party.getMembers().stream().filter(member -> !member.isLeader()).toList();
        if (!validMembers.isEmpty()) {
            sender.sendMessage(" §8» §6Membres: §e" + String.join("§8, §e", validMembers.stream().map(PartyMember::getName).toList()));
        }
        sender.sendMessage("!! (refaire ce message)");
    }

    @SubCommand(names = "invite", description = "Inviter un joueur dans la partie", priority = 3)
    public void invitePlayer(Player sender, @Param(name = "joueur") Player target) {
        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(sender.getUniqueId());
        if (!practiceProfile.isInParty()) {
            sender.sendMessage(CC.prefix("§cVous n'êtes pas dans une party.", CC.AKIRA_PREFIX));
            return;
        }

        if (!practiceProfile.getParty().getLeader().getUniqueId().equals(sender.getUniqueId())) {
            sender.sendMessage(CC.prefix("§cVous n'êtes pas le leader de la party.", CC.AKIRA_PREFIX));
            return;
        }

        if (practiceProfile.getParty().getInvites().containsKey(target.getUniqueId())) {
            sender.sendMessage(CC.prefix("§cCe joueur a déjà été invité.", CC.AKIRA_PREFIX));
            return;
        }

        PracticeProfile targetPracticeProfile = practiceEngine.getProfileHandler().getProfile(target.getUniqueId());
        if (targetPracticeProfile.isInParty()) {
            sender.sendMessage(CC.prefix("§cCe joueur est déjà dans une party.", CC.AKIRA_PREFIX));
            return;
        }

        if (!targetPracticeProfile.isInLobby()) {
            sender.sendMessage(CC.prefix("§cCe joueur n'est pas dans le lobby.", CC.AKIRA_PREFIX));
            return;
        }

        practiceProfile.getParty().addInvite(target.getUniqueId());

        Profile leaderProfile = API.getProfileHandler().getProfile(sender.getUniqueId());
        TextComponent textComponent = new TextComponent(CC.prefix(leaderProfile.getDisplayPrefix().substring(0, 2) + leaderProfile.getDisplayName() +
                " §fvous a invité dans sa §dparty§f. §a[§2§l✔ §aAccepter]", CC.AKIRA_PREFIX));
        textComponent.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/party join " + sender.getName()));
        target.spigot().sendMessage(textComponent);
        sender.sendMessage(CC.prefix("Vous venez d'inviter §e" + target.getName() + " §fdans votre party.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = {"join", "accept"}, description = "Rejoindre une partie", priority = 4)
    public void joinParty(Player sender, @Param(name = "joueur") Player target) {
        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(sender.getUniqueId());
        if (practiceProfile.isInParty()) {
            sender.sendMessage(CC.prefix("§cVous êtes déjà dans une party.", CC.AKIRA_PREFIX));
            return;
        }

        PracticeProfile targetPracticeProfile = practiceEngine.getProfileHandler().getProfile(target.getUniqueId());
        if (!targetPracticeProfile.isInParty()) {
            sender.sendMessage(CC.prefix("§cCe joueur n'est pas dans une party.", CC.AKIRA_PREFIX));
            return;
        }

        Party party = targetPracticeProfile.getParty();
        party.refreshInvites();
        if (!party.getInvites().containsKey(sender.getUniqueId())) {
            sender.sendMessage(CC.prefix("§cVous n'avez pas été invité dans cette party.", CC.AKIRA_PREFIX));
            return;
        }

        party.removeInvite(sender.getUniqueId());
        party.addPlayer(new EnginePartyMember(sender, (EngineParty) party, false));

        sender.sendMessage(CC.prefix("Vous venez de rejoindre la party de §e" + target.getName() + "§f.", CC.AKIRA_PREFIX));
        party.sendMessage(CC.prefix("§a" + sender.getName() + " §fa rejoint la party.", CC.AKIRA_PREFIX));

        practiceProfile.setParty(party);
        if (practiceProfile.isInLobby()) {
            practiceProfile.refreshInventory();
        }
    }

    @SubCommand(names = "leave", description = "Quitter la partie", priority = 5)
    public void leaveParty(Player sender) {
        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(sender.getUniqueId());
        if (!practiceProfile.isInParty()) {
            sender.sendMessage(CC.prefix("§cVous n'êtes pas dans une party.", CC.AKIRA_PREFIX));
            return;
        }

        Party party = practiceProfile.getParty();
        PartyMember partyMember = party.getPartyMember(sender.getUniqueId());
        if (partyMember.isLeader()) {
            sender.sendMessage(CC.prefix("§cVous ne pouvez pas quitter la party car vous êtes le leader.", CC.AKIRA_PREFIX));
            return;
        }

        practiceProfile.setParty(null);
        party.removePlayer(partyMember);
        if (practiceProfile.isInLobby()) {
            practiceProfile.refreshInventory();
        }

        sender.sendMessage(CC.prefix("§cVous venez de quitter la party.", CC.AKIRA_PREFIX));
        party.sendMessage(CC.prefix("§c" + sender.getName() + " §fa quitté la party.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "kick", description = "Expulser un joueur de la partie", priority = 6)
    public void kickPlayer(Player sender, @Param(name = "joueur") Player target) {
        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(sender.getUniqueId());
        if (!practiceProfile.isInParty()) {
            sender.sendMessage(CC.prefix("§cVous n'êtes pas dans une party.", CC.AKIRA_PREFIX));
            return;
        }

        if (!practiceProfile.getParty().getLeader().getUniqueId().equals(sender.getUniqueId())) {
            sender.sendMessage(CC.prefix("§cVous n'êtes pas le leader de la party.", CC.AKIRA_PREFIX));
            return;
        }

        PracticeProfile targetPracticeProfile = practiceEngine.getProfileHandler().getProfile(target.getUniqueId());
        if (!targetPracticeProfile.isInParty()) {
            sender.sendMessage(CC.prefix("§cCe joueur n'est pas dans une party.", CC.AKIRA_PREFIX));
            return;
        }

        Party party = practiceProfile.getParty();
        PartyMember partyMember = party.getPartyMember(target.getUniqueId());
        if (partyMember == null) {
            sender.sendMessage(CC.prefix("§cCe joueur n'est pas dans votre party.", CC.AKIRA_PREFIX));
            return;
        }

        if (partyMember.isLeader()) {
            sender.sendMessage(CC.prefix("§cVous ne pouvez pas expulser le leader de la party.", CC.AKIRA_PREFIX));
            return;
        }

        targetPracticeProfile.setParty(null);
        party.removePlayer(partyMember);
        if (targetPracticeProfile.isInLobby()) {
            targetPracticeProfile.refreshInventory();
        }

        party.sendMessage(CC.prefix("§c" + target.getName() + " §fa été expulsé de la party.", CC.AKIRA_PREFIX));
        target.sendMessage(CC.prefix("Vous avez été expulsé de la party.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "disband", description = "Supprimer une partie", priority = 7)
    public void disbandParty(Player sender) {
        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(sender.getUniqueId());
        if (!practiceProfile.isInParty()) {
            sender.sendMessage(CC.prefix("§cVous n'êtes pas dans une party.", CC.AKIRA_PREFIX));
            return;
        }

        practiceProfile.getParty().disband();
    }
}
