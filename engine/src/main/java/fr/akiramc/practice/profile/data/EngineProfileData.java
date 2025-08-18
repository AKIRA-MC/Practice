package fr.akiramc.practice.profile.data;

import com.hazelcast.nio.ObjectDataInput;
import com.hazelcast.nio.ObjectDataOutput;
import com.hazelcast.nio.serialization.DataSerializable;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.kit.Kit;
import fr.akiramc.practice.match.EngineMatch;
import fr.akiramc.practice.match.Match;
import fr.akiramc.practice.profile.PracticeProfile;
import fr.akiramc.practice.profile.cosmetics.BlockTrail;
import fr.akiramc.practice.profile.cosmetics.KillEffect;
import fr.akiramc.practice.profile.cosmetics.Pet;
import fr.akiramc.practice.profile.data.settings.EngineProfileSettings;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.practice.EloRank;
import fr.akiramc.shared.profile.practice.PracticeStatisticData;
import fr.akiramc.shared.profile.practice.WrapperProfileData;
import fr.akiramc.shared.profile.practice.statistics.WrapperPracticeStatisticData;
import fr.akiramc.shared.util.ObjectDataHelper;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.io.IOException;
import java.util.*;

@Getter
@Setter
public class EngineProfileData extends WrapperProfileData implements ProfileData, DataSerializable {
    private transient final PracticeEngine practiceEngine;

    private final EngineProfileSettings settings = new EngineProfileSettings();

    private final Map<String, List<ItemData>> savedInventories = new HashMap<>();

    private boolean statsReset = false;
    private boolean cancelStatsReset = false;

    private final List<Long> statsResets = new ArrayList<>();

    private int statsResetTokens = 0;

    private final List<KillEffect> unlockedKillEffects = new ArrayList<>();
    private KillEffect killEffect = null;

    private final List<Pet> unlockedPets = new ArrayList<>();
    private Pet pet = null;

    private final List<BlockTrail> unlockedBlockTrails = new ArrayList<>();
    private BlockTrail blockTrail = null;

    // hazelcast deserialization, do not remove / do not use (unless if the readData method is called with
    // proper data)
    public EngineProfileData() {
        this.practiceEngine = PracticeEngine.getInstance();
    }

    public EngineProfileData(PracticeEngine practiceEngine, UUID uniqueId, String name) {
        this.practiceEngine = practiceEngine;
        this.uniqueId = uniqueId;
        this.name = name;
    }

