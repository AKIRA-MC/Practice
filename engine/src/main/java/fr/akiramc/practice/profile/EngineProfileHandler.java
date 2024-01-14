package fr.akiramc.practice.profile;

import com.hazelcast.core.HazelcastInstance;
import com.hazelcast.map.IMap;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.profile.collection.ProfileDataCollection;
import fr.akiramc.practice.profile.data.EngineProfileData;
import fr.akiramc.practice.profile.data.ProfileData;
import fr.akiramc.practice.profile.listener.ProfileListener;
import fr.akiramc.shared.ClientAPI;
import fr.akiramc.shared.hazelcast.HazelcastHandler;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.PluginManager;

import java.util.*;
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

        HazelcastInstance hazelcastInstance = ClientAPI.getInstance().getHazelcastHandler().getHzcInstance();
        this.profileDataMap = hazelcastInstance.getMap(HazelcastHandler.PRACTICE_PROFILES);
        this.profileDataMap.clear();

        PluginManager pluginManager = Bukkit.getPluginManager();
        pluginManager.registerEvents(new ProfileListener(practiceEngine, this), practiceEngine);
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
        System.out.println("Loading profile from Mongo");
        profileDataMap.putAsync(profileData.getUniqueId(), (EngineProfileData) profileData);
    }

    public void savePersistentProfileData(ProfileData profileData) {
        System.out.println("Successfully saved profile to Mongo");
        this.saveProfileData(profileData);
        profileDataCollection.saveProfileData((EngineProfileData) profileData).subscribe();
    }
}
