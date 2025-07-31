package fr.akiramc.practice.match.kits.impl;

import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.match.EngineMatchPlayer;
import fr.akiramc.practice.match.MatchPlayer;
import fr.akiramc.practice.match.kits.AbstractMatchKit;
import fr.akiramc.practice.match.kits.MatchKit;
import fr.akiramc.practice.profile.PracticeProfile;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class ScoutKit extends AbstractMatchKit {
    public static final ItemStack ITEM = new ItemBuilder(Material.POTION, 1, (byte) 8226).setName("§8» §b§lScout §8«").toItemStack();

    public ScoutKit(PracticeEngine practiceEngine) {
        super(practiceEngine, MatchKit.SCOUT);
    }

    @Override
    public int getCooldownAmount() {
        return 50;
    }

    @EventHandler
    public void onDrop(PlayerDropItemEvent event) {
        Player player = event.getPlayer();

        if (hasKit(player) && ITEM.isSimilar(event.getItemDrop().getItemStack())) {
            event.setCancelled(true);
        }
    }

    @Override
    public void onStart(MatchPlayer matchPlayer, Player player) {
        int slot = first(player, Material.NETHER_STAR);
        if (slot != -1) {
            if (slot == -2) {
                player.setItemOnCursor(new ItemStack(Material.MUSHROOM_SOUP));
            } else {
                player.getInventory().setItem(slot, ITEM);
            }
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        PracticeProfile profile = practiceEngine.getProfileHandler().getProfile(player);

        if (profile.getMatch() == null) {
            return;
        }

        if (hasKit(player) && event.getItem() != null && ITEM.isSimilar(event.getItem()) && event.getAction().name().contains("RIGHT")) {
            MatchPlayer matchPlayer = profile.getMatch().getMatchPlayer(profile.getUniqueId());
            event.setCancelled(true);
            player.setItemInHand(ITEM);

            if (isCooldown(player)) {
                sendCooldownMessage(player);
                return;
            }

            player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 12 * 20, 1, false, false));
            usePower(matchPlayer);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        PracticeProfile profile = practiceEngine.getProfileHandler().getProfile(player);
        if (profile.getMatch() == null) {
            return;
        }

        EngineMatchPlayer matchPlayer = (EngineMatchPlayer) profile.getMatch().getMatchPlayer(profile.getUniqueId());
        if (matchPlayer != null && matchPlayer.getSelectedKit() == kit) {
            ItemStack[] contents = player.getInventory().getContents();
            for (int i = 0; i < contents.length; i++) {
                ItemStack content = contents[i];
                if (content != null && content.getType() != Material.AIR && content.isSimilar(ITEM)) {
                    player.getInventory().setItem(i, new ItemStack(Material.AIR));
                }
            }
        }
    }
}
