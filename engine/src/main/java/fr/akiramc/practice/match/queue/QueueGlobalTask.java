package fr.akiramc.practice.match.queue;

import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.kit.Kit;
import fr.akiramc.practice.match.EngineMatchHandler;
import fr.akiramc.practice.profile.PracticeProfile;
import fr.akiramc.practice.profile.data.ProfileData;
import fr.akiramc.practice.profile.queue.EngineProfileQueue;
import fr.akiramc.shared.API;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.List;

public class QueueGlobalTask extends BukkitRunnable {
    private final PracticeEngine practiceEngine;
    private final EngineMatchHandler matchHandler;

    public QueueGlobalTask(PracticeEngine practiceEngine, EngineMatchHandler matchHandler) {
        this.practiceEngine = practiceEngine;
        this.matchHandler = matchHandler;

        this.runTaskTimer(practiceEngine, 40L, 2);
    }

    @Override
    public void run() {
        for (Kit kit : practiceEngine.getKitHandler().getKits()) {
            if (!kit.isRanked() && !kit.isQueue()) {
                continue;
            }

            List<PracticeProfile> queueingProfiles = matchHandler.getQueueingProfiles(kit);
            if (queueingProfiles.size() < 2) {
                continue;
            }

            for (PracticeProfile queueingProfile : queueingProfiles) {
                for (PracticeProfile profile : queueingProfiles) {
                    if (profile.equals(queueingProfile)) {
                        continue;
                    }

                    EngineProfileQueue queueA = (EngineProfileQueue) queueingProfile.getQueue(kit);
                    EngineProfileQueue queueB = (EngineProfileQueue) profile.getQueue(kit);

                    if (isValid(queueA, queueB)) {
                        matchHandler.createMatch(queueA, queueB);
                        return;
                    }
                }
            }
        }
    }

    private boolean isValid(EngineProfileQueue queueA, EngineProfileQueue queueB) {
        if (queueA.isRanked() != queueB.isRanked()) {
            return false;
        }

        PracticeProfile profileA = queueA.getPracticeProfile();
        PracticeProfile profileB = queueB.getPracticeProfile();
        ProfileData dataA = practiceEngine.getProfileHandler().getProfileData(profileA.getUniqueId());
        ProfileData dataB = practiceEngine.getProfileHandler().getProfileData(profileB.getUniqueId());

        int pingDifference = getPing(profileA) - getPing(profileB);
        int maxPingRange = getMaxPingRange(dataA, dataB);
        if (maxPingRange != -1 && Math.abs(pingDifference) > maxPingRange) {
            API.getLogger().info("DEBUG: Ping difference is too high, difference is %s while max is %s".formatted(pingDifference, maxPingRange));
            return false;
        }

        if (!queueA.isRanked()) {
            return true;
        }

        int eloDifference = dataA.getElo(queueA.getKit()) - dataB.getElo(queueB.getKit());
        long oldestQueueJoin = Math.min(queueA.getJoinedAt(), queueB.getJoinedAt());
        int seconds = (int) ((System.currentTimeMillis() - oldestQueueJoin) / 1000);
        int maxEloDifference = 250 + seconds * 75;

        if (Math.abs(eloDifference) > maxEloDifference) {
            API.getLogger().info("DEBUG: Elo difference is too high, difference is %s while max is %s".formatted(eloDifference, maxEloDifference));
            return false;
        }

        return true;
    }

    private int getMaxPingRange(ProfileData dataA, ProfileData dataB) {
        int pingRangeA = dataA.getSettings().getPingRange();
        int pingRangeB = dataB.getSettings().getPingRange();

        if (pingRangeA == -1 && pingRangeB == -1) {
            return -1;
        }

        return Math.max(pingRangeA, pingRangeB);
    }

    private int getPing(PracticeProfile practiceProfile) {
        Player player = practiceProfile.getPlayer();
        CraftPlayer craftPlayer = (CraftPlayer) player;

        return craftPlayer.getHandle().ping;
    }
}
