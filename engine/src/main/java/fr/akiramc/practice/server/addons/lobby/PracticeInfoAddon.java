package fr.akiramc.practice.server.addons.lobby;

import fr.akiramc.bukkit.scoreboard.sidebar.Sidebar;
import fr.akiramc.bukkit.scoreboard.sidebar.SidebarAddon;
import fr.akiramc.bukkit.scoreboard.sidebar.entries.SidebarEntry;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.profile.PracticeProfile;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.List;

public class PracticeInfoAddon extends SidebarAddon {
    private final PracticeEngine practiceEngine;

    public PracticeInfoAddon(PracticeEngine practiceEngine) {
        super(practiceEngine, "practice-info");

        this.practiceEngine = practiceEngine;
    }

    @Override
    public Iterable<? extends SidebarEntry> registerEntries(Sidebar sidebar, List<SidebarEntry> currentEntries) {
        return Arrays.asList(
                new SidebarEntry(sidebar) {
                    @Override
                    public String getLine(Player player, List<String> list, int i, int i1) {
                        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());
                        if (!practiceProfile.isInLobby()) {
                            return null;
                        }

                        return " §f" + CC.translate(player, "scoreboard_players") + ": §c" + Bukkit.getOnlinePlayers().size();
                    }
                },
                new SidebarEntry(sidebar) {
                    @Override
                    public String getLine(Player player, List<String> list, int i, int i1) {
                        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());
                        if (!practiceProfile.isInLobby()) {
                            return null;
                        }

                        return " §f" + CC.translate(player, "scoreboard_fighting") + ": §c" + practiceEngine.getMatchHandler().getPlayersInMatch();
                    }
                }
        );
    }
}
