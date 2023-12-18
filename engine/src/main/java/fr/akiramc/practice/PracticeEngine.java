package fr.akiramc.practice;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.command.CommandHandler;
import fr.akiramc.bukkit.scoreboard.ScoreboardHandler;
import fr.akiramc.bukkit.scoreboard.sidebar.Sidebar;
import fr.akiramc.practice.addons.ProfileInformationAddon;
import fr.akiramc.practice.arena.Arena;
import fr.akiramc.practice.arena.EngineArenaHandler;
import fr.akiramc.practice.arena.command.ArenaCommand;
import fr.akiramc.practice.duel.EngineDuelHandler;
import fr.akiramc.practice.duel.command.DuelCommand;
import fr.akiramc.practice.kit.command.KitCommand;
import fr.akiramc.practice.commands.WorldCommand;
import fr.akiramc.practice.arena.command.type.ArenaType;
import fr.akiramc.practice.kit.command.types.KitType;
import fr.akiramc.practice.kit.EngineKitHandler;
import fr.akiramc.practice.kit.Kit;
import fr.akiramc.practice.listeners.CancelListener;
import fr.akiramc.practice.match.command.MatchCommand;
import fr.akiramc.practice.match.listener.MatchDataListener;
import fr.akiramc.practice.match.listener.MatchListener;
import fr.akiramc.practice.profile.listener.ProfileListener;
import fr.akiramc.practice.match.EngineMatchHandler;
import fr.akiramc.practice.party.EnginePartyHandler;
import fr.akiramc.practice.profile.EngineProfileHandler;
import fr.akiramc.practice.updater.PracticeUpdater;
import fr.akiramc.shared.API;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

@Getter
public class PracticeEngine extends JavaPlugin implements Practice.Implementation {
    @Getter
    private static PracticeEngine instance;

    private EngineProfileHandler profileHandler;
    private EngineArenaHandler arenaHandler;
    private EngineKitHandler kitHandler;
    private EngineMatchHandler matchHandler;
    private EnginePartyHandler partyHandler;
    private EngineDuelHandler duelHandler;

    private World world;
    private Location spawnLocation;

    @Override
    public void onEnable() {
        Practice.setImplementation(instance = this);

        API.getServerHandler().setServerUpdater(new PracticeUpdater(this));

        new WorldCreator("arenas").createWorld();

        // other handlers
        this.profileHandler = new EngineProfileHandler(this);
        this.kitHandler = new EngineKitHandler(this);
        this.arenaHandler = new EngineArenaHandler(this);
        this.matchHandler = new EngineMatchHandler(this);
        this.partyHandler = new EnginePartyHandler(this);
        this.duelHandler = new EngineDuelHandler(this);

        // register listeners & commands at the end
        this.registerCommands();
        this.registerListeners();

        // spawn stuff (& change)
        this.world = Bukkit.getWorld("world");
        this.spawnLocation = new Location(world, 0.5, 64.0, 0.5, 0, 0);
        this.loadWorldSettings();

        // register addons
        this.registerAddons();
    }

    private void loadWorldSettings() {
        world.setGameRuleValue("doDaylightCycle", "false");
        world.setGameRuleValue("randomTickSpeed", "0");
        world.setGameRuleValue("doMobSpawning", "false");
        world.setGameRuleValue("doFireTick", "false");
        world.setTime(6000);
    }

    private void registerAddons() {
        ScoreboardHandler scoreboardHandler = BukkitAPI.getScoreboardHandler();
        Sidebar sidebar = scoreboardHandler.getSidebar(world);
        scoreboardHandler.setSidebarMirror(world, Bukkit.getWorld("arenas"));

        sidebar.registerAddon(new ProfileInformationAddon(this));
    }

    private void registerCommands() {
        CommandHandler commandHandler = BukkitAPI.getCommandHandler();

        commandHandler.registerType(new ArenaType(arenaHandler), Arena.class);
        commandHandler.registerType(new KitType(kitHandler), Kit.class);

        commandHandler.registerCommands(new DuelCommand(duelHandler));
        commandHandler.registerCommands(new MatchCommand(this, matchHandler));

        commandHandler.registerCommandWithSubCommands(new WorldCommand(this));
        commandHandler.registerCommandWithSubCommands(new ArenaCommand(arenaHandler));
        commandHandler.registerCommandWithSubCommands(new KitCommand(kitHandler));
    }

    private void registerListeners() {
        PluginManager pluginManager = Bukkit.getPluginManager();

        pluginManager.registerEvents(new ProfileListener(profileHandler), this);
        pluginManager.registerEvents(new CancelListener(this), this);
        pluginManager.registerEvents(new MatchListener(this, matchHandler), this);
        pluginManager.registerEvents(new MatchDataListener(this, matchHandler), this);
    }

    @Override
    public JavaPlugin getPlugin() {
        return this;
    }
}
