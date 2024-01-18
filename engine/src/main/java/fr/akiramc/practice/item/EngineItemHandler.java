package fr.akiramc.practice.item;

import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.item.list.CreatePartyPracticeItem;
import fr.akiramc.practice.item.list.KitEditorPracticeItem;
import fr.akiramc.practice.item.list.QueuePracticeItem;
import fr.akiramc.practice.item.list.party.*;
import fr.akiramc.practice.item.listeners.ItemListener;
import fr.akiramc.practice.profile.PracticeProfile;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.PluginManager;

import java.util.*;

public class EngineItemHandler implements ItemHandler {
    private final PracticeEngine practiceEngine;

    private final List<PracticeItem> items = new ArrayList<>();

    public EngineItemHandler(PracticeEngine practiceEngine) {
        this.practiceEngine = practiceEngine;

        PluginManager pluginManager = practiceEngine.getServer().getPluginManager();
        pluginManager.registerEvents(new ItemListener(practiceEngine, this), practiceEngine);

        this.registerItems();
    }

    private void registerItems() {
        items.addAll(Arrays.asList(
                new KitEditorPracticeItem(practiceEngine),
                new CreatePartyPracticeItem(practiceEngine),
                new PartyInfoPracticeItem(practiceEngine),
                new PartyLeavePracticeItem(practiceEngine),
                new PartyDuelPracticeItem(practiceEngine),
                new PartySplitPracticeItem(practiceEngine),
                new PartyFFAPracticeItem(practiceEngine),
                new QueuePracticeItem(practiceEngine)
        ));
    }

    @Override
    public Collection<PracticeItem> getItems() {
        return Collections.unmodifiableCollection(items);
    }

    @Override
    public PracticeItem getItemByItemStack(ItemStack itemStack) {
        return items.stream().filter(item -> item.getItemStack().isSimilar(itemStack)).findFirst().orElse(null);
    }

    @Override
    public boolean isApplicable(PracticeItem item, PracticeProfile profile) {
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
