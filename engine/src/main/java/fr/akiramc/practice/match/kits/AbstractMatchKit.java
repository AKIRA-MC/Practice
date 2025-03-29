package fr.akiramc.practice.match.kits;

import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.match.EngineMatchPlayer;
import fr.akiramc.practice.match.MatchPlayer;
import fr.akiramc.practice.profile.PracticeProfile;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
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
            player.sendMessage(CC.prefix("§cVous êtes encore en cooldown: §4" + formatTime(timeLeft) + "s§c.", PREFIX));
        }
    }

    protected void sendCooldownMessage(Player player, long timeLeft) {
        PracticeProfile profile = practiceEngine.getProfileHandler().getProfile(player);
        if (profile.getMatch() == null) {
            return;
        }

        MatchPlayer matchPlayer = profile.getMatch().getMatchPlayer(profile.getUniqueId());
        if (matchPlayer != null) {
            player.sendMessage(CC.prefix("§cVous êtes encore en cooldown: §4" + formatTime(timeLeft) + "s§c.", PREFIX));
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

    private String formatTime(long timeLeft) {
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
