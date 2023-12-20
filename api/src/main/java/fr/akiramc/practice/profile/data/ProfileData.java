package fr.akiramc.practice.profile.data;

import fr.akiramc.practice.kit.Kit;
import fr.akiramc.practice.match.Match;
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

    void loadMatches(Set<UUID> matches, Consumer<Collection<Match>> callback);

    Map<Integer, ItemStack> getSavedInventory(Kit kit);

    void saveInventory(Kit kit, ItemStack[] content);
}
