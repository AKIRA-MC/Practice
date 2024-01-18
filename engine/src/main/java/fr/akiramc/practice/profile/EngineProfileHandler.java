package fr.akiramc.practice.profile;

import com.hazelcast.core.HazelcastInstance;
import com.hazelcast.map.IMap;
import com.hazelcast.nio.ObjectDataInput;
import com.hazelcast.nio.ObjectDataOutput;
import com.hazelcast.nio.serialization.DataSerializable;
import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.command.CommandHandler;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.kit.Kit;
import fr.akiramc.practice.profile.collection.ProfileDataCollection;
import fr.akiramc.practice.profile.command.StatsCommand;
import fr.akiramc.practice.profile.data.EngineProfileData;
import fr.akiramc.practice.profile.data.ProfileData;
import fr.akiramc.practice.profile.data.statistics.RankedStatisticData;
import fr.akiramc.practice.profile.listener.ProfileListener;
import fr.akiramc.practice.season.Season;
import fr.akiramc.shared.ClientAPI;
import fr.akiramc.shared.hazelcast.HazelcastHandler;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.PluginManager;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

@Getter
public class EngineProfileHandler implements ProfileHandler {
    private final PracticeEngine practiceEngine;

    private final IMap<UUID, EngineProfileData> profileDataMap;
    private final ProfileDataCollection profileDataCollection;

    private final Map<UUID, EngineProfileData> onlineProfilesData = new HashMap<>();

    private final Map<UUID, EnginePracticeProfile> profiles = new HashMap<>();

    // ranking
    private final Map<Kit, IMap<Integer, RankingData>> rankingLeaderboards = new HashMap<>();
    private final Map<Kit, IMap<UUID, Integer>> rankingUniqueIdToPlaces = new HashMap<>();

    private final IMap<Integer, RankingData> globalLeaderboard;
    private final IMap<UUID, Integer> globalUniqueIdToPlace;

    public EngineProfileHandler(PracticeEngine practiceEngine) {
        this.practiceEngine = practiceEngine;

        this.profileDataCollection = new ProfileDataCollection(practiceEngine);

        HazelcastInstance hazelcastInstance = ClientAPI.getInstance().getHazelcastHandler().getHzcInstance();
        this.profileDataMap = hazelcastInstance.getMap(HazelcastHandler.PRACTICE_PROFILES);
        this.profileDataMap.clear();

        Season currentSeason = practiceEngine.getSeasonHandler().getCurrentSeason();
        for (Kit kit : currentSeason.getKits()) {
            IMap<Integer, RankingData> rankingLeaderboard = hazelcastInstance.getMap("RANKING_LEADERBOARD_" + kit.getName().toUpperCase());
            IMap<UUID, Integer> rankingUniqueIdToPlace = hazelcastInstance.getMap("RANKING_UNIQUEID_TO_PLACE_" + kit.getName().toUpperCase());

            rankingLeaderboard.clear();
            rankingUniqueIdToPlace.clear();
            rankingLeaderboards.put(kit, rankingLeaderboard);
            rankingUniqueIdToPlaces.put(kit, rankingUniqueIdToPlace);

            this.loadRankingLeaderboard(kit, rankingLeaderboard, rankingUniqueIdToPlace);
        }

        globalLeaderboard = hazelcastInstance.getMap("RANKING_LEADERBOARD_GLOBAL");
        globalUniqueIdToPlace = hazelcastInstance.getMap("RANKING_UNIQUEID_TO_PLACE_GLOBAL");
        this.loadGlobalRankingLeaderboard();

        PluginManager pluginManager = Bukkit.getPluginManager();
        pluginManager.registerEvents(new ProfileListener(practiceEngine, this), practiceEngine);

        CommandHandler commandHandler = BukkitAPI.getCommandHandler();
        commandHandler.registerCommands(new StatsCommand(practiceEngine, this));
    }

    private void loadGlobalRankingLeaderboard() {
        AtomicInteger i = new AtomicInteger(1);
        profileDataCollection.findAll(EngineProfileData.class).sort((o1, o2) -> {
            int elo1 = o1.getGlobalElo();
            int elo2 = o2.getGlobalElo();

            return Integer.compare(elo2, elo1);
        }).filter(data -> {
            int globalMatches = data.getGlobalMatches();
            return globalMatches > 0;
        }).subscribe(engineProfileData -> {
            int elo = engineProfileData.getGlobalElo();

            globalLeaderboard.putAsync(i.get(), new RankingData(engineProfileData.getUniqueId(), elo));
            globalUniqueIdToPlace.putAsync(engineProfileData.getUniqueId(), i.get());

            engineProfileData.setGlobalRanking(i.get());
            this.saveProfileData(engineProfileData);

            i.getAndIncrement();
        });
    }