    @Override
    public String getDisplayName() {
        Profile profile = API.getProfileHandler().getProfile(uniqueId);
        if (profile == null) {
            return name;
        }

        return profile.getDisguise().isDisguised() ? profile.getDisguise().getName() : name;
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
    public PracticeStatisticData getStatistics(Kit kit) {
        if (!this.rankedStatistics.containsKey(kit.getName())) {
            this.rankedStatistics.put(kit.getName(), new WrapperPracticeStatisticData());
        }
        return this.rankedStatistics.get(kit.getName());
    }

    @Override
    public String getEloFormat(Kit kit) {
        int elo = this.getElo(kit);
        EloRank eloRank = EloRank.getRank(elo);

        return eloRank == null ? "Unranked" : eloRank.getColor().toString() + elo;
    }

    @Override
    public int getGlobalElo() {
        int elo = 0;
        int size = 0;

        for (Kit kit : practiceEngine.getSeasonHandler().getCurrentSeasonKits()) {
            if (!kit.isRanked()) {
                continue;
            }

            PracticeStatisticData data = this.getStatistics(kit);
            elo += data.getElo();
            size++;
        }
        return (size == 0) ? 1400 : elo / size;
    }

    @Override
    public int getHighestGlobalElo() {
        int elo = 0;
        int size = 0;

        for (Kit kit : practiceEngine.getSeasonHandler().getCurrentSeasonKits()) {
            if (!kit.isRanked()) {
                continue;
            }

            PracticeStatisticData data = this.getStatistics(kit);
            elo += data.getHighestElo();
            size++;
        }
        return (size == 0) ? 1400 : elo / size;
    }

    @Override
    public int getGlobalMatches() {
        int matches = 0;

        for (Kit kit : practiceEngine.getSeasonHandler().getCurrentSeasonKits()) {
            PracticeStatisticData data = this.getStatistics(kit);
            matches += data.getMatches();
        }
        return matches;
    }

    @Override
    public int getGlobalWins() {
        int wins = 0;

        for (Kit kit : practiceEngine.getSeasonHandler().getCurrentSeasonKits()) {
            PracticeStatisticData data = this.getStatistics(kit);
            wins += data.getWins();
        }
        return wins;
    }

    @Override
    public void onWin(Match match, int eloChanges) {
        Kit kit = match.getKit();
        if (((EngineMatch) match).isRandomKit()) {
            kit = practiceEngine.getKitHandler().getKit("Random");
        }

        int oldElo = this.getElo(kit);

        PracticeStatisticData stats = this.getStatistics(kit);
        if (stats.isDownRankMatch()) {
            stats.setDownRankMatch(false);
            stats.setElo(stats.getElo() + eloChanges);
        } else if (stats.isUpRankMatch()) {
            this.announceUpRank(kit, stats.getElo(), stats.getElo() >= stats.getHighestElo());

            stats.setUpRankMatch(false);
            stats.setElo(stats.getElo() + eloChanges + stats.getUpRankElo());
            stats.setUpRankElo(0);
        } else {
            int newElo = stats.getElo() + eloChanges;
            EloRank oldRank = EloRank.getRank(oldElo);
            EloRank newRank = EloRank.getRank(newElo);

            if (oldRank != newRank) {
                stats.setElo(oldRank.getMaxElo());
                stats.setUpRankMatch(true);
                stats.setUpRankElo(newElo - oldRank.getMaxElo());
            } else {
                stats.setElo(newElo);
            }
        }
        if (stats.getElo() > stats.getHighestElo()) {
            stats.setHighestElo(stats.getElo());
        }
        stats.setWinStreak(stats.getWinStreak() + 1);
        if (stats.getWinStreak() > stats.getHighestWinStreak()) {
            stats.setHighestWinStreak(stats.getWinStreak());
        }
        stats.setMatches(stats.getMatches() + 1);
        stats.setWins(stats.getWins() + 1);

        this.globalWinStreak++;
        if (this.globalWinStreak > this.globalHighestWinStreak) {
            this.globalHighestWinStreak = this.globalWinStreak;
        }
    }

    @Override
    public void onLose(Match match, int eloChanges) {
        Kit kit = match.getKit();
        if (((EngineMatch) match).isRandomKit()) {
            kit = practiceEngine.getKitHandler().getKit("Random");
        }

        int oldElo = this.getElo(kit);

        PracticeStatisticData stats = this.getStatistics(kit);
        if (stats.isUpRankMatch()) {
            stats.setUpRankMatch(false);
            stats.setElo(stats.getElo() - eloChanges);
            stats.setUpRankElo(0);
        } else if (stats.isDownRankMatch()) {
            stats.setDownRankMatch(false);
            stats.setElo(stats.getElo() - eloChanges - stats.getDownRankElo());
            stats.setDownRankElo(0);

            Player player = Bukkit.getPlayer(this.uniqueId);
            if (player != null) {
                EloRank eloRank = EloRank.getRank(stats.getElo());
                player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "profile_data_downrank", "§fVous avez downrank en §6{0} §favec le kit §6{1}§f.", eloRank.getFullName(), kit.getName()));
            }
        } else {
            int newElo = stats.getElo() - eloChanges;
            EloRank oldRank = EloRank.getRank(oldElo);
            EloRank newRank = EloRank.getRank(newElo);

            if (oldRank != newRank) {
                stats.setElo(oldRank.getMinElo());
                stats.setDownRankMatch(true);
                stats.setDownRankElo(oldRank.getMinElo() - newElo);
            } else {
                stats.setElo(newElo);
            }
        }

