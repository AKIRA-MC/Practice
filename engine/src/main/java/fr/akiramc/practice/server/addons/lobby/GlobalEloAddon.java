package fr.akiramc.practice.server.addons.lobby;

import fr.akiramc.bukkit.scoreboard.sidebar.Sidebar;
import fr.akiramc.bukkit.scoreboard.sidebar.SidebarAddon;
import fr.akiramc.bukkit.scoreboard.sidebar.entries.KeyValueSidebarEntry;
import fr.akiramc.bukkit.scoreboard.sidebar.entries.SidebarEntry;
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
                new KeyValueSidebarEntry(sidebar, "Rank") {
                    @Override
                    public String getValueFor(Player player) {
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

                        EloRank nextRank = EloRank.getRank(profileData.getGlobalElo());
                        return nextRank == null ? "§cAucun" : nextRank.getColor() + nextRank.getName();
                    }
                },
                new SidebarEntry(sidebar) {
                    @Override
                    public String getLine(Player player, List<String> slots, int position, int remainingSize) {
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
                        if (rank == EloRank.SILVER) {
                            rank = EloRank.GOLD;
                        }

                        int start = rank.getMinElo() == Integer.MIN_VALUE ? 1400 : rank.getMinElo();
                        int globalElo = profileData.getGlobalElo();
                        int objectiveElo = rank.getMaxElo();
                        int percent = (int) (((double) globalElo - start) / (objectiveElo - start) * 100);
                        if (percent > 100) {
                            percent = 100;
                        } else if (percent < 0) {
                            percent = 0;
                        }

                        int current = globalElo - rank.getMinElo();
                        if (current <= 0) {
                            current = 0;
                        }
                        ChatColor chatColor;
                        if (current <= 25) {
                            chatColor = ChatColor.RED;
                        } else if (current <= 50) {
                            chatColor = ChatColor.GOLD;
                        } else if (current <= 75) {
                            chatColor = ChatColor.YELLOW;
                        } else {
                            chatColor = ChatColor.GREEN;
                        }

                        return " §8[" + ProgressBar.getSimpleProgressBar(current, 100, 25, '|',
                                chatColor, ChatColor.GRAY) + "§8] §6" + percent + "%";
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
