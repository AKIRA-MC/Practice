package fr.akiramc.practice.server.command;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.util.Vector3i;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerBlockChange;
import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.command.annotations.MainCommand;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.command.annotations.SubCommand;
import fr.akiramc.bukkit.util.Cuboid;
import fr.akiramc.bukkit.util.block.BlockLocation;
import fr.akiramc.bukkit.util.block.BlockUtils;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.shared.rank.RankWeight;
import lombok.RequiredArgsConstructor;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;

import java.util.List;

@RequiredArgsConstructor
@MainCommand(names = "world", description = "Gestion des mondes", displayName = "Mondes", weight = RankWeight.ADMIN, helpCommand = "help")
public class WorldCommand {
    private final PracticeEngine practiceEngine;

    @SubCommand(names = "debugblocks", description = "Debug les blocs du monde", weight = RankWeight.ADMIN)
    public void debugBlocks(Player player) {
        List<Material> materials = List.of(Material.REDSTONE_BLOCK, Material.GOLD_BLOCK, Material.IRON_BLOCK, Material.COAL_BLOCK, Material.WOOD, Material.LOG,
                Material.STAINED_GLASS);
        Bukkit.getScheduler().runTaskTimer(practiceEngine, () -> {
            BukkitAPI.getExecutorService().execute(() -> {
                Cuboid cuboid = new Cuboid(player.getLocation().clone().add(-10, 5, -10), player.getLocation().clone().add(10, 5, 10));
                for (BlockLocation blockLocation : cuboid.getBlockList()) {
                    Location location = blockLocation.toLocation(player.getWorld());
                    Material material = materials.get((int) (Math.random() * materials.size()));
                    BlockUtils.setBlockInNativeDataPalette(location, material);

                    Vector3i chunkPosition = new Vector3i(location.getBlockX(), location.getBlockY(), location.getBlockZ());
                    int combinedId = (material.getId() << 4);
                    WrapperPlayServerBlockChange blockChange = new WrapperPlayServerBlockChange(chunkPosition, combinedId);
                    PacketEvents.getAPI().getPlayerManager().sendPacket(player, blockChange);
                }
            });
        }, 0, 10);
    }

    @SubCommand(names = "list", description = "Liste des mondes", weight = RankWeight.ADMIN)
    public void worldList(Player player) {
        List<World> worlds = Bukkit.getWorlds();
        player.sendMessage("§7§m-----------------------------------");
        player.sendMessage(CC.prefix("Il y a un total de §a" + worlds.size() + " §fmondes.", CC.AKIRA_PREFIX));
        player.sendMessage(" ");
        for (World world : worlds) {
            TextComponent textComponent = new TextComponent(CC.prefix("§e" + world.getName() + "§8[§e" +
                    world.getPlayers().size() + "§8] §8» §aSe téléporter", CC.AKIRA_PREFIX));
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
        player.sendMessage(CC.prefix("Vous avez été téléporté dans le monde §e" + world.getName() + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "info", description = "Informations sur un monde", weight = RankWeight.ADMIN)
    public void worldInfo(Player player, @Param(name = "monde") World world) {
        player.sendMessage("§7§m-----------------------------------");
        player.sendMessage(CC.prefix("§e" + world.getName() + "§8[§e" + world.getPlayers().size() + "§8]", CC.AKIRA_PREFIX));
        player.sendMessage("§7§m-----------------------------------");
        player.sendMessage(CC.prefix("§7Joueurs: §f" + world.getPlayers().size(), CC.AKIRA_PREFIX));
        player.sendMessage(CC.prefix("§7Temps: §f" + world.getTime(), CC.AKIRA_PREFIX));
        player.sendMessage(CC.prefix("§7Type: §f" + world.getWorldType(), CC.AKIRA_PREFIX));
        player.sendMessage(CC.prefix("§7Environnement: §f" + world.getEnvironment(), CC.AKIRA_PREFIX));
        player.sendMessage(CC.prefix("§7Difficulté: §f" + world.getDifficulty(), CC.AKIRA_PREFIX));
        player.sendMessage("§7§m-----------------------------------");
    }
}
