package fr.akiramc.practice.server.addons.match;

import fr.akiramc.bukkit.scoreboard.sidebar.Sidebar;
import fr.akiramc.bukkit.scoreboard.sidebar.SidebarAddon;
import fr.akiramc.bukkit.scoreboard.sidebar.entries.KeyValueSidebarEntry;
import fr.akiramc.bukkit.scoreboard.sidebar.entries.SidebarEntry;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.match.Match;
import fr.akiramc.practice.match.MatchPlayer;
import fr.akiramc.practice.match.MatchTeam;
import fr.akiramc.practice.profile.PracticeProfile;
import org.bukkit.ChatColor;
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

                        return "§6┃ §f§lParty Split";
                    }
                },
                new KeyValueSidebarEntry(sidebar, "Ping") {
                    @Override
                    public String getValueFor(Player player) {
                        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());
                        Match match = practiceProfile.isSpectating() ? practiceProfile.getSpectatingMatch() : practiceProfile.getMatch();
                        if (match == null || match.isFFA() || match.getMatchPlayers().size() <= 2) {
                            return null;
                        }

                        int ping = practiceProfile.getPing();
                        return ChatColor.GREEN.toString() + ping;
                    }
                },
                new KeyValueSidebarEntry(sidebar, "Votre Team") {
                    @Override
                    public String getValueFor(Player player) {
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

                        return ChatColor.GREEN.toString() + alivePlayers + "§8/§a" + totalPlayers;
                    }
                },
                new KeyValueSidebarEntry(sidebar, "Team Adverse") {
                    @Override
                    public String getValueFor(Player player) {
                        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());
                        Match match = practiceProfile.isSpectating() ? practiceProfile.getSpectatingMatch() : practiceProfile.getMatch();
                        if (match == null || match.isFFA() || match.getMatchPlayers().size() <= 2) {
                            return null;
                        }

                        MatchPlayer matchPlayer = match.getMatchPlayer(player.getUniqueId());
                        MatchTeam team = matchPlayer.getTeam().equals(match.getTeamA()) ? match.getTeamB() : match.getTeamA();

                        int totalPlayers = team.getMatchPlayers().size();
                        int alivePlayers = team.getAlivePlayers().size();

                        return ChatColor.RED.toString() + alivePlayers + "§8/§c" + totalPlayers;
                    }
                }
        );
    }
}
