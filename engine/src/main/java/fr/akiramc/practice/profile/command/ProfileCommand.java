package fr.akiramc.practice.profile.command;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.command.annotations.Command;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.menu.defaults.ConfirmationMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.kit.Kit;
import fr.akiramc.practice.profile.EnginePracticeProfile;
import fr.akiramc.practice.profile.PracticeProfile;
import fr.akiramc.practice.profile.data.EngineProfileData;
import fr.akiramc.practice.profile.data.ProfileData;
import fr.akiramc.practice.profile.menu.NameColorMenu;
import fr.akiramc.practice.profile.menu.cosmetics.CosmeticsMenu;
import fr.akiramc.practice.profile.menu.settings.GlobalSettingsMenu;
import fr.akiramc.shared.API;
import fr.akiramc.shared.ClientAPI;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.punishment.ClientPunishment;
import fr.akiramc.shared.punishment.PunishmentType;
import fr.akiramc.shared.rank.RankWeight;
import fr.akiramc.shared.server.bukkit.BukkitServerType;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.tuple.Pair;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
public class ProfileCommand {
    private final PracticeEngine practiceEngine;

    @Command(names = "settings")
    public void settings(Player player) {
        BukkitAPI.getMenuHandler().openMenu(player, new GlobalSettingsMenu(practiceEngine));
    }

