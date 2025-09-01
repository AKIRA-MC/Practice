package fr.akiramc.practice.server.addons.match;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.scoreboard.sidebar.Sidebar;
import fr.akiramc.bukkit.scoreboard.sidebar.SidebarAddon;
import fr.akiramc.bukkit.scoreboard.sidebar.entries.SidebarEntry;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.match.Match;
import fr.akiramc.practice.match.MatchPlayer;
import fr.akiramc.practice.match.MatchTeam;
import fr.akiramc.practice.profile.PracticeProfile;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.List;

public class SplitMatchAddon extends SidebarAddon {
    private final PracticeEngine practiceEngine;

    public SplitMatchAddon(PracticeEngine practiceEngine) {
        super(practiceEngine, "match-duel");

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
                        if (match == null || match.isFFA() || match.getMatchPlayers().size() <= 2) {
                            return null;
                        }

                        int ping = practiceProfile.getPing();
                        boolean legacy = BukkitAPI.isLegacyVersion(player);
                        if (legacy) {
                            return " §fPing: §6" + ping + "ms";
                        } else {
                            return " §e▪ §fPing: §e" + ping + "ms";
                        }
                    }
                },
                new SidebarEntry(sidebar) {
                    @Override
                    public String getLine(Player player, List<String> list, int i, int i1) {
                        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());
                        Match match = practiceProfile.isSpectating() ? practiceProfile.getSpectatingMatch() : practiceProfile.getMatch();
                        if (match == null || match.isFFA() || match.getMatchPlayers().size() <= 2) {
                            return null;
                        }

                        MatchPlayer matchPlayer = match.getMatchPlayer(player.getUniqueId());
                        if (matchPlayer == null) {
                            return null;
                        }

                        MatchTeam team = matchPlayer.getTeam();

                        int totalPlayers = team.getMatchPlayers().size();
                        int alivePlayers = team.getAlivePlayers().size();

                        boolean legacy = BukkitAPI.isLegacyVersion(player);
                        if (legacy) {
                            return " §f" + CC.translate(player, "scoreboard_your_team") + ": §6" + alivePlayers + "/" + totalPlayers;
                        } else {
                            return " §a▪ §f" + CC.translate(player, "scoreboard_your_team") + ": §a" + alivePlayers + "/" + totalPlayers;
                        }
                    }
                },
                new SidebarEntry(sidebar) {
                    @Override
                    public String getLine(Player player, List<String> list, int i, int i1) {
                        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());
                        Match match = practiceProfile.isSpectating() ? practiceProfile.getSpectatingMatch() : practiceProfile.getMatch();
                        if (match == null || match.isFFA() || match.getMatchPlayers().size() <= 2) {
                            return null;
                        }

                        MatchPlayer matchPlayer = match.getMatchPlayer(player.getUniqueId());
                        if (matchPlayer == null) {
                            return null;
                        }

                        MatchTeam team = matchPlayer.getTeam().equals(match.getTeamA()) ? match.getTeamB() : match.getTeamA();

                        int totalPlayers = team.getMatchPlayers().size();
                        int alivePlayers = team.getAlivePlayers().size();

                        boolean legacy = BukkitAPI.isLegacyVersion(player);
                        if (legacy) {
                            return " §f" + CC.translate(player, "scoreboard_other_team") + ": §6" + alivePlayers + "/" + totalPlayers;
                        } else {
                            return " §c▪ §f" + CC.translate(player, "scoreboard_other_team") + ": §c" + alivePlayers + "/" + totalPlayers;
                        }
                    }
                }
        );
    }
}
