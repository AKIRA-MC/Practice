package fr.akiramc.practice.profile;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.hologram.Hologram;
import fr.akiramc.bukkit.player.BukkitPlayer;
import fr.akiramc.bukkit.scheduler.ActionRunnable;
import fr.akiramc.bukkit.scheduler.Scheduler;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.duel.DuelRequest;
import fr.akiramc.practice.duel.EngineDuelRequest;
import fr.akiramc.practice.item.ItemHandler;
import fr.akiramc.practice.item.PracticeItem;
import fr.akiramc.practice.kit.Kit;
import fr.akiramc.practice.match.Match;
import fr.akiramc.practice.party.Party;
import fr.akiramc.practice.profile.data.statistics.EloRank;
import fr.akiramc.practice.profile.queue.EngineProfileQueue;
import fr.akiramc.practice.profile.queue.ProfileQueue;
import fr.akiramc.practice.utils.Metadata;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Sound;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.util.Vector;

import java.util.*;

@Getter
@Setter
public class EnginePracticeProfile implements PracticeProfile {
    private final PracticeEngine practiceEngine;

    private final UUID uniqueId;
    private final String name;

    private Match match = null;
    private Party party = null;
    private Match spectatingMatch = null;

    private final List<EngineProfileQueue> queues = new ArrayList<>();
    private final Map<UUID, EngineDuelRequest> duelRequests = new HashMap<>();

    private Kit leaderboardKit = null;
    private Hologram leaderboardHologram = null;

    public EnginePracticeProfile(PracticeEngine practiceEngine, UUID uniqueId, String name) {
        this.practiceEngine = practiceEngine;
        this.uniqueId = uniqueId;
        this.name = name;
    }

    @Override
    public Collection<ProfileQueue> getQueues() {
        return Collections.unmodifiableCollection(queues);
    }

    @Override
    public ProfileQueue getQueue(Kit kit) {
        return queues.stream().filter(queue -> queue.getKit().equals(kit)).findFirst().orElse(null);
    }

    @Override
    public void addQueue(ProfileQueue queue) {
        this.queues.add((EngineProfileQueue) queue);
    }

    @Override
    public void removeQueue(ProfileQueue queue) {
        this.queues.remove((EngineProfileQueue) queue);
    }

    @Override
    public void clearQueues() {
        this.queues.clear();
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
        player.setGameMode(GameMode.ADVENTURE);

        ItemHandler itemHandler = practiceEngine.getItemHandler();
        for (PracticeItem item : itemHandler.getItems()) {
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

        showLeaderboard();
        player.teleport(practiceEngine.getServerHandler().getSpawnLocation());
    }

    @Override
    public boolean isInLobby() {
        return match == null && spectatingMatch == null;
    }

    @Override
    public void createUpRankAnimation(EloRank eloRank, Player player) {
        ItemStack itemStack = eloRank.getItemStack();
        if (itemStack == null) {
            return;
        }
        itemStack.setAmount(64);
        itemStack.addEnchantment(Enchantment.DURABILITY, 1);

        new Scheduler.Builder()
                .asTimerTask(3)
                .addSupplierCanceller(() -> !player.isOnline())
                .asTask(new ActionRunnable() {
                    private int i = 15;

                    @Override
                    public void run() {
                        if (i == 0) {
                            this.cancel();
                            return;
                        }

                        Item item = player.getWorld().dropItem(player.getLocation(), itemStack);
                        item.setMetadata(Metadata.NO_PICKUP, new FixedMetadataValue(practiceEngine, true));
                        Vector randomVector = new Vector((Math.random() - 0.5) / 2, 0.6, (Math.random() - 0.5) / 2);
                        item.setVelocity(randomVector);
                        item.getNearbyEntities(20, 20, 20).stream()
                                .filter(entity -> entity instanceof Player)
                                .map(entity -> (Player) entity)
                                .forEach(target -> target.playSound(player.getLocation(), Sound.FIREWORK_LAUNCH, 1, 1));
                        Bukkit.getScheduler().runTaskLater(practiceEngine, item::remove, 100);
                        i--;
                    }
                }).run();
    }

    @Override
    public void showLeaderboard() {
        Player player = this.getPlayer();
        if (player == null) {
            return;
        }

        practiceEngine.getLeaderboardHandler().showLeaderboard(this, player);
    }
}
