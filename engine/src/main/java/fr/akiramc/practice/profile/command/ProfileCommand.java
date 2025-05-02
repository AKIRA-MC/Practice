package fr.akiramc.practice.profile.command;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.command.annotations.Command;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.menu.defaults.ConfirmationMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.kit.Kit;
import fr.akiramc.practice.profile.PracticeProfile;
import fr.akiramc.practice.profile.data.EngineProfileData;
import fr.akiramc.practice.profile.menu.NameColorMenu;
import fr.akiramc.shared.API;
import fr.akiramc.shared.rank.RankWeight;
import lombok.RequiredArgsConstructor;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.UUID;

@RequiredArgsConstructor
public class ProfileCommand {
    private final PracticeEngine practiceEngine;

    @Command(names = "statsreset")
    public void resetStats(Player sender) {
        EngineProfileData profileData = (EngineProfileData) practiceEngine.getProfileHandler().getProfileData(sender.getUniqueId());
        if (profileData.getStatsResetTokens() <= 0) {
            sender.sendMessage(CC.prefix("§cVous n'avez aucun token de réinitialisation de statistiques.", CC.AKIRA_PREFIX));
            return;
        }

        BukkitAPI.getMenuHandler().openMenu(sender, new ConfirmationMenu("Réinitialisation de statistiques", null, null, player -> {
            profileData.setStatsResetTokens(profileData.getStatsResetTokens() - 1);
            profileData.getStatsResets().add(System.currentTimeMillis());
            profileData.resetStats();
            profileData.setPlayTime(0L);
            for (Kit kit : practiceEngine.getSeasonHandler().getCurrentSeasonKits()) {
                profileData.getStatistics(kit).setHighestElo(1400);
            }
            practiceEngine.getProfileHandler().saveProfileData(profileData);

            player.closeInventory();
            player.sendMessage(CC.prefix("Vos statistiques ont été réinitialisées avec succès.", CC.AKIRA_PREFIX));
            player.playSound(player.getLocation(), Sound.LEVEL_UP, 1f, 2f);
        }));
    }

    @Command(names = "setstatsreset", weight = RankWeight.ADMIN)
    public void setStatsReset(Player sender, @Param(name = "joueur", completePlayers = true) String target,
                              @Param(name = "number") int number) {
        UUID targetUUID = API.getProfileHandler().getUniqueId(target);
        if (targetUUID == null) {
            sender.sendMessage(CC.prefix("§cLe joueur §4" + target + "§c n'existe pas.", CC.AKIRA_PREFIX));
            return;
        }

        EngineProfileData profileData = (EngineProfileData) practiceEngine.getProfileHandler().loadProfileData(targetUUID);
        profileData.setStatsResetTokens(number);
        practiceEngine.getProfileHandler().saveProfileData(profileData);

        sender.sendMessage(CC.prefix("Le joueur §a" + profileData.getName() + "§f a désormais §a" + number + "§f token(s) de réinitialisation de statistiques.",
                CC.AKIRA_PREFIX));
    }

    @Command(names = "elorecalculation", weight = RankWeight.ADMIN)
    public void startEloRecalculation(Player sender) {
        BukkitAPI.getMenuHandler().openMenu(sender, new ConfirmationMenu("Elo Recalculation", null, null,
                player -> practiceEngine.getMatchHandler().getEloRecalculationProcess().start()));
    }

    @Command(names = "adminstatsreset", weight = RankWeight.RESP, async = true)
    public void forceStatsResetCommand(Player sender, @Param(name = "joueur", completePlayers = true) String target,
                                       @Param(name = "reset") boolean reset) {
        UUID targetUUID = API.getProfileHandler().getUniqueId(target);
        if (targetUUID == null) {
            sender.sendMessage(CC.prefix("§cLe joueur §4" + target + "§c n'existe pas.", CC.AKIRA_PREFIX));
            return;
        }

        EngineProfileData profileData = (EngineProfileData) practiceEngine.getProfileHandler().loadProfileData(targetUUID);
        if (profileData.isStatsReset() == reset) {
            sender.sendMessage(CC.prefix("§cCette option a déjà été définie pour le joueur §4" + profileData.getName() + "§c.", CC.AKIRA_PREFIX));
            return;
        }

        profileData.setStatsReset(reset);
        practiceEngine.getProfileHandler().saveProfileData(profileData);

        if (reset) {
            sender.sendMessage(CC.prefix("Les statistiques de §a" + profileData.getName() + "§f seront réinitialisées lors " +
                    "de l'elo recalculation.", CC.AKIRA_PREFIX));
        } else {
            sender.sendMessage(CC.prefix("Les statistiques de §a" + profileData.getName() + "§f ne seront pas réinitialisées lors " +
                    "de l'elo recalculation.", CC.AKIRA_PREFIX));
        }
    }

    @Command(names = "cancelstatsreset", weight = RankWeight.RESP, async = true)
    public void cancelStatsResetCommand(Player sender, @Param(name = "joueur", completePlayers = true) String target,
                                        @Param(name = "cancel") boolean cancel) {
        UUID targetUUID = API.getProfileHandler().getUniqueId(target);
        if (targetUUID == null) {
            sender.sendMessage(CC.prefix("§cLe joueur §4" + target + "§c n'existe pas.", CC.AKIRA_PREFIX));
            return;
        }

        EngineProfileData profileData = (EngineProfileData) practiceEngine.getProfileHandler().loadProfileData(targetUUID);
        if (profileData.getStatsResets().isEmpty() && cancel) {
            sender.sendMessage(CC.prefix("§cLe joueur §4" + profileData.getName() + "§c n'a eu aucune réinitialisation de statistiques.", CC.AKIRA_PREFIX));
            return;
        }

        if (!cancel && !profileData.isCancelStatsReset()) {
            sender.sendMessage(CC.prefix("§cLe joueur §4" + profileData.getName() + "§c n'a pas de réinitialisation de statistiques à annuler.", CC.AKIRA_PREFIX));
            return;
        }

        profileData.setCancelStatsReset(cancel);
        practiceEngine.getProfileHandler().saveProfileData(profileData);

        if (cancel) {
            sender.sendMessage(CC.prefix("Le dernier reset de statistiques de §a" + profileData.getName() + "§f sera annulé lors " +
                    "de l'elo recalculation.", CC.AKIRA_PREFIX));
        } else {
            sender.sendMessage(CC.prefix("Le dernier reset de statistiques de §a" + profileData.getName() + "§f ne sera pas annulé lors " +
                    "de l'elo recalculation.", CC.AKIRA_PREFIX));
        }
    }

    @Command(names = "namecolor", async = true)
    public void setNameColor(Player player) {
        PracticeProfile profile = practiceEngine.getProfileHandler().getProfile(player);
        if (!profile.hasLite(player)) {
            player.sendMessage(CC.prefix("§cVous devez au moins posséder le Lite.", CC.AKIRA_PREFIX));
            return;
        }

        BukkitAPI.getMenuHandler().openMenu(player.getPlayer(), new NameColorMenu(practiceEngine));
    }
}
