package fr.akiramc.practice.match;

import com.hazelcast.map.IMap;
import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.command.CommandHandler;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.match.collection.MatchCollection;
import fr.akiramc.practice.match.command.MatchCommand;
import fr.akiramc.practice.match.listener.MatchDataListener;
import fr.akiramc.practice.match.listener.MatchListener;
import fr.akiramc.shared.ClientAPI;
import fr.akiramc.shared.util.TimeUtil;
import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.PluginManager;

import java.util.*;
import java.util.function.Consumer;

public class EngineMatchHandler implements MatchHandler {
    private final PracticeEngine practiceEngine;

    private final IMap<UUID, EngineMatch> matchesMap;
    private final MatchCollection matchCollection;

    private final List<EngineMatch> matches = new ArrayList<>();

    public EngineMatchHandler(PracticeEngine practiceEngine) {
        this.practiceEngine = practiceEngine;

        this.matchCollection = new MatchCollection(practiceEngine);
        this.matchesMap = ClientAPI.getInstance().getHazelcastHandler().getHzcInstance().getMap("practice_matches");
        this.matchesMap.clear();

        PluginManager pluginManager = practiceEngine.getServer().getPluginManager();
        pluginManager.registerEvents(new MatchListener(practiceEngine, this), practiceEngine);
        pluginManager.registerEvents(new MatchDataListener(practiceEngine, this), practiceEngine);

        CommandHandler commandHandler = BukkitAPI.getCommandHandler();
        commandHandler.registerCommands(new MatchCommand(practiceEngine, this));
    }

    @Override
    public Collection<Match> getMatches() {
        return Collections.unmodifiableCollection(matches);
    }

    @Override
    public ItemStack getMatchOverviewItem(Match match) {
        List<String> lore = new ArrayList<>(Arrays.asList(
                " ",
                "§8┃ §7Informations :",
                " §8» §7Date : §e" + TimeUtil.formatDate(match.getStartTime()),
                " §8» §7Kit : §e" + match.getKit().getName(),
                " §8» §7Arène : §e" + match.getArena().getName(),
                " §8» §7Durée : §e" + TimeUtil.niceTimeOM(match.getDuration()),
                " ",
                "§8┃ §aGagnant :"
        ));
        match.getWinningTeam().getMatchPlayers().forEach(matchPlayer -> lore.add(" §8» §f" + matchPlayer.getName()));

        lore.add(" ");
        lore.add("§8┃ §cPerdant :");
        match.getLosingTeam().getMatchPlayers().forEach(matchPlayer -> lore.add(" §8» §f" + matchPlayer.getName()));
        lore.add(" ");

        return new ItemBuilder(match.getKit().getIconStack()).hideItemFlags().setName("§e§lMatch " + match.getId()).setLore(lore).toItemStack();
    }

    @Override
    public void addMatch(Match match) {
        this.matches.add((EngineMatch) match);
    }

    @Override
    public void removeMatch(Match match) {
        this.matches.remove((EngineMatch) match);
    }

    @Override
    public void loadMatch(UUID uuid, Consumer<Match> callback) {
        System.out.println("Loading match " + uuid);
        if (matchesMap.containsKey(uuid)) {
            System.out.println("Match " + uuid + " is already loaded.");
            matchesMap.getAsync(uuid).thenAccept(engineMatch -> {
                System.out.println("Found match " + uuid + " in cache.");
                callback.accept(engineMatch);
                System.out.println("Callback accepted.");
            });
        } else {
            System.out.println("Match " + uuid + " is not loaded.");
            matchCollection.loadMatch(uuid).subscribe(engineMatch -> {
                System.out.println("Found match " + uuid + " in database.");
                if (engineMatch == null) {
                    System.out.println("Match " + uuid + " is null.");
                    callback.accept(null);
                    System.out.println("Callback accepted.");
                    return;
                }

                System.out.println("Match " + uuid + " is not null.");
                matchesMap.putAsync(uuid, engineMatch);
                System.out.println("Match " + uuid + " is now in cache.");
                callback.accept(engineMatch);
                System.out.println("Callback accepted.");
            });
        }
    }

    @Override
    public Collection<Match> loadMatches(Collection<UUID> uuids) {
        List<Match> matches = new ArrayList<>();

        for (UUID uuid : uuids) {
            this.loadMatch(uuid, match -> {
                if (match != null) {
                    matches.add(match);
                }
            });
        }

        return matches;
    }

    @Override
    public void saveMatch(Match match) {
        this.matchesMap.putAsync(match.getUniqueId(), (EngineMatch) match);
        this.matchCollection.saveMatch((EngineMatch) match).doOnError(Throwable::printStackTrace).subscribe();
    }

    @Override
    public EngineMatch getMatch(Location location) {
        return this.matches.stream().filter(match -> match.getArena().getPositions().stream()
                .anyMatch(position -> position.getCenter().distance(location) <= 150)).findFirst().orElse(null);
    }
}
