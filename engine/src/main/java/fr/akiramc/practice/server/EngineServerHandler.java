package fr.akiramc.practice.server;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.command.CommandHandler;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.overrider.ServerSelectorOverrider;
import fr.akiramc.bukkit.scoreboard.ScoreboardHandler;
import fr.akiramc.bukkit.scoreboard.animation.FancyIp;
import fr.akiramc.bukkit.scoreboard.sidebar.EngineSidebar;
import fr.akiramc.bukkit.scoreboard.sidebar.Sidebar;
import fr.akiramc.bukkit.scoreboard.sidebar.addons.SeparatorSidebarAddon;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.server.addons.lobby.PracticeInfoAddon;
import fr.akiramc.practice.server.addons.lobby.ProfileInformationAddon;
import fr.akiramc.practice.server.addons.match.*;
import fr.akiramc.practice.server.command.WorldCommand;
import fr.akiramc.practice.server.generator.VoidGenerator;
import fr.akiramc.practice.server.listeners.CancelListener;
import fr.akiramc.practice.server.nametag.PracticeNametagAdapter;
import fr.akiramc.practice.server.nametag.PracticeTabAdapter;
import fr.akiramc.practice.server.overrider.PracticeMenuOverrider;
import fr.akiramc.practice.server.updater.PracticeUpdater;
import fr.akiramc.practice.tablist.TablistHandler;
import fr.akiramc.shared.API;
import fr.akiramc.spigot.knockback.KnockbackCommand;
import lombok.Getter;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapelessRecipe;
import org.bukkit.material.MaterialData;
import org.bukkit.plugin.PluginManager;

@Getter
public class EngineServerHandler implements ServerHandler {
    private final PracticeEngine practiceEngine;

    private final TablistHandler tablistHandler;

    private final World world;
    private final World arenasNetherWorld;

    private final Location spawnLocation;

    public EngineServerHandler(PracticeEngine practiceEngine) {
        this.practiceEngine = practiceEngine;
        this.tablistHandler = new TablistHandler(practiceEngine);

        this.arenasNetherWorld = new WorldCreator("arenas_nether").environment(World.Environment.NETHER).generator(new VoidGenerator()).createWorld();
        this.world = Bukkit.getWorld("world");
        this.spawnLocation = new Location(world, 0.5, 142.1, 0.5, 180, 0);

        this.loadWorldSettings();
        this.registerAddons();
        this.registerAdapters();
        this.registerUpdater();
        this.registerCommands();
        this.registerListeners();
        this.registerButtonOverrider();
        this.registerOther();

        ShapelessRecipe recipe = new ShapelessRecipe(new ItemStack(Material.MUSHROOM_SOUP));
        recipe.addIngredient(1, Material.BOWL);
        recipe.addIngredient(1, new MaterialData(Material.INK_SACK, (byte) 3));
        Bukkit.addRecipe(recipe);

        Bukkit.getScheduler().runTaskLater(practiceEngine, () -> {
            KnockbackCommand knockbackCommand = new KnockbackCommand();
            BukkitEngine.getInstance().getCommandHandler().getCommandMap().register("knockback", knockbackCommand);
        }, 4 * 20);

        EngineSidebar.SIDEBAR_END_LINE = "§7§m------------------";
        EngineSidebar.SIDEBAR_START_LINE = "§7§m------------------";

        CC.AKIRA_PREFIX = "";
    }

    private void registerOther() {
        BukkitAPI.setMenuOverrider(new PracticeMenuOverrider(practiceEngine));
    }

    private void registerCommands() {
        CommandHandler commandHandler = BukkitAPI.getCommandHandler();
        commandHandler.registerCommandWithSubCommands(new WorldCommand(practiceEngine));
    }

    private void registerListeners() {
        PluginManager pluginManager = Bukkit.getPluginManager();
        pluginManager.registerEvents(new CancelListener(practiceEngine), practiceEngine);
    }

