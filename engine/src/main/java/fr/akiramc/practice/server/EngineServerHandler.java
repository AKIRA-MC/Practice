package fr.akiramc.practice.server;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.command.CommandHandler;
import fr.akiramc.bukkit.effect.entity.FakeEntity;
import fr.akiramc.bukkit.effect.entity.defaults.HumanFakeEntity;
import fr.akiramc.bukkit.effect.entity.handler.FakeEntityInteractionHandler;
import fr.akiramc.bukkit.hologram.HologramBuilder;
import fr.akiramc.bukkit.hologram.line.SpacerLine;
import fr.akiramc.bukkit.hologram.line.TextLine;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.overrider.ServerSelectorOverrider;
import fr.akiramc.bukkit.picture.PictureBuilder;
import fr.akiramc.bukkit.scoreboard.ScoreboardHandler;
import fr.akiramc.bukkit.scoreboard.animation.FancyIp;
import fr.akiramc.bukkit.scoreboard.sidebar.Sidebar;
import fr.akiramc.bukkit.util.Skin;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.server.addons.lobby.PracticeInfoAddon;
import fr.akiramc.practice.server.addons.lobby.ProfileInformationAddon;
import fr.akiramc.practice.server.addons.match.*;
import fr.akiramc.practice.server.command.WorldCommand;
import fr.akiramc.practice.server.damager.LobbyDamager;
import fr.akiramc.practice.server.generator.VoidGenerator;
import fr.akiramc.practice.server.listeners.CancelListener;
import fr.akiramc.practice.server.nametag.PracticeNametagAdapter;
import fr.akiramc.practice.server.nametag.PracticeTabAdapter;
import fr.akiramc.practice.server.overrider.PracticeMenuOverrider;
import fr.akiramc.practice.server.updater.PracticeUpdater;
import fr.akiramc.practice.tablist.TablistHandler;
import fr.akiramc.shared.API;
import lombok.Getter;
import lombok.SneakyThrows;
import net.akiramc.spigot.knockback.KnockbackCommand;
import org.bukkit.*;
import org.bukkit.block.BlockFace;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapelessRecipe;
import org.bukkit.material.MaterialData;
import org.bukkit.plugin.PluginManager;
import org.imanity.imanityspigot.arena.v2.api.ArenaAPI;
import org.imanity.imanityspigot.arena.v2.command.ArenaCommand;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;

@Getter
public class EngineServerHandler implements ServerHandler {
    private final PracticeEngine practiceEngine;

    private final TablistHandler tablistHandler;

    private final World world;
    private final World arenasWorld;
    private final World arenasNetherWorld;

    private final Location spawnLocation;

    public EngineServerHandler(PracticeEngine practiceEngine) {
        this.practiceEngine = practiceEngine;
        this.tablistHandler = new TablistHandler(practiceEngine);

        this.arenasNetherWorld = new WorldCreator("arenas_nether").environment(World.Environment.NETHER).generator(new VoidGenerator()).createWorld();
        this.world = Bukkit.getWorld("world");
        this.arenasWorld = ArenaAPI.createOrGetVoidWorld("arenas");
        this.spawnLocation = new Location(world, 0.5, 142.1, 0.5, 180, 0);

        this.loadWorldSettings();
        this.registerAddons();
        this.registerAdapters();
        this.registerUpdater();
        this.registerCommands();
        this.registerListeners();
        this.registerButtonOverrider();
        this.registerOther();
        this.spawnMisc();

        ShapelessRecipe recipe = new ShapelessRecipe(new ItemStack(Material.MUSHROOM_SOUP));
        recipe.addIngredient(1, Material.BOWL);
        recipe.addIngredient(1, new MaterialData(Material.INK_SACK, (byte) 3));
        Bukkit.addRecipe(recipe);

        LobbyDamager.init(this);
        //new DamagerTask(practiceEngine);

        Bukkit.getScheduler().runTaskLater(practiceEngine, () -> {
            KnockbackCommand knockbackCommand = new KnockbackCommand();
            BukkitEngine.getInstance().getCommandHandler().getCommandMap().register("knockback", knockbackCommand);

            ArenaCommand arenaCommand = new ArenaCommand();
            BukkitEngine.getInstance().getCommandHandler().getCommandMap().register("arena", new Command("arenas") {
                @Override
                public boolean execute(CommandSender commandSender, String s, String[] strings) {
                    return arenaCommand.onCommand(commandSender, this, s, strings);
                }
            });
        }, 4 * 20);

        CC.AKIRA_PREFIX = "";

        spawnPicture();
    }

