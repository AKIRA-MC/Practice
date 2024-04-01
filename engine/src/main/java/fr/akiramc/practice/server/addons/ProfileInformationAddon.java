package fr.akiramc.practice.server.addons;

import fr.akiramc.bukkit.scoreboard.sidebar.Sidebar;
import fr.akiramc.bukkit.scoreboard.sidebar.SidebarAddon;
import fr.akiramc.bukkit.scoreboard.sidebar.entries.KeyValueSidebarEntry;
import fr.akiramc.bukkit.scoreboard.sidebar.entries.SidebarEntry;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.modules.coins.ProfileCoins;
import fr.akiramc.shared.util.NumberUtils;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Arrays;
import java.util.List;

public class ProfileInformationAddon extends SidebarAddon {
    public ProfileInformationAddon(JavaPlugin plugin) {
        super(plugin, "profile-information");
    }

    @Override
    public Iterable<? extends SidebarEntry> registerEntries(Sidebar sidebar, List<SidebarEntry> currentEntries) {
        return Arrays.asList(
                new KeyValueSidebarEntry(sidebar, "Grade") {
                    @Override
                    public String getValueFor(Player player) {
                        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
                        if (profile == null) {
                            return null;
                        }

                        return String.valueOf(profile.getRanks().getActiveGrant().getRank().getName());
                    }
                },
                new KeyValueSidebarEntry(sidebar, "Guilde") {
                    @Override
                    public String getValueFor(Player player) {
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
                        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
                        if (profile == null) {
                            return null;
                        }

                        ProfileCoins coins = profile.getCoins();
                        return ChatColor.YELLOW + NumberUtils.coolFormat(coins.getCoins()) + " ⛁";
                    }
                }
        );
    }
}
