package fr.akiramc.practice.item;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.event.EventManager;
import com.github.retrooper.packetevents.event.PacketListenerPriority;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.item.list.*;
import fr.akiramc.practice.item.list.party.*;
import fr.akiramc.practice.item.list.replay.ReplayPauseItem;
import fr.akiramc.practice.item.list.replay.ReplaySkipItem;
import fr.akiramc.practice.item.list.replay.ReplaySpeedItem;
import fr.akiramc.practice.item.list.spectator.MatchesPracticeItem;
import fr.akiramc.practice.item.list.spectator.SpecQuitPracticeItem;
import fr.akiramc.practice.item.list.spectator.SpecTeleportPracticeItem;
import fr.akiramc.practice.item.listeners.ItemListener;
import fr.akiramc.practice.match.EngineMatch;
import fr.akiramc.practice.profile.PracticeProfile;
import org.bukkit.entity.Player;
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

        EventManager eventManager = PacketEvents.getAPI().getEventManager();
        eventManager.registerListener(new ItemListener(practiceEngine, this), PacketListenerPriority.NORMAL);

        this.registerItems();
    }

    private void registerItems() {
        items.addAll(Arrays.asList(
                new KitEditorPracticeItem(practiceEngine),
                new CreatePartyPracticeItem(practiceEngine),
                new NavigationPracticeItem(practiceEngine),
                new CosmeticsPracticeItem(practiceEngine),
                new LeaderboardsPracticeItem(practiceEngine),
                new SettingsPracticeItem(practiceEngine),
                new QueuePracticeItem(practiceEngine),
                new RematchItem(practiceEngine),

                // party
                new PartyInfoPracticeItem(practiceEngine),
                new PartyLeavePracticeItem(practiceEngine),
                new PartyDuelPracticeItem(practiceEngine),
                new PartySplitPracticeItem(practiceEngine),
                new PartyFFAPracticeItem(practiceEngine),

                // spectator
                new MatchesPracticeItem(practiceEngine),
                new SpecQuitPracticeItem(practiceEngine),
                new SpecTeleportPracticeItem(practiceEngine),

                // replay
                new ReplayPauseItem(practiceEngine),
                new ReplaySpeedItem(practiceEngine, true),
                new ReplaySpeedItem(practiceEngine, false),
                new ReplaySkipItem(practiceEngine, true),
                new ReplaySkipItem(practiceEngine, false)
        ));
    }

    @Override
    public Collection<PracticeItem> getItems() {
        return Collections.unmodifiableCollection(items);
    }

    @Override
    public <T extends PracticeItem> T getItem(Class<T> itemClass) {
        return items.stream()
                .filter(itemClass::isInstance)
                .map(itemClass::cast)
                .findFirst()
                .orElse(null);
    }

    @Override
    public PracticeItem getItemByItemStack(PracticeProfile profile, Player player, ItemStack itemStack) {
        if (profile == null) {
            return null;
        }

        if (!itemStack.hasItemMeta() || !itemStack.getItemMeta().hasDisplayName()) {
            return null;
        }

        return items.stream().filter(practiceItem -> {
            String name = practiceItem.getName(profile, player);
            if (name == null) {
                return false;
            }

            if (practiceItem.isHead()) {
                return itemStack.getItemMeta().getDisplayName().contains(name);
            }

            return practiceItem.getMaterial() == itemStack.getType() && practiceItem.getData() == itemStack.getDurability()
                    && itemStack.getItemMeta().getDisplayName().contains(name);
        }).findFirst().orElse(null);
    }

    @Override
    public boolean isApplicable(PracticeItem item, PracticeProfile profile) {
        if (profile.getMatch() != null) {
            return false;
        }

        if (profile.getSpectatingMatch() != null) {
            EngineMatch match = (EngineMatch) profile.getSpectatingMatch();
            if (match.getReplayProcess() != null) {
                return item.getStates().contains(ItemState.REPLAY);
            }
            return item.getStates().contains(ItemState.SPEC);
        }

        if (profile.isInParty()) {
            if (!profile.getParty().getPartyMember(profile.getUniqueId()).isLeader()
                    && item.getStates().contains(ItemState.PARTY_LEADER)) {
                return false;
            }

            return item.getStates().contains(ItemState.PARTY);
        }

        return item.getStates().contains(ItemState.NORMAL);
    }
}
