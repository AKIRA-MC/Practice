package fr.akiramc.practice.server.addons.match;

import fr.akiramc.bukkit.scoreboard.sidebar.Sidebar;
import fr.akiramc.bukkit.scoreboard.sidebar.SidebarAddon;
import fr.akiramc.bukkit.scoreboard.sidebar.entries.KeyValueSidebarEntry;
import fr.akiramc.bukkit.scoreboard.sidebar.entries.SidebarEntry;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.match.Match;
import fr.akiramc.practice.match.MatchPlayer;
import fr.akiramc.practice.profile.EnginePracticeProfile;
import fr.akiramc.practice.profile.PracticeProfile;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.List;

public class DuelMatchAddon extends SidebarAddon {
    private final PracticeEngine practiceEngine;

    public DuelMatchAddon(PracticeEngine practiceEngine) {
        super(practiceEngine, "match-duel");

        this.practiceEngine = practiceEngine;
    }

    @Override
    public Iterable<? extends SidebarEntry> registerEntries(Sidebar sidebar, List<SidebarEntry> currentEntries) {
        return Arrays.asList(
                new SidebarEntry(sidebar) {
                    @Override
                    public String getLine(Player player, List<String> list, int i, int i1) {
                        EnginePracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());
                        Match match = practiceProfile.isSpectating() ? practiceProfile.getSpectatingMatch() : practiceProfile.getMatch();
                        if (match == null || match.isFFA() || match.getMatchPlayers().size() != 2) {
                            return null;
                        }

                        if (practiceProfile.isSpectating()) {
                            if (match.getTeamA().getMatchPlayers().size() != 1 || match.getTeamB().getMatchPlayers().size() != 1) {
                                return null;
                            }

                            MatchPlayer playerA = match.getTeamA().getMatchPlayers().getFirst();
                            MatchPlayer playerB = match.getTeamB().getMatchPlayers().getFirst();
                            if (playerA == null || playerB == null) {
                                return null;
                            }

                            PracticeProfile profileA = practiceEngine.getProfileHandler().getProfile(playerA.getUniqueId());
                            PracticeProfile profileB = practiceEngine.getProfileHandler().getProfile(playerB.getUniqueId());
                            if (profileA == null || profileB == null) {
                                return null;
                            }
                        }

                        return "§6┃ §f§lDuel";
                    }
                },
                new KeyValueSidebarEntry(sidebar, "Ping") {
                    @Override
                    public String getValueFor(Player player) {
                        int pingA;
                        int pingB;
                        EnginePracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());
                        Match match = practiceProfile.isSpectating() ? practiceProfile.getSpectatingMatch() : practiceProfile.getMatch();
                        if (match == null || match.isFFA() || match.getMatchPlayers().size() != 2) {
                            return null;
                        }

                        if (practiceProfile.isSpectating()) {
                            if (match.getTeamA().getMatchPlayers().size() != 1 || match.getTeamB().getMatchPlayers().size() != 1) {
                                return null;
                            }

                            MatchPlayer playerA = match.getTeamA().getMatchPlayers().getFirst();
                            MatchPlayer playerB = match.getTeamB().getMatchPlayers().getFirst();
                            if (playerA == null || playerB == null) {
                                return null;
                            }

                            PracticeProfile profileA = practiceEngine.getProfileHandler().getProfile(playerA.getUniqueId());
                            PracticeProfile profileB = practiceEngine.getProfileHandler().getProfile(playerB.getUniqueId());
                            if (profileA == null || profileB == null) {
                                return null;
                            }

                            pingA = profileA.getPing();
                            pingB = profileB.getPing();
                        } else {
                            Player otherPlayer = match.getMatchPlayers().stream()
                                    .map(MatchPlayer::getPlayer)
                                    .filter(target -> target != null && !target.equals(player))
                                    .findFirst()
                                    .orElse(null);
                            PracticeProfile targetProfile = otherPlayer == null ? null : practiceEngine.getProfileHandler()
                                    .getProfile(otherPlayer.getUniqueId());

                            pingA = practiceProfile.getPing();
                            pingB = targetProfile == null ? 0 : targetProfile.getPing();
                        }

                        return ChatColor.GREEN.toString() + pingA + " §8┃ " + ChatColor.RED + pingB;
                    }
                },
                new KeyValueSidebarEntry(sidebar, "CPS") {
                    @Override
                    public String getValueFor(Player player) {
                        int cpsA;
                        int cpsB;
                        EnginePracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());
                        Match match = practiceProfile.isSpectating() ? practiceProfile.getSpectatingMatch() : practiceProfile.getMatch();
                        if (match == null || match.isFFA() || match.getMatchPlayers().size() != 2) {
                            return null;
                        }

                        if (practiceProfile.isSpectating()) {
                            if (match.getTeamA().getMatchPlayers().size() != 1 || match.getTeamB().getMatchPlayers().size() != 1) {
                                return null;
                            }

                            MatchPlayer playerA = match.getTeamA().getMatchPlayers().getFirst();
                            MatchPlayer playerB = match.getTeamB().getMatchPlayers().getFirst();
                            if (playerA == null || playerB == null) {
                                return null;
                            }

                            PracticeProfile profileA = practiceEngine.getProfileHandler().getProfile(playerA.getUniqueId());
                            PracticeProfile profileB = practiceEngine.getProfileHandler().getProfile(playerB.getUniqueId());
                            if (profileA == null || profileB == null) {
                                return null;
                            }

                            cpsA = profileA.getClicksPerSecond();
                            cpsB = profileB.getClicksPerSecond();
                        } else {
                            Player otherPlayer = match.getMatchPlayers().stream()
                                    .map(MatchPlayer::getPlayer)
                                    .filter(target -> target != null && !target.equals(player))
                                    .findFirst()
                                    .orElse(null);
                            PracticeProfile targetProfile = otherPlayer == null ? null : practiceEngine.getProfileHandler()
                                    .getProfile(otherPlayer.getUniqueId());

                            cpsA = practiceProfile.getClicksPerSecond();
                            cpsB = targetProfile == null ? 0 : targetProfile.getClicksPerSecond();
                        }

                        practiceProfile.getRecentClicks().removeIf(clickTime -> clickTime + 1000 < System.currentTimeMillis());
                        return ChatColor.GREEN.toString() + cpsA + " §8┃ " + ChatColor.RED + cpsB;
                    }
                }
        );
    }
}
