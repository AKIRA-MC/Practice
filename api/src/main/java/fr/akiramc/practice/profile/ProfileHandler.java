package fr.akiramc.practice.profile;

import fr.akiramc.practice.kit.Kit;
import fr.akiramc.practice.profile.data.ProfileData;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.UUID;
import java.util.function.Consumer;

public interface ProfileHandler {
    int getGlobalRanking(UUID uniqueId);

    void onGlobalEloChange(UUID uniqueId, int oldElo, int newElo);

    int getRanking(Kit kit, UUID uniqueId);

    void onEloChange(Kit kit, UUID uniqueId, int oldElo, int newElo);

    // online cache profiles
    Collection<PracticeProfile> getOnlineProfiles();

    PracticeProfile getProfile(UUID uniqueId);

    PracticeProfile getProfile(Player player);

    PracticeProfile getProfileByName(String name);

    // saved profile data (persistent)
    ProfileData getProfileData(UUID uniqueId);

    ProfileData loadProfileData(UUID uniqueId);

    void loadProfileData(UUID uniqueId, Consumer<ProfileData> callback);

    void saveProfileData(ProfileData profileData);
}
