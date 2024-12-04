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
import fr.akiramc.shared.profile.Profile;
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
            sender.sendMessage(CC.prefix("§cL'id de ce match est invalide.", CC.AKIRA_PREFIX));
            return;
        }

        matchHandler.loadMatch(uuid, match -> {
            if (match == null) {
                sender.sendMessage(CC.prefix("§cCe match n'existe pas.", CC.AKIRA_PREFIX));
                return;
            }

            BukkitAPI.getMenuHandler().openMenu(sender, new MatchOverviewMenu(practiceEngine, match, null));
        });
    }
}
