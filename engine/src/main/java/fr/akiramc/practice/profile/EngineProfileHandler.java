package fr.akiramc.practice.profile;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.event.EventManager;
import com.hazelcast.map.IMap;
import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.command.CommandHandler;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.kit.Kit;
import fr.akiramc.practice.profile.collection.ProfileDataCollection;
import fr.akiramc.practice.profile.command.ProfileCommand;
import fr.akiramc.practice.profile.data.EngineProfileData;
import fr.akiramc.practice.profile.data.ProfileData;
import fr.akiramc.practice.profile.elo.EloRanking;
import fr.akiramc.practice.profile.elo.function.list.GlobalEloFunction;
import fr.akiramc.practice.profile.elo.function.list.KitEloFunction;
import fr.akiramc.practice.profile.listener.ProfileListener;
import fr.akiramc.practice.profile.task.CosmeticsTask;
import fr.akiramc.shared.ClientAPI;
import fr.akiramc.shared.hazelcast.HazelcastHandler;
import fr.akiramc.shared.profile.practice.WrapperProfileData;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.PluginManager;

import java.util.*;
import java.util.function.Consumer;

@Getter
public class EngineProfileHandler implements ProfileHandler {
    private final PracticeEngine practiceEngine;

    private final IMap<UUID, WrapperProfileData> profileDataMap;
    private final ProfileDataCollection profileDataCollection;

    private final Map<UUID, EngineProfileData> onlineProfilesData = new HashMap<>();

    private final Map<UUID, EnginePracticeProfile> profiles = new HashMap<>();

    private final Map<Integer, EnginePracticeProfile> profilesById = new HashMap<>();

    private final Map<Kit, EloRanking> eloRankings = new HashMap<>();
    private final EloRanking globalRanking;

    public EngineProfileHandler(PracticeEngine practiceEngine) {
        this.practiceEngine = practiceEngine;

        this.profileDataCollection = new ProfileDataCollection(practiceEngine);

        HazelcastHandler hazelcastHandler = ClientAPI.getInstance().getHazelcastHandler();
        this.profileDataMap = hazelcastHandler.getMap(HazelcastHandler.PRACTICE_PROFILES);
        this.profileDataMap.clear();

        for (Kit kit : practiceEngine.getSeasonHandler().getCurrentSeasonKits()) {
            this.eloRankings.put(kit, new EloRanking(practiceEngine, this, profileDataCollection, kit.getName(false),
                    new KitEloFunction(kit), profileData -> profileData.getStatistics(kit).getMatches() > 0));
        }
        this.globalRanking = new EloRanking(practiceEngine, this, profileDataCollection, "global",
                new GlobalEloFunction(), profileData -> profileData.getGlobalMatches() > 0);

        PluginManager pluginManager = Bukkit.getPluginManager();
        pluginManager.registerEvents(new ProfileListener(practiceEngine, this), practiceEngine);

        EventManager eventManager = PacketEvents.getAPI().getEventManager();
        eventManager.registerListener(new ProfileListener(practiceEngine, this));

        CommandHandler commandHandler = BukkitAPI.getCommandHandler();
        commandHandler.registerCommands(new ProfileCommand(practiceEngine));

        new CosmeticsTask(practiceEngine);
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
    public EngineProfileData loadProfileData(UUID uniqueId) {
        if (onlineProfilesData.containsKey(uniqueId)) {
            return onlineProfilesData.get(uniqueId);
        }

        if (profileDataMap.containsKey(uniqueId)) {
            return (EngineProfileData) profileDataMap.get(uniqueId);
        }

        return profileDataCollection.loadProfileData(uniqueId).block();
    }

    @Override
    public void loadProfileData(UUID uniqueId, Consumer<ProfileData> callback) {
        if (onlineProfilesData.containsKey(uniqueId)) {
            callback.accept(onlineProfilesData.get(uniqueId));
            return;
        }

        if (profileDataMap.containsKey(uniqueId)) {
            profileDataMap.getAsync(uniqueId).thenAccept(wrapperProfileData -> callback.accept((EngineProfileData) wrapperProfileData));
            return;
        }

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

    public void savePersistentProfileDataSync(ProfileData profileData) {
        profileDataCollection.saveProfileData((EngineProfileData) profileData).block();
    }
}