    @Command(names = "fly")
    public void flyCommand(Player player) {
        PracticeProfile profile = practiceEngine.getProfileHandler().getProfile(player);
        if (!profile.hasPrime(player)) {
            player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "buy_prime"));
            return;
        }

        if (!profile.isInLobby()) {
            player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "unavailable_command_in_match"));
            return;
        }

        ProfileData profileData = practiceEngine.getProfileHandler().getProfileData(player.getUniqueId());
        profileData.getSettings().setFlying(!profileData.getSettings().isFlying());
        practiceEngine.getProfileHandler().saveProfileData(profileData);

        if (profileData.getSettings().isFlying()) {
            player.setAllowFlight(true);
            player.setFlying(true);
            player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "fly_enabled"));
        } else {
            player.setAllowFlight(false);
            player.setFlying(false);
            player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "fly_disabled"));
        }
    }

    @Command(names = "list")
    public void listCommand(Player player) {
        PracticeProfile profile = practiceEngine.getProfileHandler().getProfile(player);
        if (!profile.isInLobby()) {
            player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "list_command_not_available"));
            return;
        }

        List<Pair<Player, Profile>> playerToProfile = new ArrayList<>();
        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            Profile onlineProfile = API.getProfileHandler().getProfile(onlinePlayer.getUniqueId());
            playerToProfile.add(Pair.of(onlinePlayer, onlineProfile));
        }

        player.sendMessage("§8§m--------------------------------------§1§2§3");
        player.sendMessage(" §6" + CC.translate(player, "online_count") + "§8: §f" + Bukkit.getOnlinePlayers().size() + " " + CC.translate(player, "player") + "s");
        player.sendMessage("§1§2");

        player.sendMessage(" §6Staff§8: §f" + formatPlayers(player, playerToProfile.stream()
                .filter(pair -> pair.getRight().getDisplayRank().getWeight() >= RankWeight.STAFF)
                .toList()));
        playerToProfile.removeIf(playerProfilePair -> playerProfilePair.getRight().getDisplayRank().getWeight() >= RankWeight.STAFF);

        player.sendMessage(" §dMedia§8: " + formatPlayers(player, playerToProfile.stream()
                .filter(pair -> pair.getRight().getDisplayRank().getWeight() == 17 || pair.getRight().getDisplayRank().getWeight() == 16)
                .toList()));
        playerToProfile.removeIf(playerProfilePair -> playerProfilePair.getRight().getDisplayRank().getWeight() == 17 || playerProfilePair.getRight().getDisplayRank().getWeight() == 16);

        player.sendMessage(" §7Players§8: " + formatPlayers(player, playerToProfile.stream().toList()));

        player.sendMessage("§8§m--------------------------------------§1§2§4");

    }

    private String formatPlayers(Player player, List<Pair<Player, Profile>> players) {
        StringBuilder sb = new StringBuilder();

        List<Pair<Player, Profile>> orderedPlayers = players.stream()
                .sorted((pair1, pair2) -> {
                    int rankWeight1 = pair1.getRight().getDisplayRank().getWeight();
                    int rankWeight2 = pair2.getRight().getDisplayRank().getWeight();
                    return Integer.compare(rankWeight2, rankWeight1);
                })
                .toList();
        if (orderedPlayers.isEmpty()) {
            return "§c" + CC.translate(player, "none");
        }

        for (Pair<Player, Profile> pair : orderedPlayers) {
            PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(pair.getKey());
            Profile profile = pair.getValue();
            String format = (profile.getDisguise().isDisguised() ? "§7" : practiceProfile.getNameColor().toString()) + profile.getDisplayName();

            sb.append(sb.isEmpty() ? "" : "§7, ").append(format);
        }
        return sb.toString();
    }

    @Command(names = "spawn")
    public void spawnCommand(Player player) {
        PracticeProfile profile = practiceEngine.getProfileHandler().getProfile(player);
        if (!profile.isInLobby()) {
            player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "spawn_command_not_available"));
            return;
        }

        profile.teleportToSpawn();
        player.playSound(player.getLocation(), Sound.ORB_PICKUP, 1f, 1f);
    }

    @Command(names = {"cosmetics", "pets", "mounts", "killeffects"})
    public void cosmeticsCommand(Player player) {
        EnginePracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player);
        BukkitAPI.getMenuHandler().openMenu(player, new CosmeticsMenu(practiceEngine, practiceProfile.getSelectedCosmeticType()));
    }

    @Command(names = "statsreset", async = true)
    public void resetStats(Player player, @Param(name = "target", completePlayers = true, baseValue = "me") String targetName) {
        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
        if (targetName.equals("me") && !profile.getRanks().hasPermission(RankWeight.ADMIN)) {
            targetName = player.getName();
        }

        UUID targetUUID = targetName.equals("me") ? player.getUniqueId() : API.getProfileHandler().getUniqueId(targetName);
        if (targetUUID == null) {
            player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "profile_player_not_found", targetName));
            return;
        }

        Profile targetData = API.getProfileHandler().loadProfile(targetUUID);
        EngineProfileData practiceTargetData = (EngineProfileData) practiceEngine.getProfileHandler().getProfileData(targetUUID);
        if (targetData.getPracticeStatsReset() <= 0) {
            player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "profile_no_stats_reset_tokens"));
            return;
        }

        BukkitAPI.getMenuHandler().openMenu(player, new ConfirmationMenu(CC.translate(player, "profile_stats_reset_title"),
                new ItemBuilder(Material.SKULL_ITEM).setName("§6§l" + targetData.getName()).setLore(" §8» §7Stats Reset Tokens: §a" + targetData.getPracticeStatsReset())
                        .setDurability(SkullType.PLAYER.ordinal()).setSkullOwner(targetData.getName()).toItemStack(), null,
                player1 -> {
                    targetData.setPracticeStatsReset(targetData.getPracticeStatsReset() - 1);
                    practiceTargetData.getStatsResets().add(System.currentTimeMillis());
                    practiceTargetData.resetStats();
                    targetData.setPlayTime(0L);
                    for (Kit kit : practiceEngine.getSeasonHandler().getCurrentSeasonKits()) {
                        practiceTargetData.getStatistics(kit).setHighestElo(1400);
                    }
                    practiceEngine.getProfileHandler().saveProfileData(practiceTargetData);
                    API.getProfileHandler().saveProfile(targetData);

                    player1.closeInventory();
                    player1.sendMessage(CC.translate(CC.AKIRA_PREFIX, player1, "profile_stats_reset_success"));
                    player1.playSound(player1.getLocation(), Sound.LEVEL_UP, 1f, 2f);
                }));
    }

    @Command(names = "setstatsreset", weight = RankWeight.ADMIN, async = true)
    public void setStatsReset(Player sender, @Param(name = "joueur", completePlayers = true) String target,
                              @Param(name = "number") int number) {
        UUID targetUUID = API.getProfileHandler().getUniqueId(target);
        if (targetUUID == null) {
            sender.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, sender, "profile_player_not_found", "§cLe joueur §4{0}§c n'existe pas.", target));
            return;
        }

        Profile profileData = API.getProfileHandler().loadProfile(targetUUID);
        profileData.setPracticeStatsReset(number);
        API.getProfileHandler().saveProfile(profileData);

        sender.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, sender, "profile_set_stats_reset_tokens", "Le joueur §a{0}§f a désormais §a{1}§f token(s) de réinitialisation de statistiques.", profileData.getName(), String.valueOf(number)));
    }

    @Command(names = "elorecalculation", weight = RankWeight.ADMIN)
    public void startEloRecalculation(Player sender) {
        BukkitAPI.getMenuHandler().openMenu(sender, new ConfirmationMenu(CC.translateOrDefault(sender, "profile_elo_recalculation_title", "Elo Recalculation"), null, null,
                player -> practiceEngine.getMatchHandler().getEloRecalculationProcess().start()));
    }

    @Command(names = "debugbans", weight = RankWeight.ADMIN, async = true)
    public void debugBansCommand(Player sender) {
        int i = 0;
        for (ClientPunishment clientPunishment : ClientAPI.getInstance().getMongoHandler().getPunishmentsCollection().findValidPunishments(Integer.MAX_VALUE, 0).collectList().block()) {
            if (clientPunishment.getServerType() == BukkitServerType.PRACTICE && clientPunishment.getType() == PunishmentType.BAN) {
                if (clientPunishment.getReason().toLowerCase().contains("cheat")) {
                    EngineProfileData profileData = practiceEngine.getProfileHandler().loadProfileData(clientPunishment.getPlayer());
                    if (!profileData.getStatsResets().isEmpty()) {
                        profileData.getStatsResets().removeLast();
                    }
                    profileData.setStatsReset(true);
                    practiceEngine.getProfileHandler().savePersistentProfileDataSync(profileData);
                    i++;

                    sender.sendMessage("Processed ban for " + profileData.getName() + ".");
                }
            }
        }

        sender.sendMessage("Processed " + i + " bans.");
    }

    @Command(names = "togglequeues", weight = RankWeight.RESP)
    public void toggleQueueCommand(Player sender) {
        practiceEngine.getMatchHandler().setQueueDisabled(!practiceEngine.getMatchHandler().isQueueDisabled());
        sender.sendMessage(CC.prefix("Queue is now " + (practiceEngine.getMatchHandler().isQueueDisabled() ? "§cdisabled" : "§aenabled") + ".", CC.AKIRA_PREFIX));
    }

    @Command(names = "adminstatsreset", weight = RankWeight.RESP, async = true)
    public void forceStatsResetCommand(Player sender, @Param(name = "joueur", completePlayers = true) String target,
                                       @Param(name = "reset") boolean reset) {
        UUID targetUUID = API.getProfileHandler().getUniqueId(target);
        if (targetUUID == null) {
            sender.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, sender, "profile_player_not_found", "§cLe joueur §4{0}§c n'existe pas.", target));
            return;
        }

        EngineProfileData profileData = (EngineProfileData) practiceEngine.getProfileHandler().loadProfileData(targetUUID);
        if (profileData.isStatsReset() == reset) {
            sender.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, sender, "profile_admin_stats_reset_already_set", "§cCette option a déjà été définie pour le joueur §4{0}§c.", profileData.getName()));
            return;
        }

        profileData.setStatsReset(reset);
        practiceEngine.getProfileHandler().saveProfileData(profileData);

        if (reset) {
            sender.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, sender, "profile_admin_stats_reset_enabled", "Les statistiques de §a{0}§f seront réinitialisées lors de l'elo recalculation.", profileData.getName()));
        } else {
            sender.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, sender, "profile_admin_stats_reset_disabled", "Les statistiques de §a{0}§f ne seront pas réinitialisées lors de l'elo recalculation.", profileData.getName()));
        }
    }

    @Command(names = "cancelstatsreset", weight = RankWeight.RESP, async = true)
    public void cancelStatsResetCommand(Player sender, @Param(name = "joueur", completePlayers = true) String target,
                                        @Param(name = "cancel") boolean cancel) {
        UUID targetUUID = API.getProfileHandler().getUniqueId(target);
        if (targetUUID == null) {
            sender.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, sender, "profile_player_not_found", "§cLe joueur §4{0}§c n'existe pas.", target));
            return;
        }

        EngineProfileData profileData = (EngineProfileData) practiceEngine.getProfileHandler().loadProfileData(targetUUID);
        if (profileData.getStatsResets().isEmpty() && cancel) {
            sender.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, sender, "profile_cancel_stats_reset_none", "§cLe joueur §4{0}§c n'a eu aucune réinitialisation de statistiques.", profileData.getName()));
            return;
        }

        if (!cancel && !profileData.isCancelStatsReset()) {
            sender.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, sender, "profile_cancel_stats_reset_not_needed", "§cLe joueur §4{0}§c n'a pas de réinitialisation de statistiques à annuler.", profileData.getName()));
            return;
        }

        profileData.setCancelStatsReset(cancel);
        practiceEngine.getProfileHandler().saveProfileData(profileData);

        if (cancel) {
            sender.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, sender, "profile_cancel_stats_reset_enabled", "Le dernier reset de statistiques de §a{0}§f sera annulé lors de l'elo recalculation.", profileData.getName()));
        } else {
            sender.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, sender, "profile_cancel_stats_reset_disabled", "Le dernier reset de statistiques de §a{0}§f ne sera pas annulé lors de l'elo recalculation.", profileData.getName()));
        }
    }

    @Command(names = "namecolor", async = true)
    public void setNameColor(Player player) {
        PracticeProfile profile = practiceEngine.getProfileHandler().getProfile(player);
        if (!profile.hasLite(player)) {
            player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "profile_name_color_require_lite", "§cVous devez au moins posséder le Lite."));
            return;
        }

        BukkitAPI.getMenuHandler().openMenu(player.getPlayer(), new NameColorMenu(practiceEngine));
    }
}
