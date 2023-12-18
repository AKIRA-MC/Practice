package fr.akiramc.practice.match.command;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.command.annotations.Command;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.match.EngineMatchHandler;
import fr.akiramc.practice.match.listener.MatchListener;
import fr.akiramc.practice.match.menu.MatchOverviewMenu;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;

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
            sender.sendMessage(CC.prefix("L'id de ce match est invalide."));
            return;
        }

        matchHandler.loadMatch(uuid, match -> {
            if (match == null) {
                sender.sendMessage(CC.prefix("Ce match n'existe pas."));
                return;
            }

            BukkitAPI.getMenuHandler().openMenu(sender, new MatchOverviewMenu(match, null));
        });
    }
}
