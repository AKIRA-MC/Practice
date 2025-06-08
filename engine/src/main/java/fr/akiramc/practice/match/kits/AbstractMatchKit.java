package fr.akiramc.practice.match.kits;

import fr.akiramc.bukkit.event.ServerTickEvent;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.match.EngineMatchPlayer;
import fr.akiramc.practice.match.MatchPlayer;
import fr.akiramc.practice.profile.PracticeProfile;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

@Getter
public class AbstractMatchKit implements Listener {
    public static final String PREFIX = "§6§lHG";

    protected final PracticeEngine practiceEngine;

    protected final MatchKit kit;

    protected final Map<MatchPlayer, Long> latestActivation = new HashMap<>();

    public AbstractMatchKit(PracticeEngine practiceEngine, MatchKit kit) {
        this.practiceEngine = practiceEngine;
        this.kit = kit;

        Bukkit.getPluginManager().registerEvents(this, practiceEngine);
    }

    @EventHandler
    public void onTick(ServerTickEvent event) {
        Iterator<Map.Entry<MatchPlayer, Long>> iterator = latestActivation.entrySet().iterator();

        while (iterator.hasNext()) {
            Map.Entry<MatchPlayer, Long> entry = iterator.next();
            MatchPlayer matchPlayer = entry.getKey();
            long lastActivation = entry.getValue();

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

            Player player = matchPlayer.getPlayer();
            if (player != null) {
                if (secondsLeft >= 0) {
                    player.setLevel(secondsLeft);
                    player.setExp(remainingPercent);
                } else if (player.getExp() > 0 || player.getLevel() > 0) {
                    player.setExp(0);
                    player.setLevel(0);
                }
            }
        }
    }

    public int getCooldownAmount() {
        return -1;
    }

    protected boolean isCooldown(Player player) {
        return isCooldown(practiceEngine.getProfileHandler().getProfile(player));
    }

    protected boolean isCooldown(PracticeProfile profile) {
        if (getCooldownAmount() == -1) {
            return false;
        }

        EngineMatchPlayer matchPlayer = (EngineMatchPlayer) profile.getMatch().getMatchPlayer(profile.getUniqueId());
        return latestActivation.containsKey(matchPlayer) && System.currentTimeMillis() - latestActivation.get(matchPlayer) < (getCooldownAmount() * 1000L);
    }

    protected void sendCooldownMessage(Player player) {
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

    protected void sendCooldownMessage(Player player, long timeLeft) {
        PracticeProfile profile = practiceEngine.getProfileHandler().getProfile(player);
        if (profile.getMatch() == null) {
            return;
        }

        MatchPlayer matchPlayer = profile.getMatch().getMatchPlayer(profile.getUniqueId());
        if (matchPlayer != null) {
            player.sendMessage(CC.translateOrDefault(PREFIX, player, "match_kit_cooldown", "§cVous êtes encore en cooldown: §4{0}s§c.", formatTime(timeLeft)));
        }
    }

    protected void usePower(MatchPlayer matchPlayer) {
        latestActivation.put(matchPlayer, System.currentTimeMillis());
    }

    protected boolean hasKit(Player player) {
        PracticeProfile profile = practiceEngine.getProfileHandler().getProfile(player);
        return hasKit(profile);
    }

    protected boolean hasKit(PracticeProfile profile) {
        if (profile.getMatch() == null) {
            return false;
        }

        EngineMatchPlayer matchPlayer = (EngineMatchPlayer) profile.getMatch().getMatchPlayer(profile.getUniqueId());
        return matchPlayer != null && matchPlayer.getSelectedKit() == kit;
    }

    protected String formatTime(long timeLeft) {
        long seconds = timeLeft / 1000;
        long tenthsOfSecond = (timeLeft % 1000) / 100; // Just get the first digit of milliseconds

        return String.format("%d.%d", seconds, tenthsOfSecond);
    }

    public void onStart(MatchPlayer matchPlayer, Player player) {
        int slot = player.getInventory().first(Material.NETHER_STAR);
        if (slot != -1) {
            player.getInventory().setItem(slot, new ItemStack(Material.MUSHROOM_SOUP));
        }
    }
}
