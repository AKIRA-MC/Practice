package fr.akiramc.practice.profile.data;

import com.google.gson.annotations.SerializedName;
import com.hazelcast.nio.ObjectDataInput;
import com.hazelcast.nio.ObjectDataOutput;
import com.hazelcast.nio.serialization.DataSerializable;
import fr.akiramc.practice.kit.EngineKit;
import fr.akiramc.practice.kit.Kit;
import fr.akiramc.practice.match.Match;
import fr.akiramc.practice.profile.data.settings.EngineProfileSettings;
import fr.akiramc.practice.profile.data.statistics.EngineRankedStatisticData;
import fr.akiramc.practice.profile.data.statistics.RankedStatisticData;
import fr.akiramc.shared.util.ObjectDataHelper;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.io.IOException;
import java.util.*;
import java.util.function.Consumer;

@Getter
@NoArgsConstructor
public class EngineProfileData implements ProfileData, DataSerializable {
    @SerializedName("_id")
    private UUID uniqueId;
    private String name;

    private final EngineProfileSettings settings = new EngineProfileSettings();

    private final List<UUID> playedMatches = new ArrayList<>();
    private final Map<String, List<ItemData>> savedInventories = new HashMap<>();
    private final Map<EngineKit, EngineRankedStatisticData> rankedStatistics = new HashMap<>();

    public EngineProfileData(UUID uniqueId, String name) {
        this.uniqueId = uniqueId;
        this.name = name;
    }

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

        List<ItemData> itemDataList = savedInventories.get(kit.getName());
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

            itemDataList.add(new ItemData(itemStack.getTypeId(), itemStack.getAmount(), i,
                    itemStack.getDurability(), itemStack.getItemMeta().getDisplayName()));
        }

        savedInventories.put(kit.getName(), itemDataList);
    }

    @Override
    public int getElo(Kit kit) {
        return this.getStatistics(kit).getElo();
    }

    @Override
    public RankedStatisticData getStatistics(Kit kit) {
        return rankedStatistics.getOrDefault((EngineKit) kit, new EngineRankedStatisticData());
    }

    @Override
    public void writeData(ObjectDataOutput output) throws IOException {
        output.writeLong(uniqueId.getMostSignificantBits());
        output.writeLong(uniqueId.getLeastSignificantBits());

        ObjectDataHelper.writeString(output, name);

        output.writeInt(playedMatches.size());
        for (UUID playedMatch : playedMatches) {
            output.writeLong(playedMatch.getMostSignificantBits());
            output.writeLong(playedMatch.getLeastSignificantBits());
        }

        output.writeInt(savedInventories.size());
        for (Map.Entry<String, List<ItemData>> entry : savedInventories.entrySet()) {
            String name = entry.getKey();
            List<ItemData> itemData = entry.getValue();

            ObjectDataHelper.writeString(output, name);

            output.writeInt(itemData.size());
            for (ItemData data : itemData) {
                data.writeData(output);
            }
        }

        settings.writeData(output);
    }

    @Override
    public void readData(ObjectDataInput input) throws IOException {
        this.uniqueId = new UUID(input.readLong(), input.readLong());
        this.name = ObjectDataHelper.readString(input);

        int playedMatchesSize = input.readInt();
        for (int i = 0; i < playedMatchesSize; i++) {
            playedMatches.add(new UUID(input.readLong(), input.readLong()));
        }

        int savedInventoriesSize = input.readInt();
        for (int i = 0; i < savedInventoriesSize; i++) {
            String name = ObjectDataHelper.readString(input);

            int itemDataSize = input.readInt();
            List<ItemData> itemDataList = new ArrayList<>();
            for (int j = 0; j < itemDataSize; j++) {
                ItemData itemData = new ItemData();
                itemData.readData(input);

                itemDataList.add(itemData);
            }

            savedInventories.put(name, itemDataList);
        }

        settings.readData(input);
    }
}
