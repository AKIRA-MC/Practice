package fr.akiramc.practice.profile;

import com.google.common.collect.Sets;
import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.hologram.Hologram;
import fr.akiramc.bukkit.player.BukkitPlayer;
import fr.akiramc.bukkit.scheduler.ActionRunnable;
import fr.akiramc.bukkit.scheduler.Scheduler;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.duel.DuelRequest;
import fr.akiramc.practice.duel.EngineDuelRequest;
import fr.akiramc.practice.item.ItemHandler;
import fr.akiramc.practice.item.PracticeItem;
import fr.akiramc.practice.kit.Kit;
import fr.akiramc.practice.match.Match;
import fr.akiramc.practice.party.Party;
import fr.akiramc.practice.profile.cosmetics.Pet;
import fr.akiramc.practice.profile.data.ProfileData;
import fr.akiramc.practice.profile.menu.cosmetics.CosmeticType;
import fr.akiramc.practice.profile.queue.EngineProfileQueue;
import fr.akiramc.practice.profile.queue.ProfileQueue;
import fr.akiramc.practice.server.damager.LobbyDamager;
import fr.akiramc.practice.utils.Metadata;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.practice.EloRank;
import fr.akiramc.shared.util.chat.SharedColor;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.*;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.FireworkMeta;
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

    private List<Kit> lastQueueKits = new ArrayList<>();
    private UUID lastDuelUniqueId = null;
    private Kit lastDuelKit = null;

    private final Set<Long> recentClicks = Sets.newConcurrentHashSet();
    private long lastBlockPlace = System.currentTimeMillis();
    private boolean cancelClicksPerSecond = false;

    private ItemStack[] latestArmor = new ItemStack[4];
    private ItemStack latestItem = new ItemStack(Material.AIR);

    private SharedColor nameColor = SharedColor.GRAY;
    private long suffocatingTicks = 0;
    private long lastSuffocatingTime = 0;
    private long lastFlightEnabled = 0L;
    private EnginePracticeProfile followingPlayer = null;

    private boolean fakingDeath = false;

    private UUID latestDefeatedPlayer = null;

    private Pet spawnedPet = null;
    private LivingEntity spawnedEntity = null;

    private CosmeticType selectedCosmeticType = CosmeticType.KILL_EFFECTS;

    private Location previousLocationDamager = null;
    private LobbyDamager lobbyDamager = null;

    public EnginePracticeProfile(PracticeEngine practiceEngine, UUID uniqueId, String name) {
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
    public Collection<ProfileQueue> getQueues() {
        return Collections.unmodifiableCollection(queues);
    }

    @Override
    public ProfileQueue getQueue(Kit kit) {
        return queues.stream().filter(queue -> queue.getKit().equals(kit)).findFirst().orElse(null);
    }

    @Override
    public void addQueue(ProfileQueue queue) {
        practiceEngine.getMatchHandler().addQueuePlayer(this, queue.getKit());
        this.queues.add((EngineProfileQueue) queue);
    }

    @Override
    public void removeQueue(ProfileQueue queue) {
        practiceEngine.getMatchHandler().removeQueuePlayer(this, queue.getKit());
        this.queues.remove((EngineProfileQueue) queue);
    }

    @Override
    public void clearQueues() {
        new ArrayList<>(queues).forEach(this::removeQueue);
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
        player.setGameMode(GameMode.SURVIVAL);

        if (isInLobby() && lobbyDamager != null) {
            for (int i = 0; i < 36; i++) {
                player.getInventory().setItem(i, new ItemStack(Material.MUSHROOM_SOUP));
            }
            player.getInventory().setItem(0, new ItemStack(Material.STONE_SWORD));
            player.getInventory().setItem(13, new ItemStack(Material.BOWL, 64));
            player.getInventory().setItem(14, new ItemStack(Material.BROWN_MUSHROOM, 64));
            player.getInventory().setItem(15, new ItemStack(Material.RED_MUSHROOM, 64));
        } else {
            ItemHandler itemHandler = practiceEngine.getItemHandler();
            for (PracticeItem item : itemHandler.getItems()) {
                if (itemHandler.isApplicable(item, this)) {
                    ItemStack itemStack = item.getItemStack(this, player);
                    if (itemStack != null) {
                        player.getInventory().setItem(item.getSlot(this, player), item.getItemStack(this, player));
                    }
                }
            }
        }

        if (spectatingMatch != null) {
            player.setAllowFlight(true);
            player.setFlying(true);
        } else {
            player.setAllowFlight(false);
            player.setFlying(false);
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
        if (!hasDuelRequest(uuid)) {
            return null;
        }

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
    public void setMatch(Match match) {
        this.match = match;

        latestArmor = new ItemStack[4];
        latestItem = new ItemStack(Material.AIR);
    }

    @Override
    public void teleportToSpawn() {
        Player player = this.getPlayer();
        if (player == null) {
            return;
        }

        showLeaderboard();
        player.teleport(practiceEngine.getServerHandler().getSpawnLocation());
        ((CraftPlayer) player).getHandle().getDataWatcher().watch(9, (byte) 0);

        if (hasLite(player)) {
            player.setAllowFlight(true);
        }
    }

    @Override
    public boolean isInLobby() {
        return match == null && spectatingMatch == null;
    }

    @Override
    public void createUpRankAnimation(EloRank eloRank, Player player) {
        new Scheduler.Builder().asTimerTask(1).addSupplierCanceller(() -> !player.isOnline()).asTask(new ActionRunnable() {
            private int i = 15 * 9;

            @Override
            public void run() {
                if (i == 0) {
                    this.cancel();
                    return;
                }

                if (i % 6 == 0) {
                    spawnFireworks(player.getEyeLocation());
                }

                ItemStack itemStack = switch (eloRank) {
                    case GOLD -> new ItemStack(Material.GOLD_INGOT);
                    case PLATINIUM -> new ItemStack(Material.IRON_INGOT);
                    case EMERALD -> new ItemStack(Material.EMERALD);
                    case SAPPHIRE -> new ItemStack(Material.INK_SACK, 1, (short) 4);
                    case DIAMOND -> new ItemStack(Material.DIAMOND);
                    case MASTER -> new ItemStack(Material.GOLDEN_APPLE);
                    case GRANDMASTER -> new ItemStack(Material.INK_SACK, 1, (short) 1);
                    case CHALLENGER -> new ItemStack(Material.NETHER_STAR);
                    default -> new ItemStack(Material.AIR);
                };
                Item item = player.getWorld().dropItemNaturally(player.getEyeLocation(), new ItemBuilder(new ItemStack(itemStack))
                        .setAmount(64).addEnchant(Enchantment.DURABILITY, 1).toItemStack());
                item.setMetadata(Metadata.NO_PICKUP, new FixedMetadataValue(practiceEngine, true));
                Vector randomVector = new Vector((Math.random() - 0.5) / 2, 0.6, (Math.random() - 0.5) / 2);
                item.setVelocity(randomVector);
                Bukkit.getScheduler().runTaskLater(practiceEngine, item::remove, 40);
                i--;
            }

            public void spawnFireworks(Location location) {
                Firework fw = (Firework) location.getWorld().spawnEntity(location, EntityType.FIREWORK);
                FireworkMeta fwm = fw.getFireworkMeta();

                fwm.setPower(1);
                fwm.addEffect(FireworkEffect.builder().withColor(Color.RED).flicker(true).build());

                fw.setFireworkMeta(fwm);
                fw.detonate();

                Firework fw2 = (Firework) location.getWorld().spawnEntity(location, EntityType.FIREWORK);
                fw2.setFireworkMeta(fwm);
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

    @Override
    public List<Location> getClientSideBlocks() {
        BukkitPlayer bukkitPlayer = BukkitAPI.getPlayerHandler().getPlayer(this.uniqueId);
        if (bukkitPlayer == null) {
            return Collections.emptyList();
        }

        return bukkitPlayer.getClientSideBlocks();
    }

    @Override
    public void refreshLobbyVisibility() {
        Player player = this.getPlayer();
        if (player == null) {
            return;
        }

        ProfileData profileData = practiceEngine.getProfileHandler().getProfileData(player.getUniqueId());
        if (profileData == null) {
            return;
        }

        if (!profileData.getSettings().isLobbyVisibility()) {
            for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
                player.hidePlayer(onlinePlayer);
            }
        }
    }

    @Override
    public int getClicksPerSecond() {
        return recentClicks.size();
    }

    @Override
    public int getPing() {
        Player player = this.getPlayer();
        if (player == null) {
            return 0;
        }

        return ((CraftPlayer) player).getHandle().ping;
    }

    @Override
    public boolean hasPrime(Player player) {
        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
        return profile.getRanks().hasPermission(7);
    }

    @Override
    public boolean hasLite(Player player) {
        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
        return profile.getRanks().hasPermission(2);
    }
}
