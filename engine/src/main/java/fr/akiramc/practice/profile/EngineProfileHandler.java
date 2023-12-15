package fr.akiramc.practice.profile;

import com.hazelcast.map.IMap;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.profile.data.EngineProfileData;
import fr.akiramc.practice.profile.data.ProfileData;
import fr.akiramc.shared.ClientAPI;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.function.Consumer;

@Getter
public class EngineProfileHandler implements ProfileHandler {
    private final PracticeEngine practiceEngine;

    private final Map<UUID, EnginePracticeProfile> profiles = new HashMap<>();

    private final IMap<UUID, EngineProfileData> profileDataMap;

    public EngineProfileHandler(PracticeEngine practiceEngine) {
        this.practiceEngine = practiceEngine;

        this.profileDataMap = ClientAPI.getInstance().getHazelcastHandler().getHzcInstance().getMap("practice_profiles");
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
        player.
        return player == null ? null : this.getProfile(player);
    }

    @Override
    public ProfileData loadProfileData(UUID uniqueId) {
        return null;
    }

    @Override
    public void saveProfileData(ProfileData profileData) {

    }

    @Override
    public void loadProfileData(UUID uniqueId, Consumer<ProfileData> callback) {

    }
}
