package fr.akiramc.practice.match.command;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.command.annotations.Command;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.practice.Practice;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.match.EngineMatchHandler;
import fr.akiramc.practice.match.menu.MatchHistoryMenu;
import fr.akiramc.practice.match.menu.MatchOverviewMenu;
import fr.akiramc.practice.profile.data.ProfileData;
import fr.akiramc.shared.API;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
public class MatchCommand {
    private final PracticeEngine practiceEngine;
    private final EngineMatchHandler matchHandler;

    @Command(names = "match")
    public void matchCommand(Player sender, @Param(name = "id") String id) {
        UUID uuid;
        try {
            uuid = UUID.fromString(id);
        } catch (IllegalArgumentException e) {
            sender.sendMessage(CC.error("L'id de ce match est invalide."));
            return;
        }

        matchHandler.loadMatch(uuid, match -> {
            if (match == null) {
                sender.sendMessage(CC.error("Ce match n'existe pas."));
                return;
            }

            BukkitAPI.getMenuHandler().openMenu(sender, new MatchOverviewMenu(practiceEngine, match, null));
        });
    }

    @Command(names = "matchhistory", async = true)
    public void matchHistory(Player sender, @Param(name = "joueur", baseValue = "$self", completePlayers = true) String target) {
        if (target.equals("$self")) {
            target = sender.getName();
        }

        UUID id = API.getProfileHandler().getUniqueId(target);
        if (id == null) {
            sender.sendMessage(CC.error("Ce joueur n'existe pas."));
            return;
        }

        ProfileData profileData = practiceEngine.getProfileHandler().loadProfileData(id);
        if (profileData == null) {
            sender.sendMessage(CC.error("Ce joueur n'existe pas."));
            return;
        }

        List<UUID> playedMatches = new ArrayList<>(profileData.getPlayedMatches());
        Collections.reverse(playedMatches);
        BukkitAPI.getMenuHandler().openMenu(sender, new MatchHistoryMenu(practiceEngine, profileData.getName(), playedMatches));
    }
}
