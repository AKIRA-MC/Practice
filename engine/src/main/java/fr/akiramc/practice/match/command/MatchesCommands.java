package fr.akiramc.practice.match.command;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.command.EngineCommandHandler;
import fr.akiramc.bukkit.command.annotations.Command;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.kit.Kit;
import fr.akiramc.practice.match.EngineMatchHandler;
import fr.akiramc.practice.match.collection.MatchCollection;
import fr.akiramc.practice.match.menu.MatchHistoryMenu;
import fr.akiramc.practice.match.menu.MatchOverviewMenu;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.practice.PracticeSeason;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;

import java.util.UUID;

@RequiredArgsConstructor
public class MatchesCommands {
    private final PracticeEngine practiceEngine;
    private final EngineMatchHandler matchHandler;

    @Command(names = "matchups")
    public void matchUps(Player sender, @Param(name = "player1", completePlayers = true) String playerA,
                         @Param(name = "player2", completePlayers = true) String playerB,
                         @Param(name = "kit", baseValue = "default", tabCompleteClass = Kit.class) String kitName,
                         @Param(name = "season", baseValue = "default", tabCompleteClass = PracticeSeason.class) String seasonName) {
        Kit kit = practiceEngine.getKitHandler().getKit(kitName);
        if ((!kitName.equals("default") && !kitName.equalsIgnoreCase("global")) && kit == null) {
            sender.sendMessage(CC.prefix("§cLe kit §4" + kitName + " §cn'existe pas.", CC.AKIRA_PREFIX));
            return;
        }

        PracticeSeason season = (PracticeSeason) ((EngineCommandHandler) BukkitAPI.getCommandHandler()).getTypesMap().get(PracticeSeason.class)
                .transform(sender, seasonName);

        UUID playerAUniqueId = API.getProfileHandler().getUniqueId(playerA);
        UUID playerBUniqueId = API.getProfileHandler().getUniqueId(playerB);
        if (playerAUniqueId == null || playerBUniqueId == null) {
            sender.sendMessage(CC.prefix("§cUn des joueurs n'existe pas.", CC.AKIRA_PREFIX));
            return;
        }

        API.getProfileHandler().loadProfile(playerAUniqueId, profile ->
                BukkitAPI.getMenuHandler().openMenu(sender, new MatchHistoryMenu(null, profile, kit, true, false, playerB, season)));
    }

    @Command(names = "compare", async = true)
    public void compareCommand(Player sender, @Param(name = "player1", completePlayers = true) String playerA,
                               @Param(name = "player2", completePlayers = true) String playerB,
                               @Param(name = "kit", baseValue = "default", tabCompleteClass = Kit.class) String kitName,
                               @Param(name = "season", baseValue = "default", tabCompleteClass = PracticeSeason.class) String seasonName) {
        Kit kit = practiceEngine.getKitHandler().getKit(kitName);
        if ((!kitName.equals("default") && !kitName.equalsIgnoreCase("global")) && kit == null) {
            sender.sendMessage(CC.prefix("§cLe kit §4" + kitName + " §cn'existe pas.", CC.AKIRA_PREFIX));
            return;
        }

        PracticeSeason season = (PracticeSeason) ((EngineCommandHandler) BukkitAPI.getCommandHandler()).getTypesMap().get(PracticeSeason.class)
                .transform(sender, seasonName);

        UUID playerAUniqueId = API.getProfileHandler().getUniqueId(playerA);
        UUID playerBUniqueId = API.getProfileHandler().getUniqueId(playerB);
        if (playerAUniqueId == null || playerBUniqueId == null || playerAUniqueId.equals(playerBUniqueId)) {
            sender.sendMessage(CC.prefix("§cUn des joueurs n'existe pas.", CC.AKIRA_PREFIX));
            return;
        }

        Profile profileA = API.getProfileHandler().loadProfile(playerAUniqueId);
        Profile profileB = API.getProfileHandler().loadProfile(playerBUniqueId);

        MatchCollection matchCollection = practiceEngine.getMatchHandler().getMatchCollection();
        matchCollection.comparePlayers(playerAUniqueId, playerBUniqueId, kit, season).subscribe(pair -> {
            boolean playerAWon = pair.getFirst() > pair.getSecond();
            String kitDisplay = kit == null ? "Global" : kit.getName();
            sender.sendMessage(CC.prefix("Comparaison des matchs en §6§l" + kitDisplay + "§f:", CC.AKIRA_PREFIX));
            sender.sendMessage(CC.prefix(API.getProfileHandler().getColor(profileA.getUniqueId()) + profileA.getName() + " §8[" +
                    (playerAWon ? "§a" : "§c") + pair.getFirst() + "§8] §7- §8[" +
                    (playerAWon ? "§c" : "§a") + pair.getSecond() + "§8] §f" +
                    API.getProfileHandler().getColor(profileB.getUniqueId()) + profileB.getName(), CC.AKIRA_PREFIX));
        });

    }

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
