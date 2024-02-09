package fr.akiramc.practice.profile;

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

    public EngineProfileHandler(PracticeEngine practiceEngine) {
        this.practiceEngine = practiceEngine;

        this.profileDataCollection = new ProfileDataCollection(practiceEngine);

        HazelcastHandler hazelcastHandler = ClientAPI.getInstance().getHazelcastHandler();
        this.profileDataMap = hazelcastHandler.getMap(HazelcastHandler.PRACTICE_PROFILES);
        this.profileDataMap.clear();

        PluginManager pluginManager = Bukkit.getPluginManager();
        pluginManager.registerEvents(new ProfileListener(practiceEngine, this), practiceEngine);

        CommandHandler commandHandler = BukkitAPI.getCommandHandler();
        commandHandler.registerCommands(new StatsCommand(practiceEngine, this));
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
