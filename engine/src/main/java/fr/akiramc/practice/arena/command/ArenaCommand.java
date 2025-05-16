package fr.akiramc.practice.arena.command;

import fr.akiramc.bukkit.command.annotations.MainCommand;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.command.annotations.SubCommand;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.arena.Arena;
import fr.akiramc.practice.arena.ArenaPosition;
import fr.akiramc.practice.arena.EngineArena;
import fr.akiramc.practice.arena.EngineArenaHandler;
import fr.akiramc.practice.kit.Kit;
import fr.akiramc.shared.rank.RankWeight;
import lombok.RequiredArgsConstructor;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.Collection;

@RequiredArgsConstructor
@MainCommand(names = "arena", helpCommand = "help", weight = RankWeight.ADMIN, displayName = "Arènes")
public class ArenaCommand {
    private final PracticeEngine practiceEngine;
    private final EngineArenaHandler arenaHandler;

    @SubCommand(names = "list", weight = RankWeight.ADMIN)
    public void arenasList(Player player) {
        Collection<Arena> arenas = arenaHandler.getArenas();

        player.sendMessage("§7§m-----------------------------------");
        player.sendMessage(CC.prefix("Il y a un total de §a" + arenas.size() + " §farènes.", CC.AKIRA_PREFIX));
        player.sendMessage(" ");
        for (Arena arena : arenas) {
            player.sendMessage(CC.prefix("§e" + arena.getName() + " §8[§e" + arena.getPositions().size() + "§8] §8» §aSe téléporter", CC.AKIRA_PREFIX));
        }
        player.sendMessage("§7§m-----------------------------------");
    }