    private void spawnMisc() {
        Location location = new Location(world, 13.5, 141, -12.5, 45, 0);
        HumanFakeEntity fakeEntity = BukkitAPI.getEffectHandler().getFakeEntityHandler().spawnHumanEntity(location.clone());
        fakeEntity.setSkin(new Skin(
                "ewogICJ0aW1lc3RhbXAiIDogMTc1MjY4NzM4OTUxNCwKICAicHJvZmlsZUlkIiA6ICI1NGZmZGQwNTU0MDM0NTI2YjBjNzU4YW" +
                        "QyOWJiNTQyYSIsCiAgInByb2ZpbGVOYW1lIiA6ICJzaHJpbXBzbWFzaGVyIiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ" +
                        "1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWN" +
                        "yYWZ0Lm5ldC90ZXh0dXJlLzI3YjliZjZjODM1MzAzYzdiYjM2Y2NjMTkwNmYxYjk0ZjM2ZjIwZTYxZDUzM2YwMGYwNzEyY2U" +
                        "2ODQ2MTEzMzciLAogICAgICAibWV0YWRhdGEiIDogewogICAgICAgICJtb2RlbCIgOiAic2xpbSIKICAgICAgfQogICAgfSw" +
                        "KICAgICJDQVBFIiA6IHsKICAgICAgInVybCIgOiAiaHR0cDovL3RleHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS9jZDl" +
                        "kODJhYjE3ZmQ5MjAyMmRiZDRhODZjZGU0YzM4MmE3NTQwZTExN2ZhZTdiOWEyODUzNjU4NTA1YTgwNjI1IgogICAgfQogIH0" +
                        "KfQ==",
                "PYajOQXAbX7QyXwMkJMHsVoZhBvR/AlAZvBJdfOLBlqOOcvtC8yqKkazWnGNENaEXWE3IfhdzZ/Za8LBnzpxVI0lSNukdttIPB" +
                        "W8z6DmjjDWKKHsNqUc0j4fPUj1D4HOSOnfRslkTSxARNV6dmpIuO/oGeLhHUf9HadgPfBzSVYmMsuf4DtZiWrvsMgjGP4LjPo" +
                        "JOUdJQpRVqVpD2H9lCKIdthD8j4q0Dkp3zYTEXDVIqqfzomjs9xFK4IfNk9kdypjBEN6XyM1T2kIwX9YaF4mNBw1RB0Cbr8TP" +
                        "Qzm2gDQdD18fo8MyvTEzrClC1YFT5aRpJFxT5mItqm8chfD1CMFGlrXMFrAA5tC5zXq8T51UxVaQTTSEExByzhR+3M9Ih39JS" +
                        "MSpXX4NXB6EULjMq7UBUdcVYPlHtHcf/s0k2In0lRRXchAMdOMn+3M4pkugggF2VltcgerVsMRgesewZEEWK04QEhIg1S3Q9p" +
                        "vJBgeac6eDTPMz1a8tW0fYJ0lOujnt71JsEBdVZbaa152x9+DzdIwcuUCKZrkvu9KAqXX9kJJAJ7vZhKHCS1Y9IhEL7heUVx5" +
                        "oNdo+ou+yS/H5xJa04wbS2fl4OiLg8tEekc5wslmBxk5obIuTOJRqn2KgHItZO8x7FVsQQW5xGxCguqiifZFwBAz1q3mG0AyX" +
                        "oj4="
        ));
        fakeEntity.setInteractionHandler(new FakeEntityInteractionHandler() {
            @Override
            public void onInteract(FakeEntity fakeEntity, Player player, boolean b) {
                player.performCommand("shop");
            }
        });

        HologramBuilder hologramBuilder = new HologramBuilder(location.add(0, 2.1, 0));
        hologramBuilder.line(new TextLine("§6§lPRACTICE SHOP"));
        hologramBuilder.line(new TextLine("§f§l» §b§lClick §f§l«"));
        hologramBuilder.build();

        Location prizeLocation = new Location(world, -14.5, 142, -24.5, 0, 0);
        HologramBuilder prizeHologramBuilder = new HologramBuilder(prizeLocation);
        prizeHologramBuilder.line(new TextLine("§f§m+---§e§m---§6§m----------§e§m---§f§m---+"));
        prizeHologramBuilder.line(new TextLine("§6§lPRACTICE PRIZES"));
        prizeHologramBuilder.line(SpacerLine.createSmall());
        prizeHologramBuilder.line(new TextLine("§6#1 Global §8» §f200 euros"));
        prizeHologramBuilder.line(new TextLine("§7#2 Global §8» §f125 euros"));
        prizeHologramBuilder.line(new TextLine("§e#3 Global §8» §f75 euros"));
        prizeHologramBuilder.line(SpacerLine.createSmall());
        prizeHologramBuilder.line(new TextLine("§6#1 Any Kit §8» §f50 euros"));
        prizeHologramBuilder.line(new TextLine("§f§m+---§e§m---§6§m----------§e§m---§f§m---+"));
        prizeHologramBuilder.build();
    }

    @SneakyThrows
    private void spawnPicture() {
        File image = new File(practiceEngine.getDataFolder(), "images/banner.png");
        BufferedImage bufferedImage = ImageIO.read(image);

        Location location = new Location(Bukkit.getWorld("world"), -14.5, 145, -8.5);

        PictureBuilder builder = new PictureBuilder(bufferedImage, location, BlockFace.EAST);
        builder.builder();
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
        for (World world : new World[]{world, arenasWorld, arenasNetherWorld}) {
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
        scoreboardHandler.setSidebarMirror(world, arenasWorld);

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
