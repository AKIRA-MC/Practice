package fr.akiramc.practice.server.addons.match;

import fr.akiramc.bukkit.BukkitAPI;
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

                        boolean legacy = BukkitAPI.isLegacyVersion(player);
                        if (legacy) {
                            return " §fSpeed: §6" + match.getReplayProcess().getSpeed() + "x";
                        } else {
                            return " §e▪ §fSpeed: §e" + match.getReplayProcess().getSpeed() + "x";
                        }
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
                        boolean legacy = BukkitAPI.isLegacyVersion(player);
                        if (legacy) {
                            return " §f" + CC.translate(player, "scoreboard_replay_time") + ": §6" + TimeUtil.niceTime((time + toAdd) * 1000L);
                        } else {
                            return " §e▪ §f" + CC.translate(player, "scoreboard_replay_time") + ": §e" + TimeUtil.niceTime((time + toAdd) * 1000L);
                        }
                    }
                },
                new SidebarEntry(sidebar) {
                    @Override
                    public String getLine(Player player, List<String> list, int i, int i1) {
                        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());

                        boolean legacy = BukkitAPI.isLegacyVersion(player);
                        if (legacy) {
                            return "§a§l§b§c";
                        }

                        return null;
                    }
                }
        );
    }
}
