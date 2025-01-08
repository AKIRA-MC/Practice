package fr.akiramc.practice.server.addons.lobby;

import fr.akiramc.bukkit.scoreboard.sidebar.Sidebar;
import fr.akiramc.bukkit.scoreboard.sidebar.SidebarAddon;
import fr.akiramc.bukkit.scoreboard.sidebar.entries.KeyValueSidebarEntry;
import fr.akiramc.bukkit.scoreboard.sidebar.entries.SidebarEntry;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.profile.PracticeProfile;
import fr.akiramc.shared.API;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.List;

public class PracticeInfoAddon extends SidebarAddon {
    private final PracticeEngine practiceEngine;

    public PracticeInfoAddon(PracticeEngine practiceEngine) {
        super(practiceEngine, "practice-info");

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

                        return "§2┃ §f§lServeur  ";
                    }
                },     new KeyValueSidebarEntry(sidebar, "Connectés") {
                    @Override
                    public String getValueFor(Player player) {
                        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());
                        if (!practiceProfile.isInLobby()) {
                            return null;
                        }

                        if (!practiceProfile.isInLobby()) {
                            return null;
                        }

                        return ChatColor.GREEN + String.valueOf(API.getServerHandler().getNetworkPlayers().size());
                    }
                },
                new KeyValueSidebarEntry(sidebar, "Joueurs") {
                    @Override
                    public String getValueFor(Player player) {
                        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());
                        if (!practiceProfile.isInLobby()) {
                            return null;
                        }

                        if (!practiceProfile.isInLobby()) {
                            return null;
                        }

                        return ChatColor.GREEN + String.valueOf(Bukkit.getOnlinePlayers().size())
                                + " §8(§a" + practiceEngine.getMatchHandler().getPlayersInMatch() + "§8)§a";
                    }
                }
        );
    }
}
