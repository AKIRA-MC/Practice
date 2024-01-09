package fr.akiramc.practice.item;

import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.item.list.CreatePartyItem;
import fr.akiramc.practice.item.list.KitEditorItem;
import fr.akiramc.practice.item.list.QueueItem;
import fr.akiramc.practice.item.list.party.*;
import fr.akiramc.practice.item.listeners.ItemListener;
import fr.akiramc.practice.profile.PracticeProfile;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.PluginManager;

import java.util.*;

public class EngineItemHandler implements ItemHandler {
    private final PracticeEngine practiceEngine;

    private final List<Item> items = new ArrayList<>();

    public EngineItemHandler(PracticeEngine practiceEngine) {
        this.practiceEngine = practiceEngine;

        PluginManager pluginManager = practiceEngine.getServer().getPluginManager();
        pluginManager.registerEvents(new ItemListener(practiceEngine, this), practiceEngine);

        this.registerItems();
    }

    private void registerItems() {
        items.addAll(Arrays.asList(
                new KitEditorItem(practiceEngine),
                new CreatePartyItem(practiceEngine),
                new PartyInfoItem(practiceEngine),
                new PartyLeaveItem(practiceEngine),
                new PartyDuelItem(practiceEngine),
                new PartySplitItem(practiceEngine),
                new PartyFFAItem(practiceEngine),
                new QueueItem(practiceEngine)
        ));
    }

    @Override
    public Collection<Item> getItems() {
        return Collections.unmodifiableCollection(items);
    }

    @Override
    public Item getItemByItemStack(ItemStack itemStack) {
        return items.stream().filter(item -> item.getItemStack().isSimilar(itemStack)).findFirst().orElse(null);
    }

    @Override
    public boolean isApplicable(Item item, PracticeProfile profile) {
        if (profile.getMatch() != null) {
            return false;
        }

        if (profile.getSpectatingMatch() != null) {
            return item.getStates().contains(ItemState.SPEC);
        }

        if (profile.isInParty()) {
            if (!profile.getParty().getPartyMember(profile.getUniqueId()).isLeader()
                    && item.getStates().contains(ItemState.PARTY_LEADER)) {
                return false;
            }

            return item.getStates().contains(ItemState.PARTY);
        }

        return item.getStates().

                contains(ItemState.NORMAL);
    }
}
