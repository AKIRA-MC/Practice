package fr.akiramc.practice.profile.data;

import fr.akiramc.practice.kit.Kit;
import fr.akiramc.practice.match.Match;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.inventory.ItemStack;

import java.util.*;
import java.util.function.Consumer;

@Getter
@RequiredArgsConstructor
public class EngineProfileData implements ProfileData {
    private final UUID uniqueId;
    private final String name;

    private final List<UUID> playedMatches = new ArrayList<>();
    private final Map<Kit, ItemStack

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
    public ItemStack[] getSavedInventory(Kit kit) {
        return new ItemStack[0];
    }
}
