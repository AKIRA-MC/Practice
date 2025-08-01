package fr.akiramc.practice.server.addons.match;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.scoreboard.sidebar.Sidebar;
import fr.akiramc.bukkit.scoreboard.sidebar.SidebarAddon;
import fr.akiramc.bukkit.scoreboard.sidebar.entries.SidebarEntry;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.match.Match;
import fr.akiramc.practice.profile.PracticeProfile;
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
                        if (match == null || !match.isFFA()) {
                            return null;
                        }

                        int totalPlayers = (int) match.getMatchPlayers().stream()
                                .filter(matchPlayer -> matchPlayer.getPlayer() != null)
                                .count();
                        int alivePlayers = (int) match.getMatchPlayers().stream()
                                .filter(matchPlayer -> !matchPlayer.isDead())
                                .count();
                        return " §f" + CC.translate(player, "scoreboard_players") + ": §6" + alivePlayers + "/" + totalPlayers;
                    }
                }
        );
    }
}
