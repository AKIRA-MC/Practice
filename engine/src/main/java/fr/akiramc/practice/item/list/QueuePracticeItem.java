package fr.akiramc.practice.item.list;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.item.ItemState;
import fr.akiramc.practice.item.PracticeItem;
import fr.akiramc.practice.kit.EngineKit;
import fr.akiramc.practice.kit.Kit;
import fr.akiramc.practice.kit.menu.RankedKitMenu;
import fr.akiramc.practice.profile.PracticeProfile;
import fr.akiramc.practice.profile.data.ProfileData;
import fr.akiramc.practice.profile.data.settings.ProfileSettings;
import fr.akiramc.practice.profile.queue.EngineProfileQueue;
import fr.akiramc.practice.profile.queue.ProfileQueue;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.List;

@RequiredArgsConstructor
public class QueuePracticeItem implements PracticeItem {
    private final PracticeEngine practiceEngine;

    @Override
    public Material getMaterial() {
        return Material.DIAMOND_SWORD;
    }

    @Override
    public boolean hasGlow() {
        return true;
    }

    @Override
    public String getName(PracticeProfile profile, Player player) {
        return CC.translateOrDefault(player, "item_queue_title", "§6§lQueue");
    }

    @Override
    public void onClick(PracticeProfile profile, Player player) {
        if (practiceEngine.getMatchHandler().isQueueDisabled()) {
            player.sendMessage(CC.prefix("§cQueues are currently disabled.", CC.AKIRA_PREFIX));
            player.playSound(player.getLocation(), Sound.VILLAGER_NO, 1f, 1f);
            return;
        }

        BukkitAPI.getMenuHandler().openMenu(player, new RankedKitMenu(practiceEngine) {
            @Override
            public String getTitle(Player player) {
                return CC.translateOrDefault(player, "item_queue_menu_title", "Queue");
            }

            @Override
            public boolean isQueueMenu() {
                return true;
            }

            @Override
            public boolean isShowKitPlayers() {
                return true;
            }

            @Override
            public boolean isAutoUpdate() {
                return true;
            }

            @Override
            public void onClick(Player player, Kit kit) {
                PracticeProfile profile = practiceEngine.getProfileHandler().getProfile(player);
                ProfileQueue queue = profile.getQueue(kit);
                ProfileData profileData = practiceEngine.getProfileHandler().getProfileData(player.getUniqueId());
                ProfileSettings profileSettings = profileData.getSettings();

                if (!profile.isInLobby()) {
                    player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "item_queue_must_be_in_lobby", "§cVous devez être dans le lobby pour rejoindre une queue."));
                    return;
                }

                player.playSound(player.getLocation(), Sound.ORB_PICKUP, 1f, 1f);
                if (queue == null) {
                    profile.addQueue(new EngineProfileQueue(profile, (EngineKit) kit, profileSettings.isOnlyRanked()));
                    player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "item_queue_joined", "Vous avez §arejoint§f la queue du kit §a{0}", kit.getName()));
                } else {
                    profile.removeQueue(queue);
                    player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "item_queue_left", "§cVous avez quitté la queue du kit §4{0}§c.", kit.getName()));
                }
            }
        });
    }

    @Override
    public int getSlot(PracticeProfile profile, Player player) {
        return 0;
    }

    @Override
    public Collection<ItemState> getStates() {
        return List.of(ItemState.NORMAL);
    }
}
