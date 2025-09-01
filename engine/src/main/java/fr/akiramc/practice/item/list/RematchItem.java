package fr.akiramc.practice.item.list;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.duel.menu.DuelArenaMenu;
import fr.akiramc.practice.item.ItemState;
import fr.akiramc.practice.item.PracticeItem;
import fr.akiramc.practice.kit.EngineKit;
import fr.akiramc.practice.kit.Kit;
import fr.akiramc.practice.profile.PracticeProfile;
import fr.akiramc.practice.profile.data.ProfileData;
import fr.akiramc.practice.profile.data.settings.ProfileSettings;
import fr.akiramc.practice.profile.queue.EngineProfileQueue;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.List;

@RequiredArgsConstructor
public class RematchItem implements PracticeItem {
    private final PracticeEngine practiceEngine;

    @Override
    public Material getMaterial() {
        return Material.PAPER;
    }

    @Override
    public String getName(PracticeProfile profile, Player player) {
        if (!profile.getLastQueueKits().isEmpty()) {
            return CC.translateOrDefault(player, "item_rematch_title", "§6§lRematch");
        }
        if (profile.getLastDuelUniqueId() != null) {
            PracticeProfile targetProfile = practiceEngine.getProfileHandler().getProfile(profile.getLastDuelUniqueId());
            if (targetProfile != null) {
                return CC.translateOrDefault(player, "item_rematch_with_player", "§7Rematch §6§l{0}", targetProfile.getName());
            }
        }
        return null;
    }

    @Override
    public boolean hasGlow() {
        return true;
    }

    @Override
    public void onClick(PracticeProfile profile, Player player) {
        if (practiceEngine.getMatchHandler().isQueueDisabled()) {
            player.sendMessage(CC.prefix("§cQueues are currently disabled.", CC.AKIRA_PREFIX));
            player.playSound(player.getLocation(), Sound.VILLAGER_NO, 1f, 1f);
            return;
        }


        ProfileData profileData = practiceEngine.getProfileHandler().getProfileData(player.getUniqueId());
        ProfileSettings profileSettings = profileData.getSettings();

        if (!profile.isInLobby()) {
            player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "item_rematch_must_be_in_lobby", "§cVous devez être dans le lobby pour rejoindre une queue."));
            return;
        }

        if (profile.getLastDuelUniqueId() != null) {
            PracticeProfile targetProfile = practiceEngine.getProfileHandler().getProfile(profile.getLastDuelUniqueId());
            if (targetProfile != null) {
                BukkitAPI.getMenuHandler().openMenu(player, new DuelArenaMenu(practiceEngine, targetProfile, profile.getLastDuelKit(), null));
                return;
            }
        }

        if (!profile.getLastQueueKits().isEmpty()) {
            player.getInventory().setItem(this.getSlot(profile, player), null);
            for (Kit kit : profile.getLastQueueKits()) {
                if (profile.getQueue(kit) != null) {
                    continue;
                }

                if (!practiceEngine.getSeasonHandler().getCurrentSeasonKits().contains(kit)) {
                    kit = practiceEngine.getKitHandler().getKit("Random");
                }

                profile.addQueue(new EngineProfileQueue(profile, (EngineKit) kit, profileSettings.isOnlyRanked()));
            }
            profile.getLastQueueKits().clear();
            player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "item_rematch_joined_all_queues", "Vous avez rejoint toutes vos §aqueues §fprécédentes."));
            player.playSound(player.getLocation(), Sound.ORB_PICKUP, 1f, 1f);
        }
    }

    @Override
    public int getSlot(PracticeProfile profile, Player player) {
        return 2;
    }

    @Override
    public Collection<ItemState> getStates() {
        return List.of(ItemState.NORMAL);
    }
}
