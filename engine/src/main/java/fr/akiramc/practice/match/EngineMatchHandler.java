package fr.akiramc.practice.match;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.event.PacketListenerPriority;
import com.hazelcast.map.IMap;
import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.command.CommandHandler;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.arena.EngineArena;
import fr.akiramc.practice.arena.EngineArenaPosition;
import fr.akiramc.practice.kit.EngineKit;
import fr.akiramc.practice.kit.Kit;
import fr.akiramc.practice.match.collection.CounterCollection;
import fr.akiramc.practice.match.collection.MatchCollection;
import fr.akiramc.practice.match.command.MatchesCommands;
import fr.akiramc.practice.match.command.SpectatorCommand;
import fr.akiramc.practice.match.kits.MatchKit;
import fr.akiramc.practice.match.listener.MatchDataListener;
import fr.akiramc.practice.match.listener.MatchListener;
import fr.akiramc.practice.match.queue.QueueGlobalTask;
import fr.akiramc.practice.match.recalculation.EloRecalculation;
import fr.akiramc.practice.match.task.ArenaUpdaterTask;
import fr.akiramc.practice.match.task.MatchGlassTask;
import fr.akiramc.practice.profile.EnginePracticeProfile;
import fr.akiramc.practice.profile.PracticeProfile;
import fr.akiramc.practice.profile.queue.ProfileQueue;
import fr.akiramc.shared.ClientAPI;
import fr.akiramc.shared.profile.practice.PracticeSeason;
import fr.akiramc.shared.util.TimeUtil;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.tuple.Triple;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.PluginManager;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

@Getter
@Setter
public class EngineMatchHandler implements MatchHandler {
    private final PracticeEngine practiceEngine;

    private final IMap<String, EngineMatch> matchesMap;
    private final MatchCollection matchCollection;
    private final CounterCollection counterCollection;

    private final List<EngineMatch> matches = new ArrayList<>();

    private int playersInMatch = 0;
    private int playersInQueue = 0;

    private final QueueGlobalTask queueGlobalTask;
    private final MatchGlassTask globalMatchGlassTask;

    private final EloRecalculation eloRecalculationProcess;
    private boolean eloRecalculation = false;

    private final Map<Kit, List<PracticeProfile>> queues = new HashMap<>();

    private final List<Triple<Location, Material, Byte>> arenaUpdaterBlocks = new ArrayList<>();

    public EngineMatchHandler(PracticeEngine practiceEngine) {
        this.practiceEngine = practiceEngine;

        this.matchCollection = new MatchCollection(practiceEngine);
        this.counterCollection = new CounterCollection(practiceEngine);
        this.matchesMap = ClientAPI.getInstance().getHazelcastHandler().getMap("practice_matches");
        this.matchesMap.clear();

        this.queueGlobalTask = new QueueGlobalTask(practiceEngine, this);
        this.globalMatchGlassTask = new MatchGlassTask(practiceEngine, this);
        new ArenaUpdaterTask(practiceEngine, this);

        PluginManager pluginManager = practiceEngine.getServer().getPluginManager();
        pluginManager.registerEvents(new MatchListener(practiceEngine, this), practiceEngine);
        pluginManager.registerEvents(new MatchDataListener(practiceEngine, this), practiceEngine);

        PacketEvents.getAPI().getEventManager().registerListener(new MatchListener(practiceEngine, this), PacketListenerPriority.MONITOR);

        this.eloRecalculationProcess = new EloRecalculation(practiceEngine);

        CommandHandler commandHandler = BukkitAPI.getCommandHandler();
        commandHandler.registerCommands(new MatchesCommands(practiceEngine, this));
        commandHandler.registerCommands(new SpectatorCommand(practiceEngine));

        practiceEngine.getExecutorService().scheduleAtFixedRate(() -> {
            int matchPlayersSize = 0;
            for (EngineMatch match : matches) {
                matchPlayersSize += match.getMatchPlayers().size();
            }
            this.playersInMatch = matchPlayersSize;

            int queuePlayersSize = 0;
            for (PracticeProfile profile : practiceEngine.getProfileHandler().getOnlineProfiles()) {
                if (!profile.getQueues().isEmpty()) {
                    queuePlayersSize++;
                }
            }
            this.playersInQueue = queuePlayersSize;
        }, 0, 500, TimeUnit.MILLISECONDS);

        MatchKit.initKits(practiceEngine);
    }

