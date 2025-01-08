package fr.akiramc.practice.server.addons.match;

import fr.akiramc.bukkit.scoreboard.sidebar.Sidebar;
import fr.akiramc.bukkit.scoreboard.sidebar.SidebarAddon;
import fr.akiramc.bukkit.scoreboard.sidebar.entries.KeyValueSidebarEntry;
import fr.akiramc.bukkit.scoreboard.sidebar.entries.SidebarEntry;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.match.EngineMatch;
import fr.akiramc.practice.match.Match;
import fr.akiramc.practice.profile.PracticeProfile;
import fr.akiramc.shared.util.TimeUtil;
import org.bukkit.ChatColor;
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

                        return "§6┃ §f§lReplay";
                    }
                },
                new KeyValueSidebarEntry(sidebar, "Speed") {
                    @Override
                    public String getValueFor(Player player) {
                        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());
                        EngineMatch match = practiceProfile.getSpectatingMatch() == null ? null : (EngineMatch) practiceProfile.getSpectatingMatch();
                        if (match == null || match.getReplayProcess() == null) {
                            return null;
                        }

                        ChatColor chatColor = match.getReplayProcess().getSpeed() >= 1 ? ChatColor.GREEN : ChatColor.RED;
                        return chatColor.toString() + match.getReplayProcess().getSpeed() + "x";
                    }
                },
                new KeyValueSidebarEntry(sidebar, "Temps restant") {
                    @Override
                    public String getValueFor(Player player) {
                        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());
                        EngineMatch match = practiceProfile.getSpectatingMatch() == null ? null : (EngineMatch) practiceProfile.getSpectatingMatch();
                        if (match == null || match.getReplayProcess() == null) {
                            return null;
                        }

                        long time = match.getDuration() - match.getReplayProcess().getTicks() / 20 + 5;
                        return "§b" + TimeUtil.niceTime(time * 1000L);
                    }
                }
        );
    }
}
