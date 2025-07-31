package fr.akiramc.practice.match.kits;

import fr.akiramc.bukkit.event.ServerTickEvent;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.nms.util.BoundingBox;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.match.EngineMatch;
import fr.akiramc.practice.match.EngineMatchPlayer;
import fr.akiramc.practice.match.Match;
import fr.akiramc.practice.match.MatchPlayer;
import fr.akiramc.practice.profile.PracticeProfile;
import lombok.Getter;
import net.minecraft.server.v1_8_R3.AxisAlignedBB;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftEntity;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

import java.util.*;

@Getter
public class AbstractMatchKit implements Listener {
    public static final String PREFIX = "§c§lHG";

    protected final PracticeEngine practiceEngine;

    protected final MatchKit kit;

    protected final Map<MatchPlayer, Long> latestActivation = new HashMap<>();

    public AbstractMatchKit(PracticeEngine practiceEngine, MatchKit kit) {
        this.practiceEngine = practiceEngine;
        this.kit = kit;

        Bukkit.getPluginManager().registerEvents(this, practiceEngine);
    }

    public Collection<Player> getPlayers() {
        List<Player> players = new ArrayList<>();

        for (Match match : practiceEngine.getMatchHandler().getMatches()) {
            EngineMatch engineMatch = (EngineMatch) match;
            if (!engineMatch.isSpecialKits()) {
                continue;
            }

            for (MatchPlayer matchPlayer : match.getMatchPlayers()) {
                EngineMatchPlayer engineMatchPlayer = (EngineMatchPlayer) matchPlayer;
                if (engineMatchPlayer.getSelectedKit() != null && engineMatchPlayer.getSelectedKit().equals(this.getKit())) {
                    Player player = matchPlayer.getPlayer();
                    if (player != null) {
                        players.add(player);
                    }
                }
            }
        }

        return players;
    }

    public Collection<Player> getPlayersInCompatibleMatches() {
        List<Player> players = new ArrayList<>();

        for (Match match : practiceEngine.getMatchHandler().getMatches()) {
            EngineMatch engineMatch = (EngineMatch) match;
            if (!engineMatch.isSpecialKits() || !engineMatch.getKit().getKits().contains(this.getKit())) {
                continue;
            }

            for (MatchPlayer matchPlayer : match.getMatchPlayers()) {
                Player player = matchPlayer.getPlayer();
                if (player != null) {
                    players.add(player);
                }
            }
        }

        return players;
    }

    public Collection<Player> getOpponents(Player player) {
        PracticeProfile profile = practiceEngine.getProfileHandler().getProfile(player);
        if (profile.getMatch() == null) {
            return Collections.emptyList();
        }

        EngineMatch match = (EngineMatch) profile.getMatch();
        List<Player> opponents = new ArrayList<>();
        for (MatchPlayer matchPlayer : match.getMatchPlayers()) {
            EngineMatchPlayer engineMatchPlayer = (EngineMatchPlayer) matchPlayer;
            if (!engineMatchPlayer.getUniqueId().equals(profile.getUniqueId())) {
                Player opponent = matchPlayer.getPlayer();
                if (opponent != null) {
                    opponents.add(opponent);
                }
            }
        }

        return opponents;
    }

    @EventHandler
    public void onTick(ServerTickEvent event) {
        tick();

        if (latestActivation.isEmpty()) {
            return;
        }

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

    public void tick() {
        // This method can be overridden by subclasses if needed
    }

    public boolean isSimpleDuel(Player player) {
        PracticeProfile profile = practiceEngine.getProfileHandler().getProfile(player);
        if (profile.getMatch() == null) {
            return false;
        }

        EngineMatch match = (EngineMatch) profile.getMatch();
        return match.getMatchPlayers().size() == 2;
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

    public boolean hasKit(Player player) {
        PracticeProfile profile = practiceEngine.getProfileHandler().getProfile(player);
        return hasKit(profile);
    }

    public boolean hasKit(PracticeProfile profile) {
        if (profile.getMatch() == null) {
            return false;
        }

        MatchPlayer matchPlayer = profile.getMatch().getMatchPlayer(profile.getUniqueId());
        return matchPlayer != null && hasKit((EngineMatchPlayer) matchPlayer);
    }

    public boolean hasKit(EngineMatchPlayer matchPlayer) {
        return matchPlayer.getSelectedKit() == kit;
    }

    public String formatTime(long timeLeft) {
        long seconds = timeLeft / 1000;
        long tenthsOfSecond = (timeLeft % 1000) / 100;

        return String.format("%d.%d", seconds, tenthsOfSecond);
    }

    public void onStart(MatchPlayer matchPlayer, Player player) {
        int slot = first(player, Material.NETHER_STAR);
        if (slot != -1) {
            if (slot == -2) {
                player.setItemOnCursor(new ItemStack(Material.MUSHROOM_SOUP));
            } else {
                player.getInventory().setItem(slot, new ItemStack(Material.MUSHROOM_SOUP));
            }
        }
    }

    protected int first(Player player, Material material) {
        int first = player.getInventory().first(material);
        if (first != -1) {
            return first;
        }

        if (player.getItemOnCursor().getType() == material) {
            return -2;
        }

        return -1;
    }

    public boolean isLookingAt(Player player, Entity target) {
        return isLookingAt(player, ((CraftEntity) target).getHandle());
    }

    public boolean isLookingAt(Player player, net.minecraft.server.v1_8_R3.Entity entity) {
        if (player.getUniqueId().equals(entity.getUniqueID()))
            return false;

        AxisAlignedBB bb = entity.getBoundingBox();
        BoundingBox boundingBox = BoundingBox.of(new org.bukkit.util.Vector(bb.a, bb.b, bb.c), new org.bukkit.util.Vector(bb.d, bb.e, bb.f));
        boundingBox.expand(0.5);
        org.bukkit.util.Vector startVector = player.getEyeLocation().toVector();
        Vector direction = player.getEyeLocation().getDirection();

        return boundingBox.rayTrace(startVector, direction, 100) != null;
    }
}
