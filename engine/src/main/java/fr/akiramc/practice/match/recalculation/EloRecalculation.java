package fr.akiramc.practice.match.recalculation;

import com.mongodb.client.model.Filters;
import com.mongodb.client.model.UpdateOneModel;
import com.mongodb.client.model.WriteModel;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.kit.Kit;
import fr.akiramc.practice.match.EngineMatch;
import fr.akiramc.practice.match.EngineMatchHandler;
import fr.akiramc.practice.match.MatchHandler;
import fr.akiramc.practice.profile.EngineProfileHandler;
import fr.akiramc.practice.profile.data.EngineProfileData;
import fr.akiramc.practice.profile.data.ProfileData;
import fr.akiramc.shared.profile.practice.PracticeSeason;
import fr.akiramc.shared.profile.practice.statistics.WrapperPracticeStatisticData;
import org.bson.Document;
import org.bukkit.Bukkit;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

public class EloRecalculation {
    private final PracticeEngine practiceEngine;
    private final ExecutorService parallelExecutor;

    // Cache maps pour éviter les lookups répétés
    private Map<UUID, EngineProfileData> profileCache;
    private Map<String, List<EngineMatch>> playerMatchesCache;

    public EloRecalculation(PracticeEngine practiceEngine) {
        this.practiceEngine = practiceEngine;
        // Thread pool pour paralléliser certaines opérations
        this.parallelExecutor = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors());
    }

    public void start() {
        MatchHandler matchHandler = practiceEngine.getMatchHandler();
        matchHandler.setEloRecalculation(true);

        // Sauvegarde et kick des joueurs
        Bukkit.getOnlinePlayers().forEach(player -> {
            ProfileData profile = practiceEngine.getProfileHandler().getProfileData(player.getUniqueId());
            if (profile != null) {
                practiceEngine.getProfileHandler().savePersistentProfileDataSync(profile);
            }
            Bukkit.getScheduler().runTask(practiceEngine, () ->
                    player.kickPlayer("Elo recalculation in progress..."));
        });

        practiceEngine.getExecutorService().schedule(() -> {
            try {
                long startTime = System.currentTimeMillis();
                System.out.println("Elo recalculation started...");

                // Préchargement de toutes les données en mémoire
                preloadData();
                System.out.println("Data preloaded in " + (System.currentTimeMillis() - startTime) + "ms");

                List<Long> performedResets = new ArrayList<>();

                // Traitement optimisé
                startFindingProfilesOptimized();
                System.out.println("Profiles processed in " + (System.currentTimeMillis() - startTime) + "ms");

                resetEveryProfileEloOptimized();
                System.out.println("Elo reset in " + (System.currentTimeMillis() - startTime) + "ms");

                calculateAllMatchesEloOptimized(performedResets);
                System.out.println("Matches calculated in " + (System.currentTimeMillis() - startTime) + "ms");

                performLeftStatsResetsOptimized(performedResets);
                System.out.println("Stats resets performed in " + (System.currentTimeMillis() - startTime) + "ms");

                // Sauvegarde batch finale
                batchSaveProfiles();
                System.out.println("Total time: " + (System.currentTimeMillis() - startTime) + "ms");

                Bukkit.getScheduler().runTaskLater(practiceEngine, Bukkit::shutdown, 5 * 20L);
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                parallelExecutor.shutdown();
            }
        }, 5, TimeUnit.SECONDS);
    }

    private void preloadData() {
        EngineProfileHandler profileHandler = practiceEngine.getProfileHandler();
        EngineMatchHandler matchHandler = practiceEngine.getMatchHandler();

        // Charger tous les profils en mémoire
        List<EngineProfileData> profiles = profileHandler.getProfileDataCollection()
                .findAll(EngineProfileData.class)
                .collectList()
                .block();

        profileCache = new ConcurrentHashMap<>();
        if (profiles != null) {
            profiles.forEach(p -> profileCache.put(p.getUniqueId(), p));
        }

        // Charger tous les matches ranked de la saison
        PracticeSeason currentSeason = practiceEngine.getSeasonHandler().getCurrentSeason();
        List<EngineMatch> matches = matchHandler.getMatchCollection()
                .find(EngineMatch.class, Filters.and(
                        Filters.eq("ranked", true),
                        Filters.gte("startTime", currentSeason.getStartDate()),
                        Filters.lte("startTime", currentSeason.getEndDate())
                ))
                .collectList()
                .block();

        // Indexer les matches par joueur pour recherche rapide
        playerMatchesCache = new ConcurrentHashMap<>();
        if (matches != null) {
            for (EngineMatch match : matches) {
                match.getWinningTeam().getMatchPlayers().forEach(p ->
                        playerMatchesCache.computeIfAbsent(p.getUniqueId().toString(), k -> new ArrayList<>()).add(match));
                match.getLosingTeam().getMatchPlayers().forEach(p ->
                        playerMatchesCache.computeIfAbsent(p.getUniqueId().toString(), k -> new ArrayList<>()).add(match));
            }
        }
    }

    private void startFindingProfilesOptimized() {
        List<EngineProfileData> profilesToProcess = profileCache.values().stream()
                .filter(p -> p.isStatsReset() || p.isCancelStatsReset())
                .collect(Collectors.toList());

        // Batch des matches à mettre à jour
        List<WriteModel<Document>> matchUpdates = new ArrayList<>();

        for (EngineProfileData profile : profilesToProcess) {
            String uniqueId = profile.getUniqueId().toString();
            List<EngineMatch> matchList = playerMatchesCache.getOrDefault(uniqueId, new ArrayList<>());

            long latestReset = profile.getStatsResets().stream()
                    .max(Comparator.naturalOrder())
                    .orElse(-1L);

            for (EngineMatch match : matchList) {
                if (match.getWinningTeam().getMatchPlayers().size() != 1 ||
                        match.getLosingTeam().getMatchPlayers().size() != 1 || !match.isRanked()) {
                    continue;
                }

                boolean shouldUpdate = false;
                Document update = new Document();

                if (profile.isStatsReset()) {
                    if (latestReset == -1L || match.getStartTime() > latestReset) {
                        if (!match.isNullified()) {
                            match.setNullified(true);
                            match.setNullifyPlayer(profile.getUniqueId());
                            update.append("nullified", true)
                                    .append("nullifyPlayer", profile.getUniqueId().toString());
                            shouldUpdate = true;
                        }
                    }
                } else if (profile.isCancelStatsReset() && latestReset != -1L) {
                    long secondLatestReset = profile.getStatsResets().stream()
                            .filter(time -> time != latestReset)
                            .max(Comparator.naturalOrder())
                            .orElse(-1L);

                    if (secondLatestReset == -1L || match.getStartTime() > secondLatestReset) {
                        if (match.isNullified() && match.getManualNullified() == null &&
                                (match.getNullifyPlayer() == null || match.getNullifyPlayer().equals(profile.getUniqueId()))) {
                            match.setNullified(false);
                            match.setNullifyPlayer(null);
                            update.append("nullified", false)
                                    .append("nullifyPlayer", null);
                            shouldUpdate = true;
                        }
                    }
                }

                if (shouldUpdate) {
                    matchUpdates.add(new UpdateOneModel<>(
                            Filters.eq("_id", match.getId()),
                            new Document("$set", update)
                    ));
                }
            }

            // Mise à jour du profil en mémoire
            if (profile.isStatsReset()) {
                profile.getStatsResets().add(System.currentTimeMillis());
                profile.setStatsReset(false);
            } else if (profile.isCancelStatsReset()) {
                profile.getStatsResets().remove(latestReset);
                profile.setCancelStatsReset(false);
            }
        }

        // Batch update des matches
        if (!matchUpdates.isEmpty()) {
            practiceEngine.getMatchHandler().getMatchCollection()
                    .bulkWrite(matchUpdates).block();
        }
    }

    private void resetEveryProfileEloOptimized() {
        // Reset en mémoire uniquement, sauvegarde batch plus tard
        profileCache.values().parallelStream().forEach(profile -> {
            profile.resetStats();
        });
    }

    private void calculateAllMatchesEloOptimized(List<Long> performedResets) {
        PracticeSeason currentSeason = practiceEngine.getSeasonHandler().getCurrentSeason();

        // Récupérer et trier tous les matches en une seule requête
        List<EngineMatch> matches = playerMatchesCache.values().stream()
                .flatMap(List::stream)
                .distinct()
                .filter(m -> m.isRanked() &&
                        m.getWinningTeam().getMatchPlayers().size() == 1 &&
                        m.getLosingTeam().getMatchPlayers().size() == 1 &&
                        m.getStartTime() >= currentSeason.getStartDate() &&
                        m.getStartTime() <= currentSeason.getEndDate())
                .sorted(Comparator.comparingLong(EngineMatch::getStartTime))
                .collect(Collectors.toList());

        // Batch des updates de matches
        List<WriteModel<Document>> matchUpdates = new ArrayList<>();

        int totalMatches = matches.size();
        int processedMatches = 0;
        System.out.println("Starting to process " + totalMatches + " matches...");

        for (EngineMatch match : matches) {
            processedMatches++;

            // Log progress every 100 matches
            if (processedMatches % 100 == 0) {
                System.out.println("Processed " + processedMatches + " out of " + totalMatches + " matches (" +
                        String.format("%.1f", (processedMatches * 100.0 / totalMatches)) + "%)");
            }
            if (match.isNullified()) {
                match.setEloChanges(0);
                matchUpdates.add(new UpdateOneModel<>(
                        Filters.eq("_id", match.getId()),
                        new Document("$set", new Document("eloChanges", 0))
                ));
                continue;
            }

            UUID winnerId = match.getWinningTeam().getMatchPlayers().get(0).getUniqueId();
            UUID loserId = match.getLosingTeam().getMatchPlayers().get(0).getUniqueId();

            EngineProfileData winnerProfile = profileCache.get(winnerId);
            EngineProfileData loserProfile = profileCache.get(loserId);

            if (winnerProfile == null || loserProfile == null) {
                continue;
            }

            // Gérer les resets
            handleProfileReset(winnerProfile, match.getStartTime(), performedResets);
            handleProfileReset(loserProfile, match.getStartTime(), performedResets);

            Kit kit = match.isRandomKit() ?
                    practiceEngine.getKitHandler().getKit("Random") : match.getKit();

            WrapperPracticeStatisticData winnerStats = winnerProfile.getRankedStatistics()
                    .getOrDefault(kit.getName(), new WrapperPracticeStatisticData());
            WrapperPracticeStatisticData loserStats = loserProfile.getRankedStatistics()
                    .getOrDefault(kit.getName(), new WrapperPracticeStatisticData());

            int winnerElo = winnerStats.getElo();
            int loserElo = loserStats.getElo();
            int eloChanges = practiceEngine.getMatchHandler().getEloChanges(winnerElo, loserElo);

            match.setEloChanges(eloChanges);
            winnerProfile.onWin(match, eloChanges);
            loserProfile.onLose(match, eloChanges);

            matchUpdates.add(new UpdateOneModel<>(
                    Filters.eq("_id", match.getId()),
                    new Document("$set", new Document("eloChanges", eloChanges))
            ));
        }

        // Batch update de tous les matches
        if (!matchUpdates.isEmpty()) {
            practiceEngine.getMatchHandler().getMatchCollection()
                    .bulkWrite(matchUpdates).block();
        }

        System.out.println("Finished processing all " + totalMatches + " matches!");
    }

    private void handleProfileReset(EngineProfileData profile, long matchTime, List<Long> performedResets) {
        List<Long> resets = profile.getStatsResets().stream()
                .filter(time -> !performedResets.contains(time))
                .toList();

        if (!resets.isEmpty() && resets.get(0) < matchTime) {
            profile.resetStats();
            performedResets.add(resets.get(0));
        }
    }

    private void performLeftStatsResetsOptimized(List<Long> performedResets) {
        profileCache.values().parallelStream().forEach(profile -> {
            List<Long> resets = profile.getStatsResets().stream()
                    .filter(time -> !performedResets.contains(time))
                    .toList();

            if (!resets.isEmpty()) {
                profile.resetStats();
                System.out.println("Forgot to reset stats for " + profile.getName() +
                        " (" + profile.getUniqueId() + ")");
            }
        });
    }

    private void batchSaveProfiles() {
        EngineProfileHandler profileHandler = practiceEngine.getProfileHandler();

        // Option 1 : Utiliser directement la méthode bulkSaveProfiles
        List<EngineProfileData> profiles = new ArrayList<>(profileCache.values());
        if (!profiles.isEmpty()) {
            profileHandler.getProfileDataCollection().bulkSaveProfilesSync(profiles);
        }
    }
}