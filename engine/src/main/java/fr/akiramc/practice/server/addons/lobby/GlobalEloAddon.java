package fr.akiramc.practice.server.addons.lobby;

import fr.akiramc.bukkit.scoreboard.sidebar.Sidebar;
import fr.akiramc.bukkit.scoreboard.sidebar.SidebarAddon;
import fr.akiramc.bukkit.scoreboard.sidebar.entries.KeyValueSidebarEntry;
import fr.akiramc.bukkit.scoreboard.sidebar.entries.RegularSidebarEntry;
import fr.akiramc.bukkit.scoreboard.sidebar.entries.SidebarEntry;
import fr.akiramc.bukkit.scoreboard.sidebar.entries.SimpleSidebarEntry;
import fr.akiramc.bukkit.util.ProgressBar;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.profile.PracticeProfile;
import fr.akiramc.practice.profile.data.ProfileData;
import fr.akiramc.practice.profile.data.statistics.EloRank;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.List;

public class GlobalEloAddon extends SidebarAddon {
    private final PracticeEngine practiceEngine;

    public GlobalEloAddon(PracticeEngine practiceEngine) {
        super(practiceEngine, "global-elo");

        this.practiceEngine = practiceEngine;
    }

    @Override
    public Iterable<? extends SidebarEntry> registerEntries(Sidebar sidebar, List<SidebarEntry> currentEntries) {
        return Arrays.asList(
                new SidebarEntry(sidebar) {
                    @Override
                    public String getLine(Player player, List<String> slots, int position, int remainingSize) {
                        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());
                        if (!practiceProfile.isInLobby()) {
                            return null;
                        }

                        ProfileData profileData = practiceEngine.getProfileHandler().getProfileData(player.getUniqueId());
                        if (profileData == null) {
                            return null;
                        }

                        EloRank rank = EloRank.getRank(profileData.getGlobalElo());
                        return rank.getDarkColor() + "┃ §f§lElo Global";
                    }
                },
                new SidebarEntry(sidebar) {
                    @Override
                    public String getLine(Player player, List<String> list, int i, int i1) {
                        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());
                        if (!practiceProfile.isInLobby()) {
                            return null;
                        }

                        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
                        if (profile == null) {
                            return null;
                        }

                        ProfileData profileData = practiceEngine.getProfileHandler().getProfileData(player.getUniqueId());
                        if (profileData == null) {
                            return null;
                        }

                        EloRank rank = EloRank.getRank(profileData.getGlobalElo());
                        return " §8▪ " + rank.getColor() + rank.getName() + " §8(" + rank.getColor() + profileData.getGlobalElo() + "§8)";
                    }
                },
                new SidebarEntry(sidebar) {
                    @Override
                    public String getLine(Player player, List<String> slots, int position, int remainingSize) {
                        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());
                        if (!practiceProfile.isInLobby()) {
                            return null;
                        }

                        return "§2";
                    }
                }
        );
    }
}