    @SubCommand(names = "setglassborders", weight = RankWeight.ADMIN)
    public void setGlassBorders(Player player, @Param(name = "name") Arena arena) {
        arena.setGlassBorders(!arena.isGlassBorders());
        arenaHandler.saveArena(arena);

        player.sendMessage(CC.prefix("Vous avez " + (arena.isGlassBorders() ? "§aactivé" : "§cdésactivé") +
                "§f les bordures de glass de l'arène §e" + arena.getName() + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "create", weight = RankWeight.ADMIN)
    public void createArena(Player player, @Param(name = "name") String name, @Param(name = "icon") Material icon,
                            @Param(name = "data", baseValue = "0") int data) {
        if (arenaHandler.getArena(name) != null) {
            player.sendMessage(CC.prefix("§cCette arène existe déjà.", CC.AKIRA_PREFIX));
            return;
        }

        EngineArena arena = new EngineArena(name, icon);
        arena.setData((short) data);
        arenaHandler.addArena(arena);
        arenaHandler.saveArena(arena);
        player.sendMessage(CC.prefix("§fVous avez créé l'arène §a" + name + "§f avec succès.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "delete", weight = RankWeight.ADMIN)
    public void deleteArena(Player player, @Param(name = "name") String name) {
        EngineArena arena = (EngineArena) arenaHandler.getArena(name);
        if (arena == null) {
            player.sendMessage(CC.prefix("§cCette arène n'existe pas.", CC.AKIRA_PREFIX));
            return;
        }

        arenaHandler.removeArena(arena);
        player.sendMessage(CC.prefix("§fVous avez supprimé l'arène §a" + name + "§f avec succès.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "info", weight = RankWeight.ADMIN)
    public void arenaInfo(Player player, @Param(name = "name") Arena arena) {
        player.sendMessage("§7§m-----------------------------------");
        player.sendMessage(CC.prefix("§e" + arena.getName() + " §8[§e" + arena.getPositions().size() + "§8]", CC.AKIRA_PREFIX));
        for (int i = 0; i < arena.getPositions().size(); i++) {
            ArenaPosition arenaPosition = arena.getPositions().get(i);

            TextComponent textComponent = new TextComponent(" §8» §e" + i + " §8(§aSe téléporter§8) " +
                    (arenaPosition.isValid() ? "§a✔" : "§c✘"));
            textComponent.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/arena tp " + arena.getName() + " " + i));
            player.spigot().sendMessage(textComponent);
        }
        player.sendMessage("§7§m-----------------------------------");
        TextComponent kitsComponent = new TextComponent(CC.prefix("§7Kits: §f" + arena.getKits().size(), CC.AKIRA_PREFIX));
        kitsComponent.setHoverEvent(CC.hover("§a" + String.join("§7, §a", arena.getKits().stream().map(Kit::getName).toArray(String[]::new))));
        player.spigot().sendMessage(kitsComponent);
        player.sendMessage(CC.prefix("§7Break Blocks: §f" + arena.isCanBreakBlocks(), CC.AKIRA_PREFIX));
        player.sendMessage("§7§m-----------------------------------");
    }

    @SubCommand(names = "tp", weight = RankWeight.ADMIN)
    public void teleportToArena(Player player, @Param(name = "name") Arena arena, @Param(name = "position") int position) {
        if (position >= arena.getPositions().size() || position < 0) {
            player.sendMessage(CC.prefix("§cCette position n'existe pas.", CC.AKIRA_PREFIX));
            return;
        }

        player.teleport(arena.getPositions().get(position).getCenter());
        player.sendMessage(CC.prefix("Vous avez été téléporté dans l'arène §e" + arena.getName() + "§f §8(§e" + position + "§8).", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "addkit", weight = RankWeight.ADMIN)
    public void addKitToArena(Player player, @Param(name = "name") Arena arena, @Param(name = "kit") Kit kit) {
        if (arena.getKits().contains(kit)) {
            player.sendMessage(CC.prefix("§cCe kit est déjà dans cette arène.", CC.AKIRA_PREFIX));
            return;
        }

        arena.addKit(kit);
        arenaHandler.saveArena(arena);
        player.sendMessage(CC.prefix("Vous avez ajouté le kit §e" + kit.getName() + "§f à l'arène §e" + arena.getName() + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "removekit", weight = RankWeight.ADMIN)
    public void removeKitFromArena(Player player, @Param(name = "name") Arena arena, @Param(name = "kit") Kit kit) {
        if (!arena.getKits().contains(kit)) {
            player.sendMessage(CC.prefix("§cCe kit n'est pas dans cette arène.", CC.AKIRA_PREFIX));
            return;
        }

        arena.removeKit(kit);
        arenaHandler.saveArena(arena);
        player.sendMessage(CC.prefix("Vous avez supprimé le kit §e" + kit.getName() + "§f de l'arène §e" + arena.getName() + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "seticon", weight = RankWeight.ADMIN)
    public void setIconOfArena(Player player, @Param(name = "name") Arena arena, @Param(name = "icon") Material icon) {
        arena.setIcon(icon);
        arenaHandler.saveArena(arena);

        player.sendMessage(CC.prefix("Vous avez changé l'icône de l'arène §e" + arena.getName() + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "setbreakblocks", weight = RankWeight.ADMIN)
    public void setBreakBlocksOfArena(Player player, @Param(name = "name") Arena arena) {
        arena.setCanBreakBlocks(!arena.isCanBreakBlocks());
        arenaHandler.saveArena(arena);

        player.sendMessage(CC.prefix("Vous avez " + (arena.isCanBreakBlocks() ? "§aactivé" : "§cdésactivé") +
                "§f la permission de casser des blocs dans l'arène §e" + arena.getName() + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "setname", weight = RankWeight.ADMIN)
    public void setNameOfArena(Player player, @Param(name = "name") Arena arena, @Param(name = "newName") String newName) {
        arena.setName(newName);
        arenaHandler.saveArena(arena);

        player.sendMessage(CC.prefix("Vous avez changé le nom de l'arène §e" + arena.getName() + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "save", weight = RankWeight.ADMIN)
    public void saveArena(Player player, @Param(name = "name") Arena arena) {
        arenaHandler.saveArena(arena);

        player.sendMessage(CC.prefix("Vous avez sauvegardé l'arène §e" + arena.getName() + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "setcorner1", weight = RankWeight.ADMIN)
    public void setCorner1OfArena(Player player, @Param(name = "name") Arena arena) {
        arena.setCorner1(player.getLocation());
        arenaHandler.saveArena(arena);

        player.sendMessage(CC.prefix("Successfully set the first corner of arena §e" + arena.getName() + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "setcorner2", weight = RankWeight.ADMIN)
    public void setCorner2OfArena(Player player, @Param(name = "name") Arena arena) {
        arena.setCorner2(player.getLocation());
        arenaHandler.saveArena(arena);

        player.sendMessage(CC.prefix("Successfully set the second corner of arena §e" + arena.getName() + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "setpaste", weight = RankWeight.ADMIN)
    public void setPasteOfArena(Player player, @Param(name = "name") Arena arena) {
        arena.setPasteLocation(player.getLocation());
        arenaHandler.saveArena(arena);

        player.sendMessage(CC.prefix("Successfully set the paste location of arena §e" + arena.getName() + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "setcenter", weight = RankWeight.ADMIN)
    public void setCenterOfArena(Player player, @Param(name = "name") Arena arena) {
        arena.setCenter(player.getLocation());
        arenaHandler.saveArena(arena);

        player.sendMessage(CC.prefix("Successfully set the center of arena §e" + arena.getName() + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "setspawn1", weight = RankWeight.ADMIN)
    public void setSpawn1OfArena(Player player, @Param(name = "name") Arena arena) {
        arena.setSpawn1(player.getLocation());
        arenaHandler.saveArena(arena);

        player.sendMessage(CC.prefix("Successfully set the first spawn of arena §e" + arena.getName() + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "setspawn2", weight = RankWeight.ADMIN)
    public void setSpawn2OfArena(Player player, @Param(name = "name") Arena arena) {
        arena.setSpawn2(player.getLocation());
        arenaHandler.saveArena(arena);

        player.sendMessage(CC.prefix("Successfully set the second spawn of arena §e" + arena.getName() + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "positioninfo", weight = RankWeight.ADMIN)
    public void positionInfo(Player player, @Param(name = "name") Arena arena, @Param(name = "position") int position) {
        if (position >= arena.getPositions().size() || position < 0) {
            player.sendMessage(CC.prefix("§cCette position n'existe pas.", CC.AKIRA_PREFIX));
            return;
        }

        ArenaPosition arenaPosition = arena.getPositions().get(position);

        player.sendMessage("§7§m-----------------------------------");
        player.sendMessage(CC.prefix("§e" + arena.getName() + " §8(§e" + position + "§8) " + (arenaPosition.isValid() ? "§a✔" : "§c✘"), CC.AKIRA_PREFIX));
        player.sendMessage("§7§m-----------------------------------");

        TextComponent corner1Component = new TextComponent(CC.prefix("§7Corner 1: §f" + arenaPosition.getCorner1().getBlockX() +
                " " + arenaPosition.getCorner1().getBlockY() + " " + arenaPosition.getCorner1().getBlockZ(), CC.AKIRA_PREFIX));
        corner1Component.setHoverEvent(CC.hover("§aCliquez pour vous téléporter"));
        corner1Component.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/arena tpcorner1 " + arena.getName() + " " + position));
        player.spigot().sendMessage(corner1Component);

        TextComponent corner2Component = new TextComponent(CC.prefix("§7Corner 2: §f" + arenaPosition.getCorner2().getBlockX() +
                " " + arenaPosition.getCorner2().getBlockY() + " " + arenaPosition.getCorner2().getBlockZ(), CC.AKIRA_PREFIX));
        corner2Component.setHoverEvent(CC.hover("§aCliquez pour vous téléporter"));
        corner2Component.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/arena tpcorner2 " + arena.getName() + " " + position));
        player.spigot().sendMessage(corner2Component);

        TextComponent centerComponent = new TextComponent(CC.prefix("§7Center: §f" + arenaPosition.getCenter().getBlockX() +
                " " + arenaPosition.getCenter().getBlockY() + " " + arenaPosition.getCenter().getBlockZ(), CC.AKIRA_PREFIX));
        centerComponent.setHoverEvent(CC.hover("§aCliquez pour vous téléporter"));
        centerComponent.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/arena tpcenter " + arena.getName() + " " + position));
        player.spigot().sendMessage(centerComponent);

        TextComponent spawn1Component = new TextComponent(CC.prefix("§7Spawn 1: §f" + arenaPosition.getSpawn1().getBlockX() +
                " " + arenaPosition.getSpawn1().getBlockY() + " " + arenaPosition.getSpawn1().getBlockZ(), CC.AKIRA_PREFIX));
        spawn1Component.setHoverEvent(CC.hover("§aCliquez pour vous téléporter"));
        spawn1Component.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/arena tpspawn1 " + arena.getName() + " " + position));
        player.spigot().sendMessage(spawn1Component);

        TextComponent spawn2Component = new TextComponent(CC.prefix("§7Spawn 2: §f" + arenaPosition.getSpawn2().getBlockX() +
                " " + arenaPosition.getSpawn2().getBlockY() + " " + arenaPosition.getSpawn2().getBlockZ(), CC.AKIRA_PREFIX));
        spawn2Component.setHoverEvent(CC.hover("§aCliquez pour vous téléporter"));
        spawn2Component.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/arena tpspawn2 " + arena.getName() + " " + position));
        player.spigot().sendMessage(spawn2Component);

        player.sendMessage("§7§m-----------------------------------");
    }

    @SubCommand(names = "setmaxheight", weight = RankWeight.ADMIN)
    public void setMaxHeightOfArena(Player player, @Param(name = "name") Arena arena, @Param(name = "height") int height) {
        arena.setMaxHeight(height);
        arenaHandler.saveArena(arena);

        player.sendMessage(CC.prefix("Vous avez changé la hauteur maximale de l'arène §e" + arena.getName() + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "setschematic", weight = RankWeight.ADMIN)
    public void setSchematicOfArena(Player player, @Param(name = "name") Arena arena, @Param(name = "schematic") String schematicName) {
        arena.setSchematicName(schematicName);
        arenaHandler.saveArena(arena);

        player.sendMessage(CC.prefix("Vous avez changé le schéma de l'arène §e" + arena.getName() + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "toggleautomaticpositions", weight = RankWeight.ADMIN)
    public void toggleAutomaticPositions(Player player, @Param(name = "name") Arena arena) {
        EngineArena engineArena = (EngineArena) arena;

        engineArena.setAutomaticPositions(!engineArena.isAutomaticPositions());
        arenaHandler.saveArena(arena);

        player.sendMessage(CC.prefix("Vous avez " + (engineArena.isAutomaticPositions() ? "§aactivé" : "§cdésactivé") +
                "§f la création automatique des positions de l'arène §e" + arena.getName() + "§f.", CC.AKIRA_PREFIX));
    }
}
