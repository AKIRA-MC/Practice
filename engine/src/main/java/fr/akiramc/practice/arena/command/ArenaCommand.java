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
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.Biome;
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
        player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "arena_list_total", "Il y a un total de §a{0} §farènes.", String.valueOf(arenas.size())));
        player.sendMessage(" ");
        for (Arena arena : arenas) {
            player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "arena_list_entry", "§e{0} §8[§e{1}§8] §8» §aSe téléporter", arena.getName(), String.valueOf(arena.getFreePositions().size())));
        }
        player.sendMessage("§7§m-----------------------------------");
    }

    @SubCommand(names = "setglassborders", weight = RankWeight.ADMIN)
    public void setGlassBorders(Player player, @Param(name = "name") Arena arena) {
        arena.setGlassBorders(!arena.isGlassBorders());
        arenaHandler.saveArena(arena);

        player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "arena_glass_borders_toggle", "Vous avez {0}§f les bordures de glass de l'arène §e{1}§f.", 
                (arena.isGlassBorders() ? "§aactivé" : "§cdésactivé"), arena.getName()));
    }

    @SubCommand(names = "create", weight = RankWeight.ADMIN)
    public void createArena(Player player, @Param(name = "name") String name, @Param(name = "icon") Material icon,
                            @Param(name = "data", baseValue = "0") int data) {
        if (arenaHandler.getArena(name) != null) {
            player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "arena_already_exists", "§cCette arène existe déjà."));
            return;
        }

        EngineArena arena = new EngineArena(practiceEngine, name, icon);
        arena.setData((short) data);
        arenaHandler.addArena(arena);
        arenaHandler.saveArena(arena);
        player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "arena_created", "§fVous avez créé l'arène §a{0}§f avec succès.", name));
    }

    @SubCommand(names = "templatecreate", weight = RankWeight.ADMIN)
    public void createArenaFromTemplate(Player player, @Param(name = "name") String name, @Param(name = "icon") Material icon,
                            @Param(name = "data", baseValue = "0") int data) {
        if (arenaHandler.getArena(name) != null) {
            player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "arena_already_exists", "§cCette arène existe déjà."));
            return;
        }

        EngineArena arena = new EngineArena(practiceEngine, name, icon);
        arena.setData((short) data);
        arenaHandler.addArena(arena);
        arenaHandler.saveArena(arena);
        player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "arena_created", "§fVous avez créé l'arène §a{0}§f avec succès.", name));

        Bukkit.getScheduler().runTaskLater(practiceEngine, () -> setSchematicOfArena(player, arena, name), 20L);
        Bukkit.getScheduler().runTaskLater(practiceEngine, () -> setPasteOfArena(player, arena), 40L);
        Bukkit.getScheduler().runTaskLater(practiceEngine, () -> toggleAutomaticPositions(player, arena), 60L);
    }

    @SubCommand(names = "delete", weight = RankWeight.ADMIN)
    public void deleteArena(Player player, @Param(name = "name") String name) {
        EngineArena arena = (EngineArena) arenaHandler.getArena(name);
        if (arena == null) {
            player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "arena_not_found", "§cCette arène n'existe pas."));
            return;
        }

        arenaHandler.removeArena(arena);
        player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "arena_deleted", "§fVous avez supprimé l'arène §a{0}§f avec succès.", name));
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
        if (position >= arena.getFreePositions().size() || position < 0) {
            player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "arena_position_not_found", "§cCette position n'existe pas."));
            return;
        }

        player.teleport(arena.getFreePositions().get(position).getCenter());
        player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "arena_teleported", "Vous avez été téléporté dans l'arène §e{0}§f §8(§e{1}§8).", arena.getName(), String.valueOf(position)));
    }

    @SubCommand(names = "addkit", weight = RankWeight.ADMIN)
    public void addKitToArena(Player player, @Param(name = "name") Arena arena, @Param(name = "kit") Kit kit) {
        if (arena.getKits().contains(kit)) {
            player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "arena_kit_already_added", "§cCe kit est déjà dans cette arène."));
            return;
        }

        arena.addKit(kit);
        arenaHandler.saveArena(arena);
        player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "arena_kit_added", "Vous avez ajouté le kit §e{0}§f à l'arène §e{1}§f.", kit.getName(), arena.getName()));
    }

    @SubCommand(names = "removekit", weight = RankWeight.ADMIN)
    public void removeKitFromArena(Player player, @Param(name = "name") Arena arena, @Param(name = "kit") Kit kit) {
        if (!arena.getKits().contains(kit)) {
            player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "arena_kit_not_found", "§cCe kit n'est pas dans cette arène."));
            return;
        }

        arena.removeKit(kit);
        arenaHandler.saveArena(arena);
        player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "arena_kit_removed", "Vous avez supprimé le kit §e{0}§f de l'arène §e{1}§f.", kit.getName(), arena.getName()));
    }

    @SubCommand(names = "seticon", weight = RankWeight.ADMIN)
    public void setIconOfArena(Player player, @Param(name = "name") Arena arena, @Param(name = "icon") Material icon) {
        arena.setIcon(icon);
        arenaHandler.saveArena(arena);

        player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "arena_icon_changed", "Vous avez changé l'icône de l'arène §e{0}§f.", arena.getName()));
    }

    @SubCommand(names = "setbreakblocks", weight = RankWeight.ADMIN)
    public void setBreakBlocksOfArena(Player player, @Param(name = "name") Arena arena) {
        arena.setCanBreakBlocks(!arena.isCanBreakBlocks());
        arenaHandler.saveArena(arena);

        player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "arena_break_blocks_toggle", "Vous avez {0}§f la permission de casser des blocs dans l'arène §e{1}§f.", 
                (arena.isCanBreakBlocks() ? "§aactivé" : "§cdésactivé"), arena.getName()));
    }

    @SubCommand(names = "setname", weight = RankWeight.ADMIN)
    public void setNameOfArena(Player player, @Param(name = "name") Arena arena, @Param(name = "newName") String newName) {
        arena.setName(newName);
        arenaHandler.saveArena(arena);

        player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "arena_name_changed", "Vous avez changé le nom de l'arène §e{0}§f.", arena.getName()));
    }

    @SubCommand(names = "save", weight = RankWeight.ADMIN)
    public void saveArena(Player player, @Param(name = "name") Arena arena) {
        arenaHandler.saveArena(arena);

        player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "arena_saved", "Vous avez sauvegardé l'arène §e{0}§f.", arena.getName()));
    }

    @SubCommand(names = "setcorner1", weight = RankWeight.ADMIN)
    public void setCorner1OfArena(Player player, @Param(name = "name") Arena arena) {
        arena.setCorner1(player.getLocation());
        arenaHandler.saveArena(arena);

        player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "arena_corner1_set", "Successfully set the first corner of arena §e{0}§f.", arena.getName()));
    }

    @SubCommand(names = "setcorner2", weight = RankWeight.ADMIN)
    public void setCorner2OfArena(Player player, @Param(name = "name") Arena arena) {
        arena.setCorner2(player.getLocation());
        arenaHandler.saveArena(arena);

        player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "arena_corner2_set", "Successfully set the second corner of arena §e{0}§f.", arena.getName()));
    }

    @SubCommand(names = "setpaste", weight = RankWeight.ADMIN)
    public void setPasteOfArena(Player player, @Param(name = "name") Arena arena) {
        arena.setPasteLocation(player.getLocation());
        arenaHandler.saveArena(arena);

        player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "arena_paste_location_set", "Successfully set the paste location of arena §e{0}§f.", arena.getName()));
    }

    @SubCommand(names = "setcenter", weight = RankWeight.ADMIN)
    public void setCenterOfArena(Player player, @Param(name = "name") Arena arena) {
        arena.setCenter(player.getLocation());
        arenaHandler.saveArena(arena);

        player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "arena_center_set", "Successfully set the center of arena §e{0}§f.", arena.getName()));
    }

    @SubCommand(names = "setspawn1", weight = RankWeight.ADMIN)
    public void setSpawn1OfArena(Player player, @Param(name = "name") Arena arena) {
        arena.setSpawn1(player.getLocation());
        arenaHandler.saveArena(arena);

        player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "arena_spawn1_set", "Successfully set the first spawn of arena §e{0}§f.", arena.getName()));
    }

    @SubCommand(names = "setspawn2", weight = RankWeight.ADMIN)
    public void setSpawn2OfArena(Player player, @Param(name = "name") Arena arena) {
        arena.setSpawn2(player.getLocation());
        arenaHandler.saveArena(arena);

        player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "arena_spawn2_set", "Successfully set the second spawn of arena §e{0}§f.", arena.getName()));
    }

    @SubCommand(names = "positioninfo", weight = RankWeight.ADMIN)
    public void positionInfo(Player player, @Param(name = "name") Arena arena, @Param(name = "position") int position) {
        if (position >= arena.getPositions().size() || position < 0) {
            player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "arena_position_not_found", "§cCette position n'existe pas."));
            return;
        }

        ArenaPosition arenaPosition = arena.getPositions().get(position);

        player.sendMessage("§7§m-----------------------------------");
        player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "arena_position_info_header", "§e{0} §8(§e{1}§8) {2}", arena.getName(), String.valueOf(position), (arenaPosition.isValid() ? "§a✔" : "§c✘")));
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

        player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "arena_max_height_changed", "Vous avez changé la hauteur maximale de l'arène §e{0}§f.", arena.getName()));
    }

    @SubCommand(names = "setschematic", weight = RankWeight.ADMIN)
    public void setSchematicOfArena(Player player, @Param(name = "name") Arena arena, @Param(name = "schematic") String schematicName) {
        arena.setSchematicName(schematicName);
        arenaHandler.saveArena(arena);

        player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "arena_schematic_changed", "Vous avez changé le schéma de l'arène §e{0}§f.", arena.getName()));
    }

    @SubCommand(names = "toggleautomaticpositions", weight = RankWeight.ADMIN)
    public void toggleAutomaticPositions(Player player, @Param(name = "name") Arena arena) {
        EngineArena engineArena = (EngineArena) arena;

        engineArena.setAutomaticPositions(!engineArena.isAutomaticPositions());
        arenaHandler.saveArena(arena);

        player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "arena_automatic_positions_toggle", "Vous avez {0}§f la création automatique des positions de l'arène §e{1}§f.", 
                (engineArena.isAutomaticPositions() ? "§aactivé" : "§cdésactivé"), arena.getName()));
    }

    @SubCommand(names = "setcustombiome", weight = RankWeight.ADMIN)
    public void setCustomBiomeOfArena(Player player, @Param(name = "name") Arena arena, @Param(name = "biome") String biomeName) {
        EngineArena engineArena = (EngineArena) arena;
        Biome biome;
        try {
            biome = Biome.valueOf(biomeName.toUpperCase());
        } catch (IllegalArgumentException e) {
            player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "arena_invalid_biome", "§cCe biome n'existe pas."));
            return;
        }

        engineArena.setCustomBiome(biome);
        arenaHandler.saveArena(engineArena);
        player.sendMessage("done");
    }
}
