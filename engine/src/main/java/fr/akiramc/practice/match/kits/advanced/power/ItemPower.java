package fr.akiramc.practice.match.kits.advanced.power;

import fr.akiramc.bukkit.event.ServerTickEvent;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.match.EngineMatchPlayer;
import fr.akiramc.practice.match.MatchPlayer;
import fr.akiramc.practice.match.kits.advanced.AdvancedMatchKit;
import fr.akiramc.practice.profile.PracticeProfile;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;

import java.util.*;


public abstract class ItemPower implements Listener {
    public static final String PREFIX = "§c§lAS";

    protected final PracticeEngine practiceEngine;
    protected final AdvancedMatchKit kit;

    protected final Map<MatchPlayer, Long> latestActivation = new HashMap<>();
    protected final Map<MatchPlayer, Integer> usesCount = new HashMap<>();

    public ItemPower(PracticeEngine practiceEngine, AdvancedMatchKit kit) {
        this.practiceEngine = practiceEngine;
        this.kit = kit;

        Bukkit.getPluginManager().registerEvents(this, practiceEngine);
    }

    @EventHandler
    public final void onItemPowerTick(ServerTickEvent event) {
        if (getCooldownAmount() == -1) {
            return;
        }

        Iterator<Map.Entry<MatchPlayer, Long>> iterator = latestActivation.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<MatchPlayer, Long> entry = iterator.next();
            MatchPlayer matchPlayer = entry.getKey();
            long lastActivation = entry.getValue();

            Player player = matchPlayer.getPlayer();
            if (player == null) {
                iterator.remove();
                continue;
            }

            if (!isSimilar(player.getItemInHand())) {
                continue;
            }

            if (matchPlayer.getMatch().isFinished()) {
                iterator.remove();
                continue;
            }

            long timeLeft = (lastActivation + (getCooldownAmount() * 1000L)) - System.currentTimeMillis();
            if (timeLeft < -1_000) {
                iterator.remove();
                continue;
            }

            int secondsLeft = Math.toIntExact(timeLeft / 1000);
            float remainingPercent = timeLeft / (getCooldownAmount() * 1000F);

            if (secondsLeft >= 0) {
                player.setLevel(secondsLeft);
                player.setExp(remainingPercent);
            } else if (player.getExp() > 0 || player.getLevel() > 0) {
                player.setExp(0);
                player.setLevel(0);
            }
        }
    }

    public final boolean isSimilar(ItemStack itemInHand) {
        return itemInHand != null && itemInHand.hasItemMeta() && itemInHand.getItemMeta().hasDisplayName() &&
                itemInHand.getItemMeta().getDisplayName().equals(getFormattedName()) &&
                itemInHand.getType() == getMaterial();
    }

    public final ItemStack getItemStack() {
        return new ItemBuilder(getMaterial()).setName(getFormattedName()).toItemStack();
    }

    protected final String getFormattedName() {
        return "§8» " + getColor() + "§l" + getName() + " §8«";
    }

    protected final boolean hasKit(Player player) {
        return kit.hasKit(player);
    }

    protected final boolean hasKit(PracticeProfile profile) {
        return kit.hasKit(profile);
    }

    protected final String formatTime(long timeLeft) {
        return kit.formatTime(timeLeft);
    }

    public Material getMaterial() {
        return Material.NETHER_STAR;
    }

    public int getCooldownAmount() {
        return -1;
    }

    public int getMaxUses() {
        return -1; // Default to unlimited uses
    }

    protected final boolean isCooldown(Player player) {
        return isCooldown(practiceEngine.getProfileHandler().getProfile(player));
    }

    protected final boolean isCooldown(PracticeProfile profile) {
        if (getCooldownAmount() == -1) {
            return false;
        }

        EngineMatchPlayer matchPlayer = (EngineMatchPlayer) profile.getMatch().getMatchPlayer(profile.getUniqueId());
        return latestActivation.containsKey(matchPlayer) && System.currentTimeMillis() - latestActivation.get(matchPlayer) < (getCooldownAmount() * 1000L);
    }

    protected final void sendCooldownMessage(Player player) {
        PracticeProfile profile = practiceEngine.getProfileHandler().getProfile(player);
        if (profile.getMatch() == null) {
            return;
        }

        MatchPlayer matchPlayer = profile.getMatch().getMatchPlayer(profile.getUniqueId());
        if (matchPlayer != null) {
            long timeLeft = (latestActivation.get(matchPlayer) + (getCooldownAmount() * 1000L)) - System.currentTimeMillis();
            player.sendMessage(CC.translateOrDefault(PREFIX, player, "match_kit_cooldown", "§cVous êtes encore en cooldown: §4{0}s§c.", formatTime(timeLeft)));
        }
    }

    protected final void sendCooldownMessage(Player player, long timeLeft) {
        PracticeProfile profile = practiceEngine.getProfileHandler().getProfile(player);
        if (profile.getMatch() == null) {
            return;
        }

        MatchPlayer matchPlayer = profile.getMatch().getMatchPlayer(profile.getUniqueId());
        if (matchPlayer != null) {
            player.sendMessage(CC.translateOrDefault(PREFIX, player, "match_kit_cooldown", "§cVous êtes encore en cooldown: §4{0}s§c.", formatTime(timeLeft)));
        }
    }

    public final void usePower(EngineMatchPlayer matchPlayer, Player player) {
        if (getCooldownAmount() != -1) {
            if (isCooldown(matchPlayer.getPlayer())) {
                sendCooldownMessage(matchPlayer.getPlayer());
                return;
            }
        }

        if (getMaxUses() != -1 && usesCount.getOrDefault(matchPlayer, 0) >= getMaxUses()) {
            player.sendMessage(CC.translate(PREFIX, player, "match_kit_max_uses"));
            return;
        }

        if (onEnable(matchPlayer, player)) {
            if (getCooldownAmount() != -1) {
                latestActivation.put(matchPlayer, System.currentTimeMillis());
            }
            if (getMaxUses() != -1) {
                usesCount.put(matchPlayer, usesCount.getOrDefault(matchPlayer, 0) + 1);
            }
        }
    }

    public abstract String getName();

    public abstract ChatColor getColor();

    public abstract boolean onEnable(EngineMatchPlayer matchPlayer, Player player);
}
