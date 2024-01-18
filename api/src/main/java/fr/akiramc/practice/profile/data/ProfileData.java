package fr.akiramc.practice.profile.data;

import fr.akiramc.practice.kit.Kit;
import fr.akiramc.practice.match.Match;
import fr.akiramc.practice.profile.data.settings.ProfileSettings;
import fr.akiramc.practice.profile.data.statistics.RankedStatisticData;
import org.bukkit.inventory.ItemStack;

import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;

public interface ProfileData {
    UUID getUniqueId();

    String getName();

    Collection<UUID> getPlayedMatches();

    void addPlayedMatch(UUID matchId);

    Map<Integer, ItemStack> getSavedInventory(Kit kit);

    void saveInventory(Kit kit, ItemStack[] content);

    ProfileSettings getSettings();

    int getElo(Kit kit);

    RankedStatisticData getStatistics(Kit kit);

    String getEloFormat(Kit kit);

    int getGlobalWinStreak();

    void setGlobalWinStreak(int globalWinStreak);

    int getGlobalHighestWinStreak();

    void setGlobalHighestWinStreak(int globalHighestWinStreak);

    int getHighestGlobalElo();

    void setHighestGlobalElo(int highestGlobalElo);

    long getPlayTime();

    void setPlayTime(long playTime);

    int getGlobalElo();

    int getGlobalMatches();

    int getGlobalWins();

    int getGlobalRanking();

    void setGlobalRanking(int place);

    void onWin(Match match, int eloChanges);

    void onLose(Match match, int eloChanges);

    void announceUpRank(Kit kit, int elo);
}
