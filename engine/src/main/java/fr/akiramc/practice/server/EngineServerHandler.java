package fr.akiramc.practice.server;

import com.github.retrooper.packetevents.PacketEvents;
import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.command.CommandHandler;
import fr.akiramc.bukkit.scoreboard.ScoreboardHandler;
import fr.akiramc.bukkit.scoreboard.sidebar.Sidebar;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.server.listeners.CancelListener;
import fr.akiramc.practice.server.addons.ProfileInformationAddon;
import fr.akiramc.practice.server.command.WorldCommand;
import fr.akiramc.practice.server.listeners.FixListener;
import fr.akiramc.practice.server.nametag.PracticeNametagAdapter;
import fr.akiramc.practice.server.updater.PracticeUpdater;
import fr.akiramc.shared.API;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.plugin.PluginManager;
import spg.lgdev.knockback.KnockbackCommand;

@Getter
public class EngineServerHandler implements ServerHandler {
    private final PracticeEngine practiceEngine;

    private final World world;
    private final World arenasWorld;

    private final Location spawnLocation;

    public EngineServerHandler(PracticeEngine practiceEngine) {
        this.practiceEngine = practiceEngine;

        this.arenasWorld = new WorldCreator("arenas").createWorld();
        this.world = Bukkit.getWorld("world");
        this.spawnLocation = new Location(world, 0.5, 174.0, 0.5, 0, 0);

        this.loadWorldSettings();
        this.registerAddons();
        this.registerNametagAdapter();
        this.registerUpdater();
        this.registerCommands();
        this.registerListeners();

        PacketEvents.getAPI().getEventManager().registerListener(new FixListener(practiceEngine));

        // todo remove (it restores the imanity spigot knockback command)
        Bukkit.getScheduler().runTaskLater(practiceEngine, () -> {
            KnockbackCommand knockbackCommand = new KnockbackCommand();
            BukkitEngine.getInstance().getCommandHandler().getCommandMap().register("knockback", knockbackCommand);
        }, 4 * 20);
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
        world.setGameRuleValue("doDaylightCycle", "false");
        world.setGameRuleValue("randomTickSpeed", "0");
        world.setGameRuleValue("doMobSpawning", "false");
        world.setGameRuleValue("doFireTick", "false");
        world.setTime(6000);
    }

    private void registerNametagAdapter() {
        BukkitAPI.getNametagHandler().registerAdapter(new PracticeNametagAdapter(practiceEngine));
    }

    private void registerAddons() {
        ScoreboardHandler scoreboardHandler = BukkitAPI.getScoreboardHandler();
        Sidebar sidebar = scoreboardHandler.getSidebar(world);
        scoreboardHandler.setSidebarMirror(world, Bukkit.getWorld("arenas"));

        sidebar.registerAddon(new ProfileInformationAddon(practiceEngine));
    }
}