    @Override
    public void addQueuePlayer(PracticeProfile profile, Kit kit) {
        List<PracticeProfile> profiles = queues.computeIfAbsent(kit, k -> new ArrayList<>());
        profiles.add(profile);
    }

    @Override
    public void removeQueuePlayer(PracticeProfile profile, Kit kit) {
        List<PracticeProfile> profiles = queues.get(kit);
        if (profiles != null) {
            profiles.remove(profile);
        }
    }

    @Override
    public Collection<Match> getMatches() {
        return Collections.unmodifiableCollection(matches);
    }

    @Override
    public ItemStack getMatchOverviewItem(Player player, Match match) {
        long currentTime = System.currentTimeMillis();
        PracticeSeason season = Arrays.stream(PracticeSeason.values()).filter(practiceSeason -> practiceSeason.getStartDate() <= currentTime && practiceSeason.getEndDate() >= currentTime)
                .findFirst().orElse(PracticeSeason.ONE);
        List<String> lore = new ArrayList<>(Arrays.asList(
                " ",
                CC.translateOrDefault(player, "match_overview_info_header", "§6┃ §f§lInformations"),
                CC.translateOrDefault(player, "match_overview_info_date", " §6▪ §fDate: §e{0}", TimeUtil.formatDate(match.getStartTime())),
                CC.translateOrDefault(player, "match_overview_info_kit", " §6▪ §fKit: §e{0}", match.getKit().getName()),
                CC.translateOrDefault(player, "match_overview_info_arena", " §6▪ §fArène: §e{0}", 
                    (match.getArena() == null ? CC.translateOrDefault(player, "match_overview_unknown_arena", "§cUnknown") : match.getArena().getFormattedName())),
                CC.translateOrDefault(player, "match_overview_info_duration", " §6▪ §fDurée: §e{0}", TimeUtil.niceTimeOM(match.getDuration())),
                CC.translateOrDefault(player, "match_overview_info_season", " §e▪ §fSaison: §e{0}", season.getName()),
                " ",
                CC.translateOrDefault(player, "match_overview_winner_header", "§2┃ §a§lGagnant")
        ));
        // Winners display with Elo changes if ranked
        match.getWinningTeam().getMatchPlayers().forEach(matchPlayer -> {
            if (match.isRanked()) {
                lore.add(CC.translateOrDefault(player, "match_overview_winner_player_ranked", 
                        " §a▪ §f{0} §a(+{1})", matchPlayer.getName() == null ? "null" : matchPlayer.getName(), String.valueOf(match.getEloChanges())));
            } else {
                lore.add(CC.translateOrDefault(player, "match_overview_winner_player", 
                        " §a▪ §f{0}", matchPlayer.getName() == null ? "null" : matchPlayer.getName()));
            }
        });

        lore.add(" ");
        lore.add(CC.translateOrDefault(player, "match_overview_loser_header", "§4┃ §c§lPerdant:"));
        
        // Losers display with Elo changes if ranked
        match.getLosingTeam().getMatchPlayers().forEach(matchPlayer -> {
            if (match.isRanked()) {
                lore.add(CC.translateOrDefault(player, "match_overview_loser_player_ranked", 
                        " §c▪ §f{0} §c(-{1})", matchPlayer.getName() == null ? "null" : matchPlayer.getName(), String.valueOf(match.getEloChanges())));
            } else {
                lore.add(CC.translateOrDefault(player, "match_overview_loser_player", 
                        " §c▪ §f{0}", matchPlayer.getName() == null ? "null" : matchPlayer.getName()));
            }
        });
        lore.add(" ");

        EngineMatch engineMatch = (EngineMatch) match;
        if (engineMatch.getManualNullified() != null) {
            lore.add(CC.translateOrDefault(player, "match_overview_nullified", "§4▪ §cMatch nullifié manuellement"));
            lore.add(" ");
        }

        ItemBuilder builder = new ItemBuilder(match.getKit().getIconStack(player))
                .hideItemFlags()
                .setName(CC.translateOrDefault(player, "match_overview_title", "§6§lMatch {0}", match.getId()))
                .setLore(lore);
        if (match.isRanked()) {
            builder.addEnchant(Enchantment.DURABILITY, 1);
        }

        ItemStack itemStack = builder.toItemStack();
        if (itemStack.getType() == Material.GOLDEN_APPLE && match.isRanked()) {
            itemStack.removeEnchantment(Enchantment.DURABILITY);
            itemStack.setDurability((short) 1);
        }
        return itemStack;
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
    public void loadMatch(String id, Consumer<Match> callback) {
        if (matchesMap.containsKey(id)) {
            matchesMap.getAsync(id).thenAccept(callback);
        } else {
            matchCollection.loadMatch(id).subscribe(engineMatch -> {
                if (engineMatch == null) {
                    callback.accept(null);
                    return;
                }

                matchesMap.putAsync(id, engineMatch);
                callback.accept(engineMatch);
            });
        }
    }

    @Override
    public Match getMatch(String id) {
        if (matchesMap.containsKey(id)) {
            return matchesMap.get(id);
        } else {
            EngineMatch match = matchCollection.loadMatch(id).block();
            if (match != null) {
                matchesMap.putAsync(id, match);
            }
            return match;
        }
    }

    @Override
    public void saveMatch(Match match) {
        EngineMatch engineMatch = (EngineMatch) match;
        this.matchesMap.putAsync(match.getId(), engineMatch);
        this.matchCollection.saveMatch(engineMatch).doOnError(Throwable::printStackTrace).subscribe();
    }

    @Override
    public void forceSaveMatchSync(Match match) {
        EngineMatch engineMatch = (EngineMatch) match;
        this.matchCollection.saveMatch(engineMatch).doOnError(Throwable::printStackTrace).block();
    }

    @Override
    public EngineMatch getMatch(Location location) {
        return this.matches.stream().filter(match -> match.getArena().getPositions().stream()
                .filter(arenaPosition -> arenaPosition.getCenter().getWorld().equals(location.getWorld()))
                .anyMatch(position -> position.getCenter().distance(location) <= 150)).findFirst().orElse(null);
    }

    @Override
    public List<PracticeProfile> getQueueingProfiles(Kit kit) {
        return new ArrayList<>(queues.getOrDefault(kit, new ArrayList<>()));
    }

    @Override
    public boolean createMatch(ProfileQueue queueA, ProfileQueue queueB) {
        EnginePracticeProfile profileA = (EnginePracticeProfile) queueA.getPracticeProfile();
        EnginePracticeProfile profileB = (EnginePracticeProfile) queueB.getPracticeProfile();
        EngineKit kit = (EngineKit) queueA.getKit();
        Player playerA = profileA.getPlayer();
        Player playerB = profileB.getPlayer();

        if (playerB == null || playerA == null) {
            return false;
        }

        EngineArena arena = practiceEngine.getArenaHandler().getRandomArena(kit);
        if (arena == null) {
            return false;
        }
        EngineArenaPosition position = arena.getFreePosition();
        if (position == null) {
            return false;
        }

        if (!profileA.isInLobby() || !profileB.isInLobby()) {
            return false;
        }

        profileA.removeQueue(queueA);
        profileB.removeQueue(queueB);

        EngineMatch match = new EngineMatch(practiceEngine, kit, arena, position, queueA.isRanked(), false);

        EngineMatchTeam teamA = new EngineMatchTeam(practiceEngine, match, profileA.getDisplayName());
        teamA.addMatchPlayer(new EngineMatchPlayer(practiceEngine, match, teamA, profileA.getName(), profileA.getUniqueId()));

        EngineMatchTeam teamB = new EngineMatchTeam(practiceEngine, match, profileB.getDisplayName());
        teamB.addMatchPlayer(new EngineMatchPlayer(practiceEngine, match, teamB, profileB.getName(), profileB.getUniqueId()));

        match.setTeamA(teamA);
        match.setTeamB(teamB);
        match.createStartTask();
        return true;
    }

    @Override
    public int getEloChanges(int winnerElo, int loserElo) {
        int k = 31;
        double expectedOutcome = 1.0 / (1 + Math.pow(10, (double) (loserElo - winnerElo) / 400));
        int changes = (int) Math.round(k * (1 - expectedOutcome));

        return changes == 0 ? 1 : changes;
    }
}