package fr.akiramc.practice.profile;

import fr.akiramc.practice.profile.data.ProfileData;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.UUID;
import java.util.function.Consumer;

public interface ProfileHandler {
    Collection<PracticeProfile> getOnlineProfiles();

    PracticeProfile getProfile(UUID uniqueId);

    PracticeProfile getProfile(Player player);

    PracticeProfile getProfileByName(String name);

    ProfileData loadProfileData(UUID uniqueId);

    void saveProfileData(ProfileData profileData);

    void loadProfileData(UUID uniqueId, Consumer<ProfileData> callback);
}
