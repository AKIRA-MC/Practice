package fr.akiramc.practice.match;

import fr.akiramc.practice.kit.Kit;
import fr.akiramc.practice.profile.PracticeProfile;
import fr.akiramc.practice.profile.queue.ProfileQueue;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

public interface MatchHandler {
    void addQueuePlayer(PracticeProfile profile, Kit kit);

    void removeQueuePlayer(PracticeProfile profile, Kit kit);

    Collection<Match> getMatches();

    ItemStack getMatchOverviewItem(Player player, Match match);

    void addMatch(Match match);

    void removeMatch(Match match);

    void loadMatch(UUID uuid, Consumer<Match> callback);

    Match getMatch(UUID uuid);

    Collection<Match> loadMatches(Collection<UUID> uuids);

    void saveMatch(Match match);

    void forceSaveMatchSync(Match match);

    Match getMatch(Location location);

    boolean isEloRecalculation();

    void setEloRecalculation(boolean eloRecalculation);

    List<PracticeProfile> getQueueingProfiles(Kit kit);

    boolean createMatch(ProfileQueue queueFA, ProfileQueue queueB);

    int getEloChanges(int winnerElo, int loserElo);
}