    private void loadRankingLeaderboard(Kit kit, IMap<Integer, RankingData> rankingLeaderboard, IMap<UUID, Integer> rankingUniqueIdToPlace) {
        AtomicInteger i = new AtomicInteger(1);
        profileDataCollection.findAll(EngineProfileData.class).sort((o1, o2) -> {
            int elo1 = o1.getElo(kit);
            int elo2 = o2.getElo(kit);

            return Integer.compare(elo2, elo1);
        }).filter(engineProfileData -> {
            RankedStatisticData data = engineProfileData.getStatistics(kit);
            return data.getMatches() > 0;
        }).subscribe(engineProfileData -> {
            int elo = engineProfileData.getElo(kit);

            System.out.println("Found ranking #" + i.get() + " for " + engineProfileData.getUniqueId() + " with elo " + elo);

            rankingLeaderboard.putAsync(i.get(), new RankingData(engineProfileData.getUniqueId(), elo));
            rankingUniqueIdToPlace.putAsync(engineProfileData.getUniqueId(), i.get());

            engineProfileData.getStatistics(kit).setRanking(i.get());
            this.saveProfileData(engineProfileData);

            i.getAndIncrement();
        });
    }

    @Override
    public int getGlobalRanking(UUID uniqueId) {
        if (!globalUniqueIdToPlace.containsKey(uniqueId)) {
            return 0;
        }

        return globalUniqueIdToPlace.get(uniqueId);
    }

    @Override
    public void onGlobalEloChange(UUID uniqueId, int oldElo, int newElo) {
        int place = globalUniqueIdToPlace.get(uniqueId);
        if (place == 0) {
//            this.calculateGlobalRanking(uniqueId, newElo);
            return;
        }

        if (newElo > oldElo) {
            while (true) {
                int nextPlace = place - 1;
                if (nextPlace < 1) {
                    break;
                }

                RankingData rankingData = globalLeaderboard.get(nextPlace);
                if (rankingData == null || rankingData.getElo() > newElo) {
                    break;
                }

                globalLeaderboard.put(place, rankingData);
                globalLeaderboard.put(nextPlace, new RankingData(uniqueId, newElo));
                globalUniqueIdToPlace.put(rankingData.getUniqueId(), place);
                globalUniqueIdToPlace.put(uniqueId, nextPlace);
                this.updateGlobalRanking(uniqueId, nextPlace);
                this.updateGlobalRanking(rankingData.getUniqueId(), place);

                place--;
            }
        } else {
            while (true) {
                int nextPlace = place + 1;
                if (nextPlace >= globalLeaderboard.size()) {
                    break;
                }

                RankingData rankingData = globalLeaderboard.get(nextPlace);
                if (rankingData == null || rankingData.getElo() < newElo) {
                    break;
                }

                globalLeaderboard.put(place, rankingData);
                globalLeaderboard.put(nextPlace, new RankingData(uniqueId, newElo));
                globalUniqueIdToPlace.put(rankingData.getUniqueId(), place);
                globalUniqueIdToPlace.put(uniqueId, nextPlace);
                this.updateGlobalRanking(uniqueId, nextPlace);
                this.updateGlobalRanking(rankingData.getUniqueId(), place);

                place++;
            }
        }
    }

    @Override
    public int getRanking(Kit kit, UUID uniqueId) {
        if (!profileDataMap.containsKey(uniqueId)) {
            return 0;
        }

        return rankingUniqueIdToPlaces.get(kit).get(uniqueId);
    }

    @Override
    public void onEloChange(Kit kit, UUID uniqueId, int oldElo, int newElo) {
        int place = rankingUniqueIdToPlaces.get(kit).get(uniqueId);
        if (place == 0) {
            this.calculateRanking(kit, uniqueId, newElo);
            return;
        }

        if (newElo > oldElo) {
            while (true) {
                int nextPlace = place - 1;
                if (nextPlace < 1) {
                    break;
                }

                IMap<Integer, RankingData> rankingLeaderboard = rankingLeaderboards.get(kit);
                IMap<UUID, Integer> rankingUniqueIdToPlace = rankingUniqueIdToPlaces.get(kit);
                RankingData rankingData = rankingLeaderboard.get(nextPlace);
                if (rankingData == null || rankingData.getElo() > newElo) {
                    break;
                }

                rankingLeaderboard.put(place, rankingData);
                rankingLeaderboard.put(nextPlace, new RankingData(uniqueId, newElo));
                rankingUniqueIdToPlace.put(rankingData.getUniqueId(), place);
                rankingUniqueIdToPlace.put(uniqueId, nextPlace);
                this.updateRanking(kit, uniqueId, nextPlace);
                this.updateRanking(kit, rankingData.getUniqueId(), place);

                place--;
            }
        } else {
            while (true) {
                int nextPlace = place + 1;
                IMap<Integer, RankingData> rankingLeaderboard = rankingLeaderboards.get(kit);
                IMap<UUID, Integer> rankingUniqueIdToPlace = rankingUniqueIdToPlaces.get(kit);
                if (nextPlace >= rankingLeaderboard.size()) {
                    break;
                }

                RankingData rankingData = rankingLeaderboard.get(nextPlace);
                if (rankingData == null || rankingData.getElo() < newElo) {
                    break;
                }

                rankingLeaderboard.put(place, rankingData);
                rankingLeaderboard.put(nextPlace, new RankingData(uniqueId, newElo));
                rankingUniqueIdToPlace.put(rankingData.getUniqueId(), place);
                rankingUniqueIdToPlace.put(uniqueId, nextPlace);
                this.updateRanking(kit, uniqueId, nextPlace);
                this.updateRanking(kit, rankingData.getUniqueId(), place);

                place++;
            }
        }
    }

