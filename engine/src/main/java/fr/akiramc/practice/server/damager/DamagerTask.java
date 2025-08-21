package fr.akiramc.practice.server.damager;

import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.profile.EnginePracticeProfile;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class DamagerTask extends BukkitRunnable {
    private final PracticeEngine practiceEngine;

    public DamagerTask(PracticeEngine practiceEngine) {
        this.practiceEngine = practiceEngine;

        this.runTaskTimer(practiceEngine, 0, 3L);
    }

    @Override
    public void run() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            EnginePracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());
            boolean fighting = !practiceProfile.isInLobby();

            if (fighting && practiceProfile.getLobbyDamager() != null) {
                practiceProfile.setLobbyDamager(null);
                continue;
            }

            if (practiceProfile.getLobbyDamager() != null) {
                boolean inside = practiceProfile.getLobbyDamager().getCuboid().isInside(player.getLocation());
                if (inside) {
                    continue;
                }

                practiceProfile.setLobbyDamager(null);
                practiceProfile.refreshInventory();
                player.setHealth(20);
                continue;
            }

            LobbyDamager foundDamager = null;
            for (LobbyDamager value : LobbyDamager.values()) {
                if (value.getCuboid().isInside(player.getLocation())) {
                    foundDamager = value;
                    break;
                }
            }

            if (foundDamager == null) {
                return;
            }

            practiceProfile.setLobbyDamager(foundDamager);
            practiceProfile.setPreviousLocationDamager(player.getLocation());
            practiceProfile.refreshInventory();
        }
    }
}