        stats.setWinStreak(0);
        stats.setMatches(stats.getMatches() + 1);
        this.globalWinStreak = 0;
    }

    @Override
    public void announceUpRank(Kit kit, int elo, boolean highest) {
        if (highest) {
            API.getProfileHandler().loadProfile(this.uniqueId, profile -> {
                Player player = Bukkit.getPlayer(this.uniqueId);
                if (player == null) {
                    return;
                }

                PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player);

                EloRank eloRank = EloRank.getRank(elo + 100);
                for (Player otherPlayer : Bukkit.getOnlinePlayers()) {
                    otherPlayer.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, otherPlayer, "profile_data_uprank_broadcast", "{0} §fa atteint le rang {1} §favec le kit §6{2}§f.", practiceProfile.getNameColor() + this.getDisplayName(), eloRank.getFullName(), kit.getName()));
                }
            });
        }

        Player player = Bukkit.getPlayer(this.uniqueId);
        if (player == null) {
            return;
        }

        EloRank eloRank = EloRank.getRank(elo + 100);
        player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "profile_data_uprank", "§fVous avez atteint le rang {0} §favec le kit §6{1}§f.", eloRank.getFullName(), kit.getName()));
    }

    @Override
    public int getRanking(Kit kit) {
        return practiceEngine.getProfileHandler().getEloRankings().get(kit).getRanking(this.uniqueId);
    }

    @Override
    public void resetStats() {
        globalWinStreak = 0;
        globalHighestWinStreak = 0;

        for (WrapperPracticeStatisticData stats : this.rankedStatistics.values()) {
            stats.setElo(1400);
            stats.setHighestElo(1400);
            stats.setMatches(0);
            stats.setWins(0);
            stats.setWinStreak(0);
            stats.setHighestWinStreak(0);

            stats.setDownRankMatch(false);
            stats.setUpRankMatch(false);
            stats.setDownRankElo(0);
            stats.setUpRankElo(0);
        }
    }

    @Override
    public String getPlayTimeFormatted() {
        return formatTime(playTime);
    }

    public static String formatTime(long timeInMillis) {
        final long SECOND = 1000;
        final long MINUTE = 60 * SECOND;
        final long HOUR = 60 * MINUTE;
        final long DAY = 24 * HOUR;

        long days = timeInMillis / DAY;
        long remainder = timeInMillis % DAY;
        long hours = remainder / HOUR;
        remainder = remainder % HOUR;
        long minutes = remainder / MINUTE;
        remainder = remainder % MINUTE;
        long seconds = remainder / SECOND;

        if (days > 0) {
            return String.format("%dd %dh", days, hours);
        } else if (hours > 0) {
            return String.format("%dh %dm", hours, minutes);
        } else if (minutes > 0) {
            return String.format("%dm %ds", minutes, seconds);
        } else {
            return String.format("%ds", seconds);
        }
    }


    @Override
    public int getGlobalRanking() {
        return practiceEngine.getProfileHandler().getGlobalRanking().getRanking(this.uniqueId);
    }

    @Override
    public void writeData(ObjectDataOutput output) throws IOException {
        super.writeData(output);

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

        output.writeBoolean(statsReset);
        output.writeBoolean(cancelStatsReset);

        output.writeInt(statsResets.size());
        for (Long statsReset : statsResets) {
            output.writeLong(statsReset);
        }

        output.writeInt(statsResetTokens);

        output.writeInt(unlockedKillEffects.size());
        for (KillEffect killEffect : unlockedKillEffects) {
            output.writeInt(killEffect.ordinal());
        }

        if (killEffect != null) {
            output.writeInt(killEffect.ordinal());
        } else {
            output.writeInt(-1); // Indicate no kill effect selected
        }

        unlockedPets.removeIf(Objects::isNull);
        output.writeInt(unlockedPets.size());
        for (Pet pet : unlockedPets) {
            output.writeInt(pet.ordinal());
        }

        if (pet != null) {
            output.writeInt(pet.ordinal());
        } else {
            output.writeInt(-1); // Indicate no pet selected
        }

        unlockedBlockTrails.removeIf(Objects::isNull);
        output.writeInt(unlockedBlockTrails.size());
        for (BlockTrail blockTrail : unlockedBlockTrails) {
            output.writeInt(blockTrail.ordinal());
        }

        if (blockTrail != null) {
            output.writeInt(blockTrail.ordinal());
        } else {
            output.writeInt(-1); // Indicate no block trail selected
        }
    }

    @Override
    public void readData(ObjectDataInput input) throws IOException {
        super.readData(input);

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

        statsReset = input.readBoolean();
        cancelStatsReset = input.readBoolean();

        int statsResetsSize = input.readInt();
        for (int i = 0; i < statsResetsSize; i++) {
            statsResets.add(input.readLong());
        }

        statsResetTokens = input.readInt();

        int unlockedKillEffectsSize = input.readInt();
        for (int i = 0; i < unlockedKillEffectsSize; i++) {
            int ordinal = input.readInt();
            KillEffect killEffect = KillEffect.values()[ordinal];
            unlockedKillEffects.add(killEffect);
        }

        int selectedKillEffectOrdinal = input.readInt();
        if (selectedKillEffectOrdinal >= 0 && selectedKillEffectOrdinal < KillEffect.values().length) {
            killEffect = KillEffect.values()[selectedKillEffectOrdinal];
        } else {
            killEffect = null;
        }

        int unlockedPetsSize = input.readInt();
        for (int i = 0; i < unlockedPetsSize; i++) {
            int ordinal = input.readInt();
            Pet pet = Pet.values()[ordinal];
            unlockedPets.add(pet);
        }

        int selectedPetOrdinal = input.readInt();
        if (selectedPetOrdinal >= 0 && selectedPetOrdinal < Pet.values().length) {
            pet = Pet.values()[selectedPetOrdinal];
        } else {
            pet = null;
        }

        int unlockedBlockTrailsSize = input.readInt();
        for (int i = 0; i < unlockedBlockTrailsSize; i++) {
            int ordinal = input.readInt();
            BlockTrail blockTrail = BlockTrail.values()[ordinal];
            unlockedBlockTrails.add(blockTrail);
        }

        int selectedBlockTrailOrdinal = input.readInt();
        if (selectedBlockTrailOrdinal >= 0 && selectedBlockTrailOrdinal < BlockTrail.values().length) {
            blockTrail = BlockTrail.values()[selectedBlockTrailOrdinal];
        } else {
            blockTrail = null;
        }
    }
}
