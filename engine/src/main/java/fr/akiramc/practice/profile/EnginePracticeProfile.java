package fr.akiramc.practice.profile;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.player.BukkitPlayer;
import fr.akiramc.practice.Practice;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.duel.DuelRequest;
import fr.akiramc.practice.duel.EngineDuelRequest;
import fr.akiramc.practice.item.Item;
import fr.akiramc.practice.item.ItemHandler;
import fr.akiramc.practice.match.Match;
import fr.akiramc.practice.party.Party;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Getter
@Setter
public class EnginePracticeProfile implements PracticeProfile {
    private final PracticeEngine practiceEngine;

    private final UUID uniqueId;
    private final String name;

    private Match match = null;
    private Party party = null;
    private Match spectatingMatch = null;

    private Map<UUID, EngineDuelRequest> duelRequests = new HashMap<>();

    public EnginePracticeProfile(PracticeEngine practiceEngine, UUID uniqueId, String name) {
        this.practiceEngine = practiceEngine;
        this.uniqueId = uniqueId;
        this.name = name;
    }

    @Override
    public Player getPlayer() {
        return Bukkit.getPlayer(uniqueId);
    }

    @Override
    public BukkitPlayer getBukkitPlayer() {
        Player player = this.getPlayer();

        return player == null ? null : BukkitAPI.getPlayerHandler().getPlayer(player);
    }

    @Override
    public void refreshInventory() {
        Player player = this.getPlayer();
        BukkitPlayer bukkitPlayer = this.getBukkitPlayer();

        if (player == null || bukkitPlayer == null) {
            return;
        }

        bukkitPlayer.clearInventory();

        ItemHandler itemHandler = practiceEngine.getItemHandler();
        for (Item item : itemHandler.getItems()) {
            if (itemHandler.isApplicable(item, this)) {
                player.getInventory().setItem(item.getSlot(this, player), item.getItemStack());
            }
        }
    }

    @Override
    public boolean isPlaying() {
        return match != null;
    }

    @Override
    public boolean isInParty() {
        return party != null;
    }

    @Override
    public boolean hasDuelRequest(UUID uuid) {
        DuelRequest duelRequest = duelRequests.get(uuid);
        if (duelRequest == null) {
            return false;
        } else if (!duelRequest.isValid()) {
            duelRequests.remove(uuid);
            return false;
        }
        return true;
    }

    @Override
    public EngineDuelRequest getDuelRequest(UUID uuid) {
        return duelRequests.get(uuid);
    }

    @Override
    public void removeDuelRequest(UUID uuid) {
        duelRequests.remove(uuid);
    }

    @Override
    public void addDuelRequest(DuelRequest request) {
        duelRequests.put(request.getSenderId(), (EngineDuelRequest) request);
    }

    @Override
    public boolean isSpectating() {
        return spectatingMatch != null;
    }

    @Override
    public void teleportToSpawn() {
        Player player = this.getPlayer();
        if (player == null) {
            return;
        }

        player.teleport(practiceEngine.getServerHandler().getSpawnLocation());
    }

    @Override
    public boolean isInLobby() {
        return match == null && spectatingMatch == null;
    }
}
