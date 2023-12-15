package fr.akiramc.practice.profile.data;

import fr.akiramc.practice.kit.Kit;
import fr.akiramc.practice.match.Match;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.w3c.dom.html.HTMLAppletElement;

import java.util.*;
import java.util.function.Consumer;

@Getter
@RequiredArgsConstructor
public class EngineProfileData implements ProfileData {
    private final UUID uniqueId;
    private final String name;

    private final List<UUID> playedMatches = new ArrayList<>();
    private final Map<Kit, List<ItemData>> savedInventories = new HashMap<>();

    @Override
    public Collection<UUID> getPlayedMatches() {
        return Collections.unmodifiableCollection(playedMatches);
    }

    @Override
    public void addPlayedMatch(UUID matchId) {
        playedMatches.add(matchId);
    }

    @Override
    public void loadMatches(Set<UUID> matches, Consumer<Collection<Match>> callback) {
        // todo
    }

    @Override
    public Map<Integer, ItemStack> getSavedInventory(Kit kit) {
        Map<Integer, ItemStack> items = new HashMap<>();

        List<ItemData> itemDataList = savedInventories.get(kit);
        if (itemDataList == null) {
            return items;
        }

        for (ItemData itemData : itemDataList) {
            items.put(itemData.getSlot(), itemData.getItemStack());
        }

        return items;
    }

    @Override
    public void saveInventory(Kit kit, ItemStack[] content) {
        List<ItemData> itemDataList = new ArrayList<>();

        for (int i = 0; i < content.length; i++) {
            ItemStack itemStack = content[i];
            if (itemStack == null || itemStack.getType() == Material.AIR) {
                continue;
            }

            itemDataList.add(new ItemData(itemStack.getTypeId(), itemStack.getAmount(), i, itemStack.getDurability(), itemStack.getItemMeta().getDisplayName()));
        }

        savedInventories.put(kit, itemDataList);
    }
}
