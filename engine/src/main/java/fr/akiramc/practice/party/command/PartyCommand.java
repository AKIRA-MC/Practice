package fr.akiramc.practice.party.command;

import fr.akiramc.bukkit.command.annotations.MainCommand;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.command.annotations.SubCommand;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.party.*;
import fr.akiramc.practice.profile.PracticeProfile;
import fr.akiramc.practice.profile.data.ProfileData;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import lombok.RequiredArgsConstructor;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.List;

@RequiredArgsConstructor
@MainCommand(names = {"party", "p"}, displayName = "party_cmd_name", helpCommand = "help")
public class PartyCommand {
    private final PracticeEngine practiceEngine;
    private final EnginePartyHandler partyHandler;

    @SubCommand(names = "create", description = "party_cmd_create_desc", priority = 1)
    public void createParty(Player sender) {
        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(sender.getUniqueId());
        if (practiceProfile.getMatch() != null || practiceProfile.getSpectatingMatch() != null) {
            sender.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, sender, "party_create_in_match", "§cVous ne pouvez pas créer de party pour le moment."));
            return;
        }

        if (practiceProfile.isInParty()) {
            sender.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, sender, "party_already_in_party", "§cVous êtes déjà dans une party."));
            return;
        }

        partyHandler.createParty(sender);
    }

    @SubCommand(names = {"info", "list"}, description = "party_cmd_info_desc", priority = 2)
    public void partyInfo(Player sender, @Param(name = "party_cmd_player_param", baseValue = "self") Player target) {
        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(target.getUniqueId());
        if (!practiceProfile.isInParty()) {
            sender.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, sender, "party_info_not_exists", "§cCette partie n'existe pas."));
            return;
        }

        Party party = practiceProfile.getParty();
        sender.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, sender, "party_info_header", "§7§m-----------------------------------"));
        sender.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, sender, "party_info_title", "Informations de la party:"));
        sender.sendMessage(CC.translateOrDefault(sender, "party_info_players", " §8» §6Joueurs: §e{0}§8/§e20", String.valueOf(party.getMembers().size())));
        sender.sendMessage(CC.translateOrDefault(sender, "party_info_leader", " §8» §6Leader: §e{0}", party.getLeader().getName()));
        List<PartyMember> validMembers = party.getMembers().stream().filter(member -> !member.isLeader()).toList();
        if (!validMembers.isEmpty()) {
            sender.sendMessage(CC.translateOrDefault(sender, "party_info_members", " §8» §6Membres: §e{0}", String.join("§8, §e", validMembers.stream().map(PartyMember::getName).toList())));
        }
        sender.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, sender, "party_info_footer", "§7§m-----------------------------------"));
    }

    @SubCommand(names = "invite", description = "party_cmd_invite_desc", priority = 3)
    public void invitePlayer(Player sender, @Param(name = "party_cmd_player_param") Player target) {
        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(sender.getUniqueId());
        if (!practiceProfile.isInParty()) {
            sender.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, sender, "party_not_in_party", "§cVous n'êtes pas dans une party."));
            return;
        }

        Party party = practiceProfile.getParty();
        if (!party.getLeader().getUniqueId().equals(sender.getUniqueId())) {
            sender.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, sender, "party_not_leader", "§cVous n'êtes pas le leader de la party."));
            return;
        }

        if (party.getMembers().size() >= party.getMaxSize()) {
            sender.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, sender, "party_full", "§cLa party est pleine."));
            sender.sendMessage(CC.translate(CC.AKIRA_PREFIX, sender, "buy_prime"));
            return;
        }

        ProfileData targetProfileData = practiceEngine.getProfileHandler().getProfileData(target.getUniqueId());
        if (!targetProfileData.getSettings().isDisabledPartyInvites()) {
            sender.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, sender, "party_invite_disabled", "§cCe joueur a désactivé les invitations de party."));
            return;
        }

        if (party.getInvites().containsKey(target.getUniqueId())) {
            sender.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, sender, "party_already_invited", "§cCe joueur a déjà été invité."));
            return;
        }

        PracticeProfile targetPracticeProfile = practiceEngine.getProfileHandler().getProfile(target.getUniqueId());
        if (targetPracticeProfile.isInParty()) {
            sender.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, sender, "party_target_already_in_party", "§cCe joueur est déjà dans une party."));
            return;
        }

        if (!targetPracticeProfile.isInLobby()) {
            sender.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, sender, "party_target_not_in_lobby", "§cCe joueur n'est pas dans le lobby."));
            return;
        }

        party.addInvite(target.getUniqueId());

        Profile leaderProfile = API.getProfileHandler().getProfile(sender.getUniqueId());
        TextComponent textComponent = new TextComponent(CC.translateOrDefault(CC.AKIRA_PREFIX, target, "party_invite_message", "{0} §fvous a invité dans sa §dparty§f. §a[§2§l✔ §aAccepter]", practiceProfile.getNameColor().toString() + leaderProfile.getDisplayName()));
        textComponent.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/party join " + sender.getName()));
        target.spigot().sendMessage(textComponent);
        sender.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, sender, "party_invite_sender", "Vous venez d'inviter §e{0} §fdans votre party.", target.getName()));
    }

    @SubCommand(names = {"join", "accept"}, description = "party_cmd_join_desc", priority = 4)
    public void joinParty(Player sender, @Param(name = "party_cmd_player_param") Player target) {
        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(sender.getUniqueId());
        if (practiceProfile.isInParty()) {
            sender.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, sender, "party_already_in_party", "§cVous êtes déjà dans une party."));
            return;
        }

        PracticeProfile targetPracticeProfile = practiceEngine.getProfileHandler().getProfile(target.getUniqueId());
        if (!targetPracticeProfile.isInParty()) {
            sender.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, sender, "party_target_not_in_party", "§cCe joueur n'est pas dans une party."));
            return;
        }

        Party party = targetPracticeProfile.getParty();
        party.refreshInvites();
        if (!party.getInvites().containsKey(sender.getUniqueId()) && !party.isOpened()) {
            sender.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, sender, "party_not_invited", "§cVous n'avez pas été invité dans cette party."));
            return;
        }

        if (party.getMembers().size() >= party.getMaxSize()) {
            sender.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, sender, "party_full", "§cLa party est pleine."));
            return;
        }

        party.removeInvite(sender.getUniqueId());
        party.addPlayer(new EnginePartyMember(sender, (EngineParty) party, false));

        sender.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, sender, "party_join_success", "Vous venez de rejoindre la party de §e{0}§f.", target.getName()));
            party.sendTranslatedMessage(CC.AKIRA_PREFIX, "party_player_joined", "§a{0} §fa rejoint la party.", practiceProfile.getNameColor() + sender.getName());

        practiceProfile.setParty(party);
        if (practiceProfile.isInLobby()) {
            practiceProfile.refreshInventory();
        }
    }

    @SubCommand(names = "leave", description = "party_cmd_leave_desc", priority = 5)
    public void leaveParty(Player sender) {
        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(sender.getUniqueId());
        if (!practiceProfile.isInParty()) {
            sender.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, sender, "party_not_in_party", "§cVous n'êtes pas dans une party."));
            return;
        }

        Party party = practiceProfile.getParty();
        PartyMember partyMember = party.getPartyMember(sender.getUniqueId());
        if (partyMember.isLeader()) {
            sender.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, sender, "party_leave_leader", "§cVous ne pouvez pas quitter la party car vous êtes le leader."));
            return;
        }

        practiceProfile.setParty(null);
        party.removePlayer(partyMember);
        if (practiceProfile.isInLobby()) {
            practiceProfile.refreshInventory();
        }

        sender.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, sender, "party_leave_success", "§cVous venez de quitter la party."));
        party.sendTranslatedMessage(CC.AKIRA_PREFIX, "party_player_left", "§c{0} §fa quitté la party.", sender.getName());
    }

    @SubCommand(names = "kick", description = "party_cmd_kick_desc", priority = 6)
    public void kickPlayer(Player sender, @Param(name = "party_cmd_player_param") Player target) {
        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(sender.getUniqueId());
        if (!practiceProfile.isInParty()) {
            sender.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, sender, "party_not_in_party", "§cVous n'êtes pas dans une party."));
            return;
        }

        if (!practiceProfile.getParty().getLeader().getUniqueId().equals(sender.getUniqueId())) {
            sender.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, sender, "party_not_leader", "§cVous n'êtes pas le leader de la party."));
            return;
        }

        PracticeProfile targetPracticeProfile = practiceEngine.getProfileHandler().getProfile(target.getUniqueId());
        if (!targetPracticeProfile.isInParty()) {
            sender.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, sender, "party_target_not_in_party", "§cCe joueur n'est pas dans une party."));
            return;
        }

        Party party = practiceProfile.getParty();
        PartyMember partyMember = party.getPartyMember(target.getUniqueId());
        if (partyMember == null) {
            sender.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, sender, "party_player_not_in_your_party", "§cCe joueur n'est pas dans votre party."));
            return;
        }

        if (partyMember.isLeader()) {
            sender.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, sender, "party_cannot_kick_leader", "§cVous ne pouvez pas expulser le leader de la party."));
            return;
        }

        targetPracticeProfile.setParty(null);
        party.removePlayer(partyMember);
        if (targetPracticeProfile.isInLobby()) {
            targetPracticeProfile.refreshInventory();
        }

        party.sendTranslatedMessage(CC.AKIRA_PREFIX, "party_player_kicked", "§c{0} §fa été expulsé de la party.", target.getName());
        target.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, target, "party_you_were_kicked", "Vous avez été expulsé de la party."));
    }

    @SubCommand(names = "disband", description = "party_cmd_disband_desc", priority = 7)
    public void disbandParty(Player sender) {
        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(sender.getUniqueId());
        if (!practiceProfile.isInParty()) {
            sender.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, sender, "party_not_in_party", "§cVous n'êtes pas dans une party."));
            return;
        }

        practiceProfile.getParty().disband();
    }

    @SubCommand(names = {"open", "close"}, description = "party_cmd_toggle_open_desc", priority = 8)
    public void toggleOpen(Player sender) {
        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(sender.getUniqueId());
        if (!practiceProfile.isInParty()) {
            sender.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, sender, "party_not_in_party", "§cVous n'êtes pas dans une party."));
            return;
        }

        Party party = practiceProfile.getParty();
        if (!party.getLeader().getUniqueId().equals(sender.getUniqueId())) {
            sender.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, sender, "party_not_leader", "§cVous n'êtes pas le leader de la party."));
            return;
        }

        party.setOpened(!party.isOpened());
        sender.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, sender, "party_open_status", "La party est maintenant §e{0}§f.", party.isOpened() ? "§aouverte" : "§cfermée"));
    }

    @SubCommand(names = "broadcast", description = "party_cmd_broadcast_desc", priority = 9)
    public void broadcastMessage(Player player) {
        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());
        if (!practiceProfile.isInParty()) {
            player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "party_not_in_party", "§cVous n'êtes pas dans une party."));
            return;
        }

        EngineParty party = (EngineParty) practiceProfile.getParty();
        if (!party.getLeader().getUniqueId().equals(player.getUniqueId())) {
            player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "party_not_leader", "§cVous n'êtes pas le leader de la party."));
            return;
        }

        if (!practiceProfile.hasPrime(player)) {
            player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "buy_prime"));
            return;
        }

        if (System.currentTimeMillis() - party.getLastBroadcast() <= 60_000) {
            player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "party_broadcast_cooldown", "§cVous devez attendre 60 secondes entre chaque broadcast."));
            return;
        }

        party.setOpened(true);
        party.setLastBroadcast(System.currentTimeMillis());
        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            PracticeProfile onlinePracticeProfile = practiceEngine.getProfileHandler().getProfile(onlinePlayer.getUniqueId());
            if (onlinePracticeProfile != null && onlinePracticeProfile.isInParty() && onlinePracticeProfile.getParty().equals(party)) {
                String message = CC.translate(CC.AKIRA_PREFIX, onlinePlayer, "party_broadcast_message",
                    practiceProfile.getNameColor() + party.getLeader().getName(),
                    String.valueOf(party.getMembers().size()));
                TextComponent textComponent = new TextComponent(message);
                textComponent.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/party join " + party.getLeader().getName()));
                onlinePlayer.spigot().sendMessage(textComponent);
            }
        }
    }
}
