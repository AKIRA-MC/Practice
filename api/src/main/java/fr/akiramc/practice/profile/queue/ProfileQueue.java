package fr.akiramc.practice.profile.queue;

import fr.akiramc.practice.kit.Kit;
import fr.akiramc.practice.profile.PracticeProfile;

public interface ProfileQueue {
    PracticeProfile getPracticeProfile();

    Kit getKit();

    long getJoinedAt();

    boolean isRanked();
}
