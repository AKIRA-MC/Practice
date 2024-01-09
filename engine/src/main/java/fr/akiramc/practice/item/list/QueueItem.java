package fr.akiramc.practice.item.list;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.item.Item;
import fr.akiramc.practice.item.ItemState;
import fr.akiramc.practice.kit.EngineKit;
import fr.akiramc.practice.kit.Kit;
import fr.akiramc.practice.kit.menu.AbstractKitMenu;
import fr.akiramc.practice.profile.PracticeProfile;
import fr.akiramc.practice.profile.data.ProfileData;
import fr.akiramc.practice.profile.data.settings.ProfileSettings;
import fr.akiramc.practice.profile.queue.EngineProfileQueue;
import fr.akiramc.practice.profile.queue.ProfileQueue;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.List;

@RequiredArgsConstructor
public class QueueItem implements Item {
    private final PracticeEngine practiceEngine;

    @Override
    public Material getMaterial() {
        return Material.DIAMOND_SWORD;
    }

    @Override
    public String getName() {
        return "§c§lQueue";
    }

    @Override
    public void onClick(PracticeProfile profile, Player player) {
        BukkitAPI.getMenuHandler().openMenu(player, new AbstractKitMenu(practiceEngine, null) {
            @Override
            public boolean isShowKitPlayers() {
                return true;
            }

            @Override
            public boolean shouldUpdateAfterClick() {
                return true;
            }

            @Override
            public boolean isValid(PracticeProfile profile, Player player, Kit kit) {
                ProfileData profileData = practiceEngine.getProfileHandler().getProfileData(player.getUniqueId());
                ProfileSettings profileSettings = profileData.getSettings();
                if (!kit.isQueue()) {
                    return false;
                }

                return !profileSettings.isOnlyRanked() || kit.isRanked();
            }

            @Override
            public void onClick(Player player, Kit kit) {
                PracticeProfile profile = practiceEngine.getProfileHandler().getProfile(player);
                ProfileQueue queue = profile.getQueue(kit);
                ProfileData profileData = practiceEngine.getProfileHandler().getProfileData(player.getUniqueId());
                ProfileSettings profileSettings = profileData.getSettings();

                if (queue == null) {
                    profile.addQueue(new EngineProfileQueue(profile, (EngineKit) kit, profileSettings.isOnlyRanked()));
                    player.sendMessage(CC.prefix("Vous avez §arejoint§f la queue du kit §a" + kit.getName()));
                } else {
                    profile.removeQueue(queue);
                    player.sendMessage(CC.error("Vous avez quitté la queue du kit §4" + kit.getName() + "§c."));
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