    private void registerUpdater() {
        API.getServerHandler().setServerUpdater(new PracticeUpdater(practiceEngine));
    }

    private void loadWorldSettings() {
        for (World world : new World[]{world, arenasNetherWorld}) {
            world.setGameRuleValue("doDaylightCycle", "false");
            world.setGameRuleValue("randomTickSpeed", "0");
            world.setGameRuleValue("doMobSpawning", "false");
            world.setGameRuleValue("doFireTick", "false");
            world.setTime(6000);
        }
    }

    private void registerAdapters() {
        BukkitAPI.getNametagHandler().registerAdapter(new PracticeNametagAdapter(practiceEngine));

        tablistHandler.registerAdapter(new PracticeTabAdapter(practiceEngine), 20);
    }

    private void registerAddons() {
        ScoreboardHandler scoreboardHandler = BukkitAPI.getScoreboardHandler();
        Sidebar sidebar = scoreboardHandler.getSidebar(world);
        scoreboardHandler.setSidebarMirror(world, arenasNetherWorld);

        sidebar.updateTitle("§6§lAKIRA §7▏ §fPractice");

        // lobby
        sidebar.registerAddon(new ProfileInformationAddon(practiceEngine));
        sidebar.registerAddon(new PracticeInfoAddon(practiceEngine));

        // practice
        sidebar.registerAddon(new MatchInfoAddon(practiceEngine));
        sidebar.registerAddon(new DuelMatchAddon(practiceEngine));
        sidebar.registerAddon(new FFAMatchAddon(practiceEngine));
        sidebar.registerAddon(new SplitMatchAddon(practiceEngine));
        sidebar.registerAddon(new ReplayMatchAddon(practiceEngine));
        sidebar.registerAddon(new SeparatorSidebarAddon(practiceEngine));

        FancyIp.CENTER_COLOR = ChatColor.WHITE;
        FancyIp.INTERMEDIATE_COLOR = ChatColor.YELLOW;
        FancyIp.MAIN_COLOR = ChatColor.GOLD;
    }

    private void registerButtonOverrider() {
        BukkitAPI.setServerSelectorOverrider(new ServerSelectorOverrider() {
            @Override
            public Button getTeleportToSpawnButton() {
                return new Button() {
                    @Override
                    public ItemStack getItem(Player player) {
                        return new ItemBuilder(Heads.HOUSE_TOY.createItemStack(player))
                                .setName(CC.translateOrDefault(player, "teleport_to_spawn_title", "§3§lRetour au Centre"))
                                .setLore(
                                        CC.translateOrDefault(player, "teleport_to_spawn_lore_1", "§7Permet de retourner au"),
                                        CC.translateOrDefault(player, "teleport_to_spawn_lore_2", "§7centre de la §acarte§f."),
                                        " ",
                                        CC.translate(player, "click_me")
                                ).toItemStack();
                    }

                    @Override
                    public void clicked(Player player, ClickType clickType) {
                        practiceEngine.getProfileHandler().getProfile(player).teleportToSpawn();
                    }
                };
            }

            @Override
            public Button getParkourButton() {
                return new Button() {
                    @Override
                    public ItemStack getItem(Player player) {
                        return new ItemBuilder(Material.INK_SACK).setDurability(1)
                                .setName(CC.translateOrDefault(player, "quit_practice_title", "§c§lQuitter le Practice"))
                                .setLore(
                                        CC.translateOrDefault(player, "quit_practice_lore_1", "§7Permet de quitter le serveur"),
                                        CC.translateOrDefault(player, "quit_practice_lore_2", "§7et de retourner au §alobby§7."),
                                        " ",
                                        CC.translate(player, "click_me")
                                ).toItemStack();
                    }

                    @Override
                    public void clicked(Player player, ClickType clickType) {
                        player.closeInventory();
                        player.kickPlayer(CC.translateOrDefault(player, "quit_practice_success", "§cVous avez quitté le Practice avec succès."));
                    }
                };
            }
        });
    }
}
