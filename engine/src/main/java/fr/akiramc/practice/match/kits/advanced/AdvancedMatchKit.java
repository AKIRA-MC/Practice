package fr.akiramc.practice.match.kits.advanced;

import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.match.EngineMatchPlayer;
import fr.akiramc.practice.match.Match;
import fr.akiramc.practice.match.MatchPlayer;
import fr.akiramc.practice.match.kits.AbstractMatchKit;
import fr.akiramc.practice.match.kits.MatchKit;
import fr.akiramc.practice.match.kits.advanced.power.ItemPower;
import fr.akiramc.practice.profile.PracticeProfile;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public abstract class AdvancedMatchKit extends AbstractMatchKit {
    private final List<ItemPower> itemPowers = new ArrayList<>();

    public AdvancedMatchKit(PracticeEngine practiceEngine, MatchKit kit) {
        super(practiceEngine, kit);
    }

    public void addPower(ItemPower itemPower) {
        itemPowers.add(itemPower);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public final void onInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        PracticeProfile profile = practiceEngine.getProfileHandler().getProfile(player);

        if (profile.getMatch() != null && hasKit(profile)) {
            EngineMatchPlayer matchPlayer = (EngineMatchPlayer) profile.getMatch().getMatchPlayer(profile.getUniqueId());
            for (ItemPower itemPower : itemPowers) {
                if (itemPower.isSimilar(player.getItemInHand())) {
                    itemPower.usePower(matchPlayer, player);
                }
            }
        }
    }

    @EventHandler
    public void onDrop(PlayerDropItemEvent event) {
        Player player = event.getPlayer();
        PracticeProfile profile = practiceEngine.getProfileHandler().getProfile(player);

        if (profile.getMatch() != null && hasKit(profile)) {
            for (ItemPower itemPower : itemPowers) {
                if (itemPower.isSimilar(player.getItemInHand())) {
                    event.setCancelled(true);
                }
            }
        }
    }

    @Override
    public void onStart(MatchPlayer matchPlayer, Player player) {
        int index = 0;

        ItemStack[] contents = player.getInventory().getContents();
        for (int i = 0; i < contents.length; i++) {
            ItemStack content = contents[i];
            if (content == null || content.getType() != Material.NETHER_STAR) {
                continue;
            }

            if (index == itemPowers.size()) {
                break;
            }

            ItemPower indexPower = itemPowers.get(index);
            player.getInventory().setItem(i, indexPower.getItemStack());
            index++;
        }
    }

    @Override
    public void tick() {
        for (Player player : getPlayers()) {
            boolean foundPower = false;

            for (ItemPower itemPower : itemPowers) {
                if (itemPower.isSimilar(player.getItemInHand())) {
                    foundPower = true;
                    break;
                }
            }

            if (!foundPower) {
                player.setLevel(0);
                player.setExp(0);
            }
        }
    }

    public List<Player> getNearbyPlayers(Player player, Location loc, int amount) {
        PracticeProfile profile = practiceEngine.getProfileHandler().getProfile(player);
        Match match = profile.getMatch();
        if (match == null) {
            return new ArrayList<>();
        }

        List<Player> nearbyPlayers = new ArrayList<>();
        for (MatchPlayer matchPlayer : match.getMatchPlayers()) {
            Player targetPlayer = matchPlayer.getPlayer();
            if (targetPlayer != null && !targetPlayer.equals(player) && targetPlayer.getLocation().distance(loc) <= amount) {
                nearbyPlayers.add(targetPlayer);
            }
        }

        return nearbyPlayers;
    }
}
