package fr.akiramc.practice.item.list.replay;

import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.item.ItemState;
import fr.akiramc.practice.item.PracticeItem;
import fr.akiramc.practice.match.EngineMatch;
import fr.akiramc.practice.profile.PracticeProfile;
import fr.akiramc.practice.replay.MatchReplay;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Collection;
import java.util.List;

@RequiredArgsConstructor
public class ReplaySpeedItem implements PracticeItem {
    private final PracticeEngine practiceEngine;
    private final boolean add;

    @Override
    public Material getMaterial() {
        return null;
    }

    @Override
    public ItemStack getItemStack(PracticeProfile profile, Player player) {
        String name = getName(profile, player);
        if (name == null) {
            return null;
        }

        ItemBuilder itemBuilder = new ItemBuilder(add ? Heads.BLUE_ARROW.createItemStack(player) : Heads.ORANGE_ARROW.createItemStack(player));
        setCoolName(itemBuilder, player, name);
        return itemBuilder.hideItemFlags().toItemStack();
    }

    @Override
    public boolean isHead() {
        return true;
    }

    @Override
    public String getName(PracticeProfile profile, Player player) {
        if (profile.getSpectatingMatch() == null || ((EngineMatch) profile.getSpectatingMatch()).getReplayProcess() == null) {
            return null;
        }

        MatchReplay matchReplay = ((EngineMatch) profile.getSpectatingMatch()).getReplayProcess();
        boolean positive = matchReplay.getSpeed() >= 1;
        return CC.translateOrDefault(player, add ? "replay_speed_increase_item_name" : "replay_speed_decrease_item_name",
                "{0} Speed §8({1}{2}x§8)",
                add ? "§9§l+" : "§6§l-",
                positive ? "§a" : "§c",
                String.valueOf(matchReplay.getSpeed()));
    }

    @Override
    public void onClick(PracticeProfile profile, Player player) {
        if (profile.getSpectatingMatch() == null || ((EngineMatch) profile.getSpectatingMatch()).getReplayProcess() == null) {
            return;
        }

        MatchReplay matchReplay = ((EngineMatch) profile.getSpectatingMatch()).getReplayProcess();
        if (add && matchReplay.getSpeed() < 2.50) {
            if (matchReplay.getSpeed() == -0.25) {
                matchReplay.setSpeed(0.25);
            } else {
                matchReplay.setSpeed(matchReplay.getSpeed() + 0.25);
            }
            profile.refreshInventory();
        }

        if (!add && matchReplay.getSpeed() >= -2.50) {
            if (matchReplay.getSpeed() == 0.25) {
                matchReplay.setSpeed(-0.25);
            } else {
                matchReplay.setSpeed(matchReplay.getSpeed() - 0.25);
            }

            profile.refreshInventory();
        }
    }

    @Override
    public int getSlot(PracticeProfile profile, Player player) {
        return add ? 6 : 2;
    }

    @Override
    public Collection<ItemState> getStates() {
        return List.of(ItemState.REPLAY);
    }
}
