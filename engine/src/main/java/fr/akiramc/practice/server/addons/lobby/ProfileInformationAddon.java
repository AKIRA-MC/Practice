package fr.akiramc.practice.server.addons.lobby;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.scoreboard.sidebar.Sidebar;
import fr.akiramc.bukkit.scoreboard.sidebar.SidebarAddon;
import fr.akiramc.bukkit.scoreboard.sidebar.entries.SidebarEntry;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.profile.PracticeProfile;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.modules.coins.ProfileCoins;
import fr.akiramc.shared.profile.modules.level.ProfileLevel;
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
                    public String getLine(Player player, List<String> list, int i, int i1) {
                        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());
                        if (!practiceProfile.isInLobby()) {
                            return null;
                        }

                        boolean legacy = BukkitAPI.isLegacyVersion(player);
                        if (legacy) {
                            return " §6§l" + CC.translate(player, "lobby_player_title");
                        } else {
                            return "§6┃ §f§l" + CC.translate(player, "lobby_player_title");
                        }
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

                        boolean legacy = BukkitAPI.isLegacyVersion(player);
                        if (legacy) {
                            return " §6┃ §f" + CC.translate(player, "lobby_player_rank") + ": " + profile.getRanks().getActiveGrant().getRank().getName();
                        } else {
                            String rank = String.valueOf(profile.getRanks().getActiveGrant().getRank().getPrefix());
                            if (rank.length() <= 2) {
                                rank = "§7§lPLAYER";
                            }
                            return " " + rank.substring(0, 2) + "▪ §f" + CC.translate(player, "lobby_player_rank") + ": " + rank;
                        }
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

                        ProfileCoins profileCoins = profile.getCoins();
                        boolean legacy = BukkitAPI.isLegacyVersion(player);
                        if (legacy) {
                            return " §6┃ §f" + CC.translate(player, "lobby_player_coins") + ": " + ChatColor.YELLOW + NumberUtils.coolFormat(profileCoins.getCoins()) + " ⛁";
                        } else {
                            return " §e▪ §f" + CC.translate(player, "lobby_player_coins") + ": " + ChatColor.YELLOW + NumberUtils.coolFormat(profileCoins.getCoins()) + " ⛁";
                        }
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

                        ProfileLevel profileLevel = profile.getLevel();
                        int percent = (int) (((double) profileLevel.getExperience() / profileLevel.getExperienceNeeded()) * 100);
                        boolean legacy = BukkitAPI.isLegacyVersion(player);
                        if (legacy) {
                            return " §6┃ §f" + CC.translate(player, "lobby_player_level") + ": " + ChatColor.GOLD + profileLevel.getLevel() + " §7(§e" + percent + "%§7)";
                        } else {
                            return " §6▪ §f" + CC.translate(player, "lobby_player_level") + ": " + ChatColor.GOLD + profileLevel.getLevel() + " §7(§e" + percent + "%§7)";
                        }
                    }
                },
                new SidebarEntry(sidebar) {
                    @Override
                    public String getLine(Player player, List<String> list, int i, int i1) {
                        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());
                        if (!practiceProfile.isInLobby()) {
                            return null;
                        }

                        return "§a§l§b§c";
                    }
                }
        );
    }
}
