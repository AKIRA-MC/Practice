package fr.akiramc.practice.server.addons.lobby;

import fr.akiramc.bukkit.scoreboard.sidebar.Sidebar;
import fr.akiramc.bukkit.scoreboard.sidebar.SidebarAddon;
import fr.akiramc.bukkit.scoreboard.sidebar.entries.KeyValueSidebarEntry;
import fr.akiramc.bukkit.scoreboard.sidebar.entries.SidebarEntry;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.profile.PracticeProfile;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.modules.coins.ProfileCoins;
import fr.akiramc.shared.util.NumberUtils;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.List;

public class ProfileInformationAddon extends SidebarAddon {
    private final PracticeEngine practiceEngine;

    public ProfileInformationAddon(PracticeEngine practiceEngine) {
        super(practiceEngine, "profile-information");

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

                        return "§6┃ §f§l" + player.getName();
                    }
                }, new KeyValueSidebarEntry(sidebar, "Grade") {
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

                        return String.valueOf(profile.getRanks().getActiveGrant().getRank().getName());
                    }
                },
                new KeyValueSidebarEntry(sidebar, "Clan") {
                    @Override
                    public String getValueFor(Player player) {
                        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());
                        if (!practiceProfile.isInLobby()) {
                            return null;
                        }

                        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
                        if (profile == null || profile.getGuild() == null) {
                            return null;
                        }

                        return ChatColor.GOLD + profile.getGuild().getName();
                    }
                },
                new KeyValueSidebarEntry(sidebar, "Coins") {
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

                        ProfileCoins coins = profile.getCoins();
                        return ChatColor.YELLOW + NumberUtils.coolFormat(coins.getCoins()) + " ⛁";
                    }
                },
                new SidebarEntry(sidebar) {
                    @Override
                    public String getLine(Player player, List<String> slots, int position, int remainingSize) {
                        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());
                        if (!practiceProfile.isInLobby()) {
                            return null;
                        }

                        return "§1";
                    }
                }
        );
    }
}
