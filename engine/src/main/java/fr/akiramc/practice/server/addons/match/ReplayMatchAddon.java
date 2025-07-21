package fr.akiramc.practice.server.addons.match;

import fr.akiramc.bukkit.scoreboard.sidebar.Sidebar;
import fr.akiramc.bukkit.scoreboard.sidebar.SidebarAddon;
import fr.akiramc.bukkit.scoreboard.sidebar.entries.SidebarEntry;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.match.EngineMatch;
import fr.akiramc.practice.profile.PracticeProfile;
import fr.akiramc.shared.util.TimeUtil;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.List;

public class ReplayMatchAddon extends SidebarAddon {
    private final PracticeEngine practiceEngine;

    public ReplayMatchAddon(PracticeEngine practiceEngine) {
        super(practiceEngine, "match-replay");

        this.practiceEngine = practiceEngine;
    }

    @Override
    public Iterable<? extends SidebarEntry> registerEntries(Sidebar sidebar, List<SidebarEntry> currentEntries) {
        return Arrays.asList(
                new SidebarEntry(sidebar) {
                    @Override
                    public String getLine(Player player, List<String> list, int i, int i1) {
                        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());
                        EngineMatch match = practiceProfile.getSpectatingMatch() == null ? null : (EngineMatch) practiceProfile.getSpectatingMatch();
                        if (match == null || match.getReplayProcess() == null) {
                            return null;
                        }

                        return " §fSpeed: §6" + match.getReplayProcess().getSpeed() + "x";
                    }
                },
                new SidebarEntry(sidebar) {
                    @Override
                    public String getLine(Player player, List<String> list, int i, int i1) {
                        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());
                        EngineMatch match = practiceProfile.getSpectatingMatch() == null ? null : (EngineMatch) practiceProfile.getSpectatingMatch();
                        if (match == null || match.getReplayProcess() == null) {
                            return null;
                        }

                        long time = match.getDuration() - match.getReplayProcess().getTicks() / 20;
                        int toAdd = match.getStartDuration() + 1;
                        return " §f" + CC.translate(player, "scoreboard_replay_time") + ": §6" + TimeUtil.niceTime((time + toAdd) * 1000L);
                    }
                }
        );
    }
}
