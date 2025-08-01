package fr.akiramc.practice.item.list.replay;

import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.item.ItemState;
import fr.akiramc.practice.item.PracticeItem;
import fr.akiramc.practice.match.EngineMatch;
import fr.akiramc.practice.profile.PracticeProfile;
import fr.akiramc.practice.replay.MatchReplay;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Collection;
import java.util.List;

@RequiredArgsConstructor
public class ReplayPauseItem implements PracticeItem {
    private final PracticeEngine practiceEngine;

    @Override
    public Material getMaterial() {
        return Material.INK_SACK;
    }

    @Override
    public ItemStack getItemStack(PracticeProfile profile, Player player) {
        String name = getName(profile, player);
        if (name == null) {
            return null;
        }

        MatchReplay matchReplay = ((EngineMatch) profile.getSpectatingMatch()).getReplayProcess();
        int data = matchReplay.isPaused() ? 8 : 10;
        ItemBuilder itemBuilder = new ItemBuilder(getMaterial()).setDurability(data);
        setCoolName(itemBuilder, player, name);
        if (hasGlow()) {
            itemBuilder.addEnchant(Enchantment.DURABILITY, 1);
        }

        return itemBuilder.hideItemFlags().toItemStack();
    }

    @Override
    public String getName(PracticeProfile profile, Player player) {
        if (profile.getSpectatingMatch() == null || ((EngineMatch) profile.getSpectatingMatch()).getReplayProcess() == null) {
            return null;
        }

        MatchReplay matchReplay = ((EngineMatch) profile.getSpectatingMatch()).getReplayProcess();
        return CC.translateOrDefault(player, "replay_pause_item_name", 
            "§b§LReplay §8({0}§8)", 
            (matchReplay.isPaused() ? "§c§l❙❙" : "§a§l➤"));
    }

    @Override
    public void onClick(PracticeProfile profile, Player player) {
        if (profile.getSpectatingMatch() == null || ((EngineMatch) profile.getSpectatingMatch()).getReplayProcess() == null) {
            return;
        }

        MatchReplay matchReplay = ((EngineMatch) profile.getSpectatingMatch()).getReplayProcess();
        matchReplay.setPaused(!matchReplay.isPaused());

        profile.refreshInventory();
    }

    @Override
    public int getSlot(PracticeProfile profile, Player player) {
        return 4;
    }

    @Override
    public Collection<ItemState> getStates() {
        return List.of(ItemState.REPLAY);
    }
}
