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
                        Match match = practiceProfile.isSpectating() ? practiceProfile.getSpectatingMatch() : practiceProfile.getMatch();
                        if (match == null) {
                            return null;
                        }

                        return "§6┃ §f§lMatch";
                    }
                },
                new KeyValueSidebarEntry(sidebar, "Durée") {
                    @Override
                    public String getValueFor(Player player) {
                        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());
                        EngineMatch match = (EngineMatch) (practiceProfile.isSpectating() ? practiceProfile.getSpectatingMatch() : practiceProfile.getMatch());
                        if (match == null) {
                            return null;
                        }

                        int more = match.getReplayProcess() != null ? 5 : 0;
                        return ChatColor.YELLOW + TimeUtil.niceTime(match.getDuration() + more);
                    }
                },
                new KeyValueSidebarEntry(sidebar, "Arène") {
                    @Override
                    public String getValueFor(Player player) {
                        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());
                        Match match = practiceProfile.isSpectating() ? practiceProfile.getSpectatingMatch() : practiceProfile.getMatch();
                        if (match == null) {
                            return null;
                        }

                        return ChatColor.GOLD + match.getArena().getFormattedName();
                    }
                },
                new SidebarEntry(sidebar) {
                    @Override
                    public String getLine(Player player, List<String> slots, int position, int remainingSize) {
                        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());
                        if (practiceProfile.isInLobby()) {
                            return null;
                        }

                        return "§3";
                    }
                }
        );
    }
}
