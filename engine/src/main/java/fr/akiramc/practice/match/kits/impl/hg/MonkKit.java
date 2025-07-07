package fr.akiramc.practice.match.kits.impl.hg;

import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.bukkit.util.nms.util.BoundingBox;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.match.EngineMatchPlayer;
import fr.akiramc.practice.match.MatchPlayer;
import fr.akiramc.practice.match.kits.AbstractMatchKit;
import fr.akiramc.practice.match.kits.MatchKit;
import fr.akiramc.practice.profile.PracticeProfile;
import lombok.SneakyThrows;
import net.minecraft.server.v1_8_R3.AxisAlignedBB;
import org.bukkit.Material;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftEntity;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

public class MonkKit extends AbstractMatchKit {
    public static final ItemStack ITEM = new ItemBuilder(Material.BLAZE_ROD).setName("§8» §e§lMonk §8«").toItemStack();

    public MonkKit(PracticeEngine practiceEngine) {
        super(practiceEngine, MatchKit.MONK);
    }

    @Override
    public int getCooldownAmount() {
        return 15;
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
        int slot = player.getInventory().first(Material.NETHER_STAR);
        if (slot != -1) {
            // Use translated item instead of static ITEM
            player.getInventory().setItem(slot, ITEM.clone());
        }
    }

    @EventHandler
    @SneakyThrows
    public void onDamage(PlayerInteractEvent event) {
        Player player = event.getPlayer();

        Player target = player.getWorld().getNearbyEntities(player.getLocation(), 4, 4, 4).stream()
                .filter(entity -> entity instanceof Player tmp && !tmp.equals(player))
                .map(entity -> (Player) entity)
                .filter(entity -> isLookingAt(player, entity))
                .findFirst().orElse(null);
        if (target == null) {
            return;
        }

        PracticeProfile profile = practiceEngine.getProfileHandler().getProfile(player);
        PracticeProfile targetProfile = practiceEngine.getProfileHandler().getProfile(target);
        if (profile.getMatch() == null || targetProfile.getMatch() == null) {
            return;
        }

        MatchPlayer matchPlayer = profile.getMatch().getMatchPlayer(profile.getUniqueId());
        MatchPlayer targetMatchPlayer = targetProfile.getMatch().getMatchPlayer(targetProfile.getUniqueId());
        if (matchPlayer.getTeam().equals(targetMatchPlayer.getTeam())) {
            return;
        }

        ItemStack playerItem = player.getItemInHand();
        if (hasKit(profile) && playerItem != null && ITEM.isSimilar(playerItem)) {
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

    public static boolean isLookingAt(Player player, Entity target) {
        return isLookingAt(player, ((CraftEntity) target).getHandle());
    }

    public static boolean isLookingAt(Player player, net.minecraft.server.v1_8_R3.Entity entity) {
        if (player.getUniqueId().equals(entity.getUniqueID()))
            return false;

        AxisAlignedBB bb = entity.getBoundingBox();
        BoundingBox boundingBox = BoundingBox.of(new Vector(bb.a, bb.b, bb.c), new Vector(bb.d, bb.e, bb.f));
        boundingBox.expand(0.5);
        Vector startVector = player.getEyeLocation().toVector();
        Vector direction = player.getEyeLocation().getDirection();

        return boundingBox.rayTrace(startVector, direction, 100) != null;
    }
}
