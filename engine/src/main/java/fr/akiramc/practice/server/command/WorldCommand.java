package fr.akiramc.practice.server.command;

import fr.akiramc.bukkit.command.annotations.MainCommand;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.command.annotations.SubCommand;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.shared.rank.RankWeight;
import lombok.RequiredArgsConstructor;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Player;

import java.util.List;

@RequiredArgsConstructor
@MainCommand(names = "world", description = "Gestion des mondes", displayName = "Mondes", weight = RankWeight.ADMIN, helpCommand = "help")
public class WorldCommand {
    private final PracticeEngine practiceEngine;

    @SubCommand(names = "list", description = "Liste des mondes", weight = RankWeight.ADMIN)
    public void worldList(Player player) {
        List<World> worlds = Bukkit.getWorlds();
        player.sendMessage("§7§m-----------------------------------");
        player.sendMessage(CC.prefix("Il y a un total de §a" + worlds.size() + " §fmondes."));
        player.sendMessage(" ");
        for (World world : worlds) {
            TextComponent textComponent = new TextComponent(CC.prefix("§e" + world.getName() + "§8[§e" +
                    world.getPlayers().size() + "§8] §8» §aSe téléporter"));
            textComponent.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/world tp " + world.getName()));
            player.spigot().sendMessage(textComponent);
        }
        player.sendMessage("§7§m-----------------------------------");
    }

    @SubCommand(names = "save", description = "Sauvegarde des mondes", weight = RankWeight.ADMIN)
    public void save(Player sender) {
        Bukkit.savePlayers();
        Bukkit.getWorlds().forEach(World::save);
        sender.sendMessage("§aLes mondes ont été sauvegardés.");
    }

    @SubCommand(names = "tp", description = "Se téléporter dans un monde", weight = RankWeight.ADMIN)
    public void teleportToWorld(Player player, @Param(name = "monde") World world) {
        player.teleport(world.getSpawnLocation());
        player.sendMessage(CC.prefix("Vous avez été téléporté dans le monde §e" + world.getName() + "§f."));
    }

    @SubCommand(names = "info", description = "Informations sur un monde", weight = RankWeight.ADMIN)
    public void worldInfo(Player player, @Param(name = "monde") World world) {
        player.sendMessage("§7§m-----------------------------------");
        player.sendMessage(CC.prefix("§e" + world.getName() + "§8[§e" + world.getPlayers().size() + "§8]"));
        player.sendMessage("§7§m-----------------------------------");
        player.sendMessage(CC.prefix("§7Joueurs: §f" + world.getPlayers().size()));
        player.sendMessage(CC.prefix("§7Temps: §f" + world.getTime()));
        player.sendMessage(CC.prefix("§7Type: §f" + world.getWorldType()));
        player.sendMessage(CC.prefix("§7Environnement: §f" + world.getEnvironment()));
        player.sendMessage(CC.prefix("§7Difficulté: §f" + world.getDifficulty()));
        player.sendMessage("§7§m-----------------------------------");
    }
}
