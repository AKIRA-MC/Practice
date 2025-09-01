package fr.akiramc.practice.match.kits.impl;

import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.match.EngineMatchPlayer;
import fr.akiramc.practice.match.MatchPlayer;
import fr.akiramc.practice.match.kits.AbstractMatchKit;
import fr.akiramc.practice.match.kits.MatchKit;
import fr.akiramc.practice.profile.PracticeProfile;
import lombok.SneakyThrows;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Objects;

public class MonkKit extends AbstractMatchKit {
    public static final ItemStack ITEM = new ItemBuilder(Material.BLAZE_ROD).setName("§8» §e§lMonk §8«").toItemStack();

    public MonkKit(PracticeEngine practiceEngine) {
        super(practiceEngine, MatchKit.MONK);
    }

    @Override
    public int getCooldownAmount() {
        return 18;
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
                player.getInventory().setItem(slot, ITEM.clone());
            }
        }
    }

    @EventHandler
    @SneakyThrows
    public void onInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        PracticeProfile profile = practiceEngine.getProfileHandler().getProfile(player);
        ItemStack playerItem = player.getItemInHand();

        if (hasKit(profile) && playerItem != null && ITEM.isSimilar(playerItem)) {
            Player target = profile.getMatch() == null ? null : profile.getMatch().getMatchPlayers().stream()
                    .map(MatchPlayer::getPlayer)
                    .filter(Objects::nonNull)
                    .filter(player1 -> isLookingAt(player, player1))
                    .findFirst().orElse(null);

            if (target == null) {
                return;
            }

            PracticeProfile targetProfile = practiceEngine.getProfileHandler().getProfile(target);
            if (profile.getMatch() == null || targetProfile.getMatch() == null) {
                return;
            }

            MatchPlayer matchPlayer = profile.getMatch().getMatchPlayer(profile.getUniqueId());
            MatchPlayer targetMatchPlayer = targetProfile.getMatch().getMatchPlayer(targetProfile.getUniqueId());
            if (matchPlayer.getTeam().equals(targetMatchPlayer.getTeam())) {
                return;
            }

            event.setCancelled(true);
            if (isCooldown(player)) {
                sendCooldownMessage(player);
                return;
            }

            int targetHeldSlot = target.getInventory().getHeldItemSlot();
            int randomTargetSlot = -1;
            while (randomTargetSlot == -1) {
                randomTargetSlot = (int) (Math.random() * 35);
                if (randomTargetSlot == targetHeldSlot) {
                    randomTargetSlot = -1;
                }
            }

            ItemStack targetItem = target.getInventory().getItem(randomTargetSlot);
            ItemStack currentItem = target.getItemInHand();

            target.getInventory().setItem(randomTargetSlot, currentItem);
            target.getInventory().setItem(targetHeldSlot, targetItem);
            usePower(matchPlayer);
        }
    }

    @EventHandler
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