    private void calculateRanking(Kit kit, UUID uniqueId, int newElo) {
        IMap<Integer, RankingData> rankingLeaderboard = rankingLeaderboards.get(kit);
        int highestElo = rankingLeaderboard.size() - 1;
        if (highestElo == 0) {
            rankingLeaderboard.put(1, new RankingData(uniqueId, newElo));
            rankingUniqueIdToPlaces.get(kit).put(uniqueId, 1);
            this.updateRanking(kit, uniqueId, 1);
            return;
        }

        RankingData rankingData = rankingLeaderboard.get(highestElo);
        while (true) {
            int elo = rankingData.getElo();
            if (newElo > elo) {
                rankingLeaderboard.put(highestElo + 1, new RankingData(uniqueId, newElo));
                rankingUniqueIdToPlaces.get(kit).put(uniqueId, highestElo + 1);
                this.updateRanking(kit, uniqueId, highestElo + 1);
                break;
            }
        }
    }

    private void updateGlobalRanking(UUID uniqueId, int place) {
        ProfileData profileData = this.loadProfileData(uniqueId);
        if (profileData != null) {
            profileData.setGlobalRanking(place);
            this.saveProfileData(profileData);
        }
    }

    private void updateRanking(Kit kit, UUID uniqueId, int place) {
        ProfileData profileData = this.loadProfileData(uniqueId);
        if (profileData != null) {
            profileData.getStatistics(kit).setRanking(place);
            this.saveProfileData(profileData);
        }
    }

    @Override
    public Collection<PracticeProfile> getOnlineProfiles() {
        return Collections.unmodifiableCollection(profiles.values());
    }

    @Override
    public EnginePracticeProfile getProfile(UUID uniqueId) {
        return profiles.get(uniqueId);
    }

    @Override
    public EnginePracticeProfile getProfile(Player player) {
        return this.getProfile(player.getUniqueId());
    }

    @Override
    public EnginePracticeProfile getProfileByName(String name) {
        Player player = Bukkit.getPlayer(name);

        return player == null ? null : this.getProfile(player);
    }

    @Override
    public ProfileData getProfileData(UUID uniqueId) {
        return onlineProfilesData.get(uniqueId);
    }

    @Override
    public ProfileData loadProfileData(UUID uniqueId) {
        if (onlineProfilesData.containsKey(uniqueId)) {
            System.out.println("Loading profile from java cache");
            return onlineProfilesData.get(uniqueId);
        }

        if (profileDataMap.containsKey(uniqueId)) {
            System.out.println("Loading profile from HZC");
            return profileDataMap.get(uniqueId);
        }

        System.out.println("Loading profile from Mongo");
        return profileDataCollection.loadProfileData(uniqueId).block();
    }

    @Override
    public void loadProfileData(UUID uniqueId, Consumer<ProfileData> callback) {
        if (onlineProfilesData.containsKey(uniqueId)) {
            System.out.println("Loading profile from java cache");
            callback.accept(onlineProfilesData.get(uniqueId));
            return;
        }

        if (profileDataMap.containsKey(uniqueId)) {
            System.out.println("Loading profile from HZC");
            profileDataMap.getAsync(uniqueId).thenAccept(callback);
            return;
        }

        System.out.println("Loading profile from Mongo");
        profileDataCollection.loadProfileData(uniqueId).subscribe(engineProfileData -> {
            callback.accept(engineProfileData);
            profileDataMap.putAsync(uniqueId, engineProfileData);
        });
    }

    @Override
    public void saveProfileData(ProfileData profileData) {
        this.profileDataMap.putAsync(profileData.getUniqueId(), (EngineProfileData) profileData);
        if (Bukkit.getPlayer(profileData.getUniqueId()) == null) {
            this.savePersistentProfileData(profileData);
        }
    }

    public void savePersistentProfileData(ProfileData profileData) {
        profileDataCollection.saveProfileData((EngineProfileData) profileData).subscribe();
    }

    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    private class RankingData implements DataSerializable {
        private UUID uniqueId;
        private int elo;

        @Override
        public void writeData(ObjectDataOutput output) throws IOException {
            output.writeLong(uniqueId.getMostSignificantBits());
            output.writeLong(uniqueId.getLeastSignificantBits());
            output.writeInt(elo);
        }

        @Override
        public void readData(ObjectDataInput objectDataInput) throws IOException {
            uniqueId = new UUID(objectDataInput.readLong(), objectDataInput.readLong());
            elo = objectDataInput.readInt();
        }
    }
}
