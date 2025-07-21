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

public class MatchInfoAddon extends SidebarAddon {
    private final PracticeEngine practiceEngine;

    public MatchInfoAddon(PracticeEngine practiceEngine) {
        super(practiceEngine, "match-status");

        this.practiceEngine = practiceEngine;
    }

    @Override
    public Iterable<? extends SidebarEntry> registerEntries(Sidebar sidebar, List<SidebarEntry> currentEntries) {
        return Arrays.asList(
                new SidebarEntry(sidebar) {
                    @Override
                    public String getLine(Player player, List<String> list, int i, int i1) {
                        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());
                        EngineMatch match = (EngineMatch) (practiceProfile.isSpectating() ? practiceProfile.getSpectatingMatch() : practiceProfile.getMatch());
                        if (match == null) {
                            return null;
                        }

                        int duration = match.getDuration();
                        if (match.getReplayProcess() != null) {
                            duration = Math.toIntExact(match.getReplayProcess().getTicks() / 20) - match.getStartDuration();
                        }


                        return " §f" + CC.translate(player, "scoreboard_duration") + ": §6" + TimeUtil.niceTime(Math.max(0, duration));
                    }
                }
        );
    }
}
