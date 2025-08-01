package fr.akiramc.practice.server.addons.match;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.scoreboard.sidebar.Sidebar;
import fr.akiramc.bukkit.scoreboard.sidebar.SidebarAddon;
import fr.akiramc.bukkit.scoreboard.sidebar.entries.SidebarEntry;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.match.EngineMatch;
import fr.akiramc.practice.match.MatchTeam;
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
                        if (practiceProfile.isInLobby()) {
                            return null;
                        }

                        boolean legacy = BukkitAPI.isLegacyVersion(player);
                        if (legacy) {
                            return null;
                        }

                        return "§6┃ §f§lFight";
                    }
                },
                new SidebarEntry(sidebar) {
                    @Override
                    public String getLine(Player player, List<String> list, int i, int i1) {
                        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());
                        EngineMatch match = (EngineMatch) (practiceProfile.isSpectating() ? practiceProfile.getSpectatingMatch() : practiceProfile.getMatch());
                        if (match == null || match.isStarted()) {
                            return null;
                        }

                        if (match.isRanked()) {
                            MatchTeam otherTeam = match.getOtherTeam(practiceProfile);
                            if (otherTeam == null || otherTeam.getMatchPlayers().isEmpty()) {
                                return null;
                            }

                            String opponentName = otherTeam.getMatchPlayers().getFirst().getName();
                            boolean legacy = BukkitAPI.isLegacyVersion(player);
                            if (legacy) {
                                return " §f" + CC.translate(player, "opponent") + ": §6" + opponentName;
                            } else {
                                return " §e▪ §f" + CC.translate(player, "opponent") + ": §e" + opponentName;
                            }
                        }

                        return null;
                    }
                },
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

                        boolean legacy = BukkitAPI.isLegacyVersion(player);
                        if (legacy) {
                            return " §f" + CC.translate(player, "scoreboard_duration") + ": §6" + TimeUtil.niceTime(Math.max(0, duration));
                        } else {
                            return " §e▪ §f" + CC.translate(player, "scoreboard_duration") + ": §e" + TimeUtil.niceTime(Math.max(0, duration));
                        }
                    }
                }
        );
    }
}
