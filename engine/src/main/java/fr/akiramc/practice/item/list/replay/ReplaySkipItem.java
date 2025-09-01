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
public class ReplaySkipItem implements PracticeItem {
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

        ItemBuilder itemBuilder = new ItemBuilder(add ? Heads.GREEN_PLUS.createItemStack(player) : Heads.RED_MINUS.createItemStack(player));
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

        return CC.translateOrDefault(player, add ? "replay_skip_forward_item_name" : "replay_skip_backward_item_name",
            "{0}5 secondes", 
            add ? "§a§l+" : "§c§l-");
    }

    @Override
    public void onClick(PracticeProfile profile, Player player) {
        if (profile.getSpectatingMatch() == null || ((EngineMatch) profile.getSpectatingMatch()).getReplayProcess() == null) {
            return;
        }

        MatchReplay matchReplay = ((EngineMatch) profile.getSpectatingMatch()).getReplayProcess();
        if (add) {
            matchReplay.setTicksToSkip(5 * 20);
        } else {
            matchReplay.setTicksToRollback(5 * 20);
        }
    }

    @Override
    public int getSlot(PracticeProfile profile, Player player) {
        return add ? 5 : 3;
    }

    @Override
    public Collection<ItemState> getStates() {
        return List.of(ItemState.REPLAY);
    }
}
