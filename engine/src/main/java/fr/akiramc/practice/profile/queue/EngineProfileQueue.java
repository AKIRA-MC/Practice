package fr.akiramc.practice.profile.queue;

import fr.akiramc.practice.kit.EngineKit;
import fr.akiramc.practice.profile.PracticeProfile;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class EngineProfileQueue implements ProfileQueue {
    private final PracticeProfile practiceProfile;
    private final EngineKit kit;
    private final long joinedAt = System.currentTimeMillis();
    private final boolean ranked;
}
