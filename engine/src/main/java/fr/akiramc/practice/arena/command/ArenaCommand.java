package fr.akiramc.practice.arena.command;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.command.annotations.MainCommand;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.command.annotations.SubCommand;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.schematics.Schematic;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.arena.*;
import fr.akiramc.practice.kit.Kit;
import fr.akiramc.shared.rank.RankWeight;
import lombok.RequiredArgsConstructor;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.io.File;
import java.util.Collection;

@RequiredArgsConstructor
@MainCommand(names = "arena", helpCommand = "help", weight = RankWeight.ADMIN, description = "Gestion des arènes", displayName = "Arènes")
public class ArenaCommand {
    private final PracticeEngine practiceEngine;
    private final EngineArenaHandler arenaHandler;

    @SubCommand(names = "list", description = "Liste des arènes", weight = RankWeight.ADMIN)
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

    @SubCommand(names = "setglassborders", description = "Bordures de glass", weight = RankWeight.ADMIN)
    public void setGlassBorders(Player player, @Param(name = "name") Arena arena) {
        arena.setGlassBorders(!arena.isGlassBorders());
        arenaHandler.saveArena(arena);

        player.sendMessage(CC.prefix("Vous avez " + (arena.isGlassBorders() ? "§aactivé" : "§cdésactivé") +
                "§f les bordures de glass de l'arène §e" + arena.getName() + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "create", description = "Créer une arène", weight = RankWeight.ADMIN)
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

    @SubCommand(names = "delete", description = "Supprimer une arène", weight = RankWeight.ADMIN)
    public void deleteArena(Player player, @Param(name = "name") String name) {
        EngineArena arena = (EngineArena) arenaHandler.getArena(name);
        if (arena == null) {
            player.sendMessage(CC.prefix("§cCette arène n'existe pas.", CC.AKIRA_PREFIX));
            return;
        }

        arenaHandler.removeArena(arena);
        player.sendMessage(CC.prefix("§fVous avez supprimé l'arène §a" + name + "§f avec succès.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "info", description = "Informations sur une arène", weight = RankWeight.ADMIN)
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

    @SubCommand(names = "tp", description = "Se téléporter dans une arène", weight = RankWeight.ADMIN)
    public void teleportToArena(Player player, @Param(name = "name") Arena arena, @Param(name = "position") int position) {
        if (position >= arena.getPositions().size() || position < 0) {
            player.sendMessage(CC.prefix("§cCette position n'existe pas.", CC.AKIRA_PREFIX));
            return;
        }

        player.teleport(arena.getPositions().get(position).getCenter());
        player.sendMessage(CC.prefix("Vous avez été téléporté dans l'arène §e" + arena.getName() + "§f §8(§e" + position + "§8).", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "addkit", description = "Ajouter un kit à une arène", weight = RankWeight.ADMIN)
    public void addKitToArena(Player player, @Param(name = "name") Arena arena, @Param(name = "kit") Kit kit) {
        if (arena.getKits().contains(kit)) {
            player.sendMessage(CC.prefix("§cCe kit est déjà dans cette arène.", CC.AKIRA_PREFIX));
            return;
        }

        arena.addKit(kit);
        arenaHandler.saveArena(arena);
        player.sendMessage(CC.prefix("Vous avez ajouté le kit §e" + kit.getName() + "§f à l'arène §e" + arena.getName() + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "removekit", description = "Supprimer un kit d'une arène", weight = RankWeight.ADMIN)
    public void removeKitFromArena(Player player, @Param(name = "name") Arena arena, @Param(name = "kit") Kit kit) {
        if (!arena.getKits().contains(kit)) {
            player.sendMessage(CC.prefix("§cCe kit n'est pas dans cette arène.", CC.AKIRA_PREFIX));
            return;
        }

        arena.removeKit(kit);
        arenaHandler.saveArena(arena);
        player.sendMessage(CC.prefix("Vous avez supprimé le kit §e" + kit.getName() + "§f de l'arène §e" + arena.getName() + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "addposition", description = "Ajouter une position à une arène", weight = RankWeight.ADMIN)
    public void addPositionToArena(Player player, @Param(name = "name") Arena arena) {
        EngineArenaPosition position = new EngineArenaPosition(practiceEngine, player.getLocation());

        arena.addPosition(position);
        arenaHandler.saveArena(arena);

        int number = arena.getPositions().size() - 1;

        player.sendMessage(CC.prefix("Vous avez ajouté une position à l'arène §e" + arena.getName() + "§f §8(§e" + number + "§8).", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "removeposition", description = "Supprimer une position d'une arène", weight = RankWeight.ADMIN)
    public void removePositionFromArena(Player player, @Param(name = "name") Arena arena, @Param(name = "position") int position) {
        if (position >= arena.getPositions().size() || position < 0) {
            player.sendMessage(CC.prefix("§cCette position n'existe pas.", CC.AKIRA_PREFIX));
            return;
        }

        arena.removePosition(arena.getPositions().get(position));
        arenaHandler.saveArena(arena);

        player.sendMessage(CC.prefix("Vous avez supprimé la position §e" + position + "§f de l'arène §e" + arena.getName() + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "seticon", description = "Changer l'icône d'une arène", weight = RankWeight.ADMIN)
    public void setIconOfArena(Player player, @Param(name = "name") Arena arena, @Param(name = "icon") Material icon) {
        arena.setIcon(icon);
        arenaHandler.saveArena(arena);

        player.sendMessage(CC.prefix("Vous avez changé l'icône de l'arène §e" + arena.getName() + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "setbreakblocks", description = "Changer la permission de casser des blocs dans une arène", weight = RankWeight.ADMIN)
    public void setBreakBlocksOfArena(Player player, @Param(name = "name") Arena arena) {
        arena.setCanBreakBlocks(!arena.isCanBreakBlocks());
        arenaHandler.saveArena(arena);

        player.sendMessage(CC.prefix("Vous avez " + (arena.isCanBreakBlocks() ? "§aactivé" : "§cdésactivé") +
                "§f la permission de casser des blocs dans l'arène §e" + arena.getName() + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "setname", description = "Changer le nom d'une arène", weight = RankWeight.ADMIN)
    public void setNameOfArena(Player player, @Param(name = "name") Arena arena, @Param(name = "newName") String newName) {
        arena.setName(newName);
        arenaHandler.saveArena(arena);

        player.sendMessage(CC.prefix("Vous avez changé le nom de l'arène §e" + arena.getName() + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "save", description = "Sauvegarder une arène", weight = RankWeight.ADMIN)
    public void saveArena(Player player, @Param(name = "name") Arena arena) {
        arenaHandler.saveArena(arena);

        player.sendMessage(CC.prefix("Vous avez sauvegardé l'arène §e" + arena.getName() + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "setcorner1", description = "Définir le premier coin d'une arène", weight = RankWeight.ADMIN)
    public void setCorner1OfArena(Player player, @Param(name = "name") Arena arena, @Param(name = "position") int position) {
        if (position >= arena.getPositions().size() || position < 0) {
            player.sendMessage(CC.prefix("§cCette position n'existe pas.", CC.AKIRA_PREFIX));
            return;
        }

        ArenaPosition arenaPosition = arena.getPositions().get(position);
        arenaPosition.setCorner1(player.getLocation());
        arenaHandler.saveArena(arena);

        player.sendMessage(CC.prefix("Vous avez défini le premier coin de l'arène §e" + arena.getName() + "§f §8(§e" + position + "§8).", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "setcorner2", description = "Définir le deuxième coin d'une arène", weight = RankWeight.ADMIN)
    public void setCorner2OfArena(Player player, @Param(name = "name") Arena arena, @Param(name = "position") int position) {
        if (position >= arena.getPositions().size() || position < 0) {
            player.sendMessage(CC.prefix("§cCette position n'existe pas.", CC.AKIRA_PREFIX));
            return;
        }

        ArenaPosition arenaPosition = arena.getPositions().get(position);
        arenaPosition.setCorner2(player.getLocation());
        arenaHandler.saveArena(arena);

        player.sendMessage(CC.prefix("Vous avez défini le deuxième coin de l'arène §e" + arena.getName() + "§f §8(§e" + position + "§8).", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "setpaste", description = "Définir le point de paste d'une arène", weight = RankWeight.ADMIN)
    public void setPasteOfArena(Player player, @Param(name = "name") Arena arena, @Param(name = "position") int position) {
        if (position >= arena.getPositions().size() || position < 0) {
            player.sendMessage(CC.prefix("§cCette position n'existe pas.", CC.AKIRA_PREFIX));
            return;
        }

        ArenaPosition arenaPosition = arena.getPositions().get(position);
        arenaPosition.setPasteLocation(player.getLocation());
        arenaHandler.saveArena(arena);

        player.sendMessage(CC.prefix("Vous avez défini le point de paste de l'arène §e" + arena.getName() + "§f §8(§e" + position + "§8).", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "setcenter", description = "Définir le centre d'une arène", weight = RankWeight.ADMIN)
    public void setCenterOfArena(Player player, @Param(name = "name") Arena arena, @Param(name = "position") int position) {
        if (position >= arena.getPositions().size() || position < 0) {
            player.sendMessage(CC.prefix("§cCette position n'existe pas.", CC.AKIRA_PREFIX));
            return;
        }

        ArenaPosition arenaPosition = arena.getPositions().get(position);
        arenaPosition.setCenter(player.getLocation());
        arenaHandler.saveArena(arena);

        player.sendMessage(CC.prefix("Vous avez défini le centre de l'arène §e" + arena.getName() + "§f §8(§e" + position + "§8).", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "setspawn1", description = "Définir le premier spawn d'une arène", weight = RankWeight.ADMIN)
    public void setSpawn1OfArena(Player player, @Param(name = "name") Arena arena, @Param(name = "position") int position) {
        if (position >= arena.getPositions().size() || position < 0) {
            player.sendMessage(CC.prefix("§cCette position n'existe pas.", CC.AKIRA_PREFIX));
            return;
        }

        ArenaPosition arenaPosition = arena.getPositions().get(position);
        arenaPosition.setSpawn1(player.getLocation());
        arenaHandler.saveArena(arena);

        player.sendMessage(CC.prefix("Vous avez défini le premier spawn de l'arène §e" + arena.getName() + "§f §8(§e" + position + "§8).", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "setspawn2", description = "Définir le deuxième spawn d'une arène", weight = RankWeight.ADMIN)
    public void setSpawn2OfArena(Player player, @Param(name = "name") Arena arena, @Param(name = "position") int position) {
        if (position >= arena.getPositions().size() || position < 0) {
            player.sendMessage(CC.prefix("§cCette position n'existe pas.", CC.AKIRA_PREFIX));
            return;
        }

        ArenaPosition arenaPosition = arena.getPositions().get(position);
        arenaPosition.setSpawn2(player.getLocation());
        arenaHandler.saveArena(arena);

        player.sendMessage(CC.prefix("Vous avez défini le deuxième spawn de l'arène §e" + arena.getName() + "§f §8(§e" + position + "§8).", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "positioninfo", description = "Informations sur une position d'une arène", weight = RankWeight.ADMIN)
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

    @SubCommand(names = "tpcorner1", description = "Se téléporter au premier coin d'une position d'une arène", weight = RankWeight.ADMIN)
    public void teleportToCorner1OfArena(Player player, @Param(name = "name") Arena arena, @Param(name = "position") int position) {
        if (position >= arena.getPositions().size() || position < 0) {
            player.sendMessage(CC.prefix("§cCette position n'existe pas.", CC.AKIRA_PREFIX));
            return;
        }

        ArenaPosition arenaPosition = arena.getPositions().get(position);
        player.teleport(arenaPosition.getCorner1());
        player.sendMessage(CC.prefix("Vous avez été téléporté au premier coin de l'arène §e" + arena.getName() +
                "§f §8(§e" + position + "§8).", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "tpcorner2", description = "Se téléporter au deuxième coin d'une position d'une arène", weight = RankWeight.ADMIN)
    public void teleportToCorner2OfArena(Player player, @Param(name = "name") Arena arena, @Param(name = "position") int position) {
        if (position >= arena.getPositions().size() || position < 0) {
            player.sendMessage(CC.prefix("§cCette position n'existe pas.", CC.AKIRA_PREFIX));
            return;
        }

        ArenaPosition arenaPosition = arena.getPositions().get(position);
        player.teleport(arenaPosition.getCorner2());
        player.sendMessage(CC.prefix("Vous avez été téléporté au deuxième coin de l'arène §e" + arena.getName() +
                "§f §8(§e" + position + "§8).", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "tpcenter", description = "Se téléporter au centre d'une position d'une arène", weight = RankWeight.ADMIN)
    public void teleportToCenterOfArena(Player player, @Param(name = "name") Arena arena, @Param(name = "position") int position) {
        if (position >= arena.getPositions().size() || position < 0) {
            player.sendMessage(CC.prefix("§cCette position n'existe pas.", CC.AKIRA_PREFIX));
            return;
        }

        ArenaPosition arenaPosition = arena.getPositions().get(position);
        player.teleport(arenaPosition.getCenter());
        player.sendMessage(CC.prefix("Vous avez été téléporté au centre de l'arène §e" + arena.getName() + "§f §8(§e" + position + "§8).", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "tpspawn1", description = "Se téléporter au premier spawn d'une position d'une arène", weight = RankWeight.ADMIN)
    public void teleportToSpawn1OfArena(Player player, @Param(name = "name") Arena arena, @Param(name = "position") int position) {
        if (position >= arena.getPositions().size() || position < 0) {
            player.sendMessage(CC.prefix("§cCette position n'existe pas.", CC.AKIRA_PREFIX));
            return;
        }

        ArenaPosition arenaPosition = arena.getPositions().get(position);
        player.teleport(arenaPosition.getSpawn1());
        player.sendMessage(CC.prefix("Vous avez été téléporté au premier spawn de l'arène §e" + arena.getName()
                + "§f §8(§e" + position + "§8).", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "tpspawn2", description = "Se téléporter au deuxième spawn d'une position d'une arène", weight = RankWeight.ADMIN)
    public void teleportToSpawn2OfArena(Player player, @Param(name = "name") Arena arena, @Param(name = "position") int position) {
        if (position >= arena.getPositions().size() || position < 0) {
            player.sendMessage(CC.prefix("§cCette position n'existe pas.", CC.AKIRA_PREFIX));
            return;
        }

        ArenaPosition arenaPosition = arena.getPositions().get(position);
        player.teleport(arenaPosition.getSpawn2());
        player.sendMessage(CC.prefix("Vous avez été téléporté au deuxième spawn de l'arène §e" + arena.getName() +
                "§f §8(§e" + position + "§8).", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "tppaste", description = "Se téléporter au point de paste d'une position d'une arène", weight = RankWeight.ADMIN)
    public void teleportToPasteOfArena(Player player, @Param(name = "name") Arena arena, @Param(name = "position") int position) {
        if (position >= arena.getPositions().size() || position < 0) {
            player.sendMessage(CC.prefix("§cCette position n'existe pas.", CC.AKIRA_PREFIX));
            return;
        }

        ArenaPosition arenaPosition = arena.getPositions().get(position);
        player.teleport(arenaPosition.getPasteLocation());
        player.sendMessage(CC.prefix("Vous avez été téléporté au point de paste de l'arène §e" + arena.getName() +
                "§f §8(§e" + position + "§8).", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "setmaxheight", description = "Changer la hauteur maximale d'une arène", weight = RankWeight.ADMIN)
    public void setMaxHeightOfArena(Player player, @Param(name = "name") Arena arena, @Param(name = "height") int height) {
        arena.setMaxHeight(height);
        arenaHandler.saveArena(arena);

        player.sendMessage(CC.prefix("Vous avez changé la hauteur maximale de l'arène §e" + arena.getName() + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "setschematic", description = "Changer le schéma d'une arène", weight = RankWeight.ADMIN)
    public void setSchematicOfArena(Player player, @Param(name = "name") Arena arena, @Param(name = "schematic") String schematicName) {
        arena.setSchematicName(schematicName);
        arenaHandler.saveArena(arena);

        player.sendMessage(CC.prefix("Vous avez changé le schéma de l'arène §e" + arena.getName() + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "duplicate", description = "Dupliquer une arène", weight = RankWeight.ADMIN)
    public void duplicateArena(Player player, @Param(name = "name") Arena arena) {
        String schematicName = arena.getSchematicName();
        if (schematicName == null) {
            player.sendMessage(CC.prefix("§cCette arène n'a pas de schéma.", CC.AKIRA_PREFIX));
            return;
        }

        Schematic schematic = new Schematic(new File(BukkitAPI.getPlugin().getDataFolder(), "schematics/" + schematicName + ".schematic"));
        schematic.paste(player.getLocation(), false);

        EngineArenaPosition position0 = (EngineArenaPosition) arena.getPositions().get(0);
        double xDiff = player.getLocation().getX() - position0.getPasteLocation().getX();
        double zDiff = player.getLocation().getZ() - position0.getPasteLocation().getZ();
        double yDiff = player.getLocation().getY() - position0.getPasteLocation().getY();

        EngineArenaPosition newPosition = new EngineArenaPosition(practiceEngine, player.getLocation());
        // set the values of the new position by comparing the distance between the first position and the player's location
        newPosition.setCorner1(position0.getCorner1().clone().add(xDiff, yDiff, zDiff));
        newPosition.setCorner2(position0.getCorner2().clone().add(xDiff, yDiff, zDiff));
        newPosition.setCenter(position0.getCenter().clone().add(xDiff, yDiff, zDiff));
        newPosition.setSpawn1(position0.getSpawn1().clone().add(xDiff, yDiff, zDiff));
        newPosition.setSpawn2(position0.getSpawn2().clone().add(xDiff, yDiff, zDiff));
        newPosition.setPasteLocation(player.getLocation());
        arena.addPosition(newPosition);
        arenaHandler.saveArena(arena);

        player.sendMessage(CC.prefix("Vous avez dupliqué l'arène §e" + arena.getName() + "§f.", CC.AKIRA_PREFIX));
    }
}
