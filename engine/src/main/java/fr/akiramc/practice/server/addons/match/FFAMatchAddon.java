package fr.akiramc.practice.server.addons.match;

import fr.akiramc.bukkit.scoreboard.sidebar.Sidebar;
import fr.akiramc.bukkit.scoreboard.sidebar.SidebarAddon;
import fr.akiramc.bukkit.scoreboard.sidebar.entries.KeyValueSidebarEntry;
import fr.akiramc.bukkit.scoreboard.sidebar.entries.SidebarEntry;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.match.Match;
import fr.akiramc.practice.profile.PracticeProfile;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.List;

public class FFAMatchAddon extends SidebarAddon {
    private final PracticeEngine practiceEngine;

    public FFAMatchAddon(PracticeEngine practiceEngine) {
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
                        if (match == null || !match.isFFA() || practiceProfile.isSpectating()) {
                            return null;
                        }

                        return "§6┃ §f§lParty FFA";
                    }
                },
                new KeyValueSidebarEntry(sidebar, "Ping") {
                    @Override
                    public String getValueFor(Player player) {
                        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());
                        Match match = practiceProfile.isSpectating() ? practiceProfile.getSpectatingMatch() : practiceProfile.getMatch();
                        if (match == null || !match.isFFA() || practiceProfile.isSpectating()) {
                            return null;
                        }

                        int ping = practiceProfile.getPing();
                        return ChatColor.GREEN.toString() + ping;
                    }
                },
                new KeyValueSidebarEntry(sidebar, "Joueurs") {
                    @Override
                    public String getValueFor(Player player) {
                        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());
                        Match match = practiceProfile.isSpectating() ? practiceProfile.getSpectatingMatch() : practiceProfile.getMatch();
                        if (match == null || !match.isFFA()) {
                            return null;
                        }

                        int totalPlayers = (int) match.getMatchPlayers().stream()
                                .filter(matchPlayer -> matchPlayer.getPlayer() != null)
                                .count();
                        int alivePlayers = (int) match.getMatchPlayers().stream()
                                .filter(matchPlayer -> !matchPlayer.isDead())
                                .count();
                        return ChatColor.RED.toString() + alivePlayers + "§8/§c" + totalPlayers;
                    }
                }
        );
    }
}
