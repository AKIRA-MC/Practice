package fr.akiramc.practice.tablist.listener;

import fr.akiramc.practice.profile.PracticeProfile;
import fr.akiramc.practice.profile.data.ProfileData;
import fr.akiramc.practice.tablist.TablistHandler;
import fr.akiramc.practice.tablist.setup.TabLayout;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.scoreboard.Team;

@RequiredArgsConstructor
public class TabListener implements Listener {
    private final TablistHandler tablistHandler;

    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        ProfileData profileData = tablistHandler.getPracticeEngine().getProfileHandler().getProfileData(player.getUniqueId());

        TabLayout layout = new TabLayout(tablistHandler, player);
        if (profileData.getSettings().isEloTab()) {
            layout.create();
        }

        tablistHandler.getLayoutMapping().put(player.getUniqueId(), layout);
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();

        TabLayout layout = tablistHandler.getLayoutMapping().remove(player.getUniqueId());
        if (layout != null) {
            layout.destroy();
        }
    }
}