package fr.akiramc.practice.match.task;

import com.github.retrooper.packetevents.protocol.player.EquipmentSlot;
import com.github.retrooper.packetevents.protocol.world.Location;
import com.github.retrooper.packetevents.util.Vector3d;
import fr.akiramc.bukkit.util.Skin;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.arena.ArenaPosition;
import fr.akiramc.practice.match.Match;
import fr.akiramc.practice.match.MatchPlayer;
import fr.akiramc.practice.profile.EnginePracticeProfile;
import fr.akiramc.practice.replay.Replay;
import fr.akiramc.practice.replay.action.ReplayAction;
import fr.akiramc.practice.replay.action.list.PlayerInfoAction;
import fr.akiramc.practice.replay.action.list.PlayerInventoryAction;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import net.minecraft.server.v1_8_R3.EntityHuman;
import net.minecraft.server.v1_8_R3.EntityPlayer;
import net.minecraft.server.v1_8_R3.EnumAnimation;
import org.bukkit.Material;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
public class ReplayTask extends BukkitRunnable {
    private final PracticeEngine practiceEngine;

    private final Match match;
    private final Replay replay;

    public void start() {
        this.runTaskTimerAsynchronously(practiceEngine, 1L, 1L);
    }

    @Override
    public void run() {
        long tick = replay.getTicks();

        ArenaPosition arenaPosition = match.getPosition();
        double x = arenaPosition.getCenter().getX();
        double y = arenaPosition.getCenter().getY();
        double z = arenaPosition.getCenter().getZ();

        List<PlayerInfoAction> playerInfoActions = new ArrayList<>();
        List<PlayerInventoryAction> playerInventoryActions = new ArrayList<>();
        for (MatchPlayer matchPlayer : match.getMatchPlayers()) {
            Player player = matchPlayer.getPlayer();
            if (player == null) {
                continue;
            }

            EnginePracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());
            org.bukkit.Location playerLocation = player.getLocation();
            if (!replay.getSkins().containsKey(player.getUniqueId())) {
                Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
                replay.getSkins().put(player.getUniqueId(), new Skin(profile.getTextureValue(), profile.getTextureSignature()));
            }

            Vector3d position = new Vector3d(playerLocation.getX() - x, playerLocation.getY() - y, playerLocation.getZ() - z);
            EntityPlayer entityPlayer = ((CraftPlayer) player).getHandle();
            double health = matchPlayer.isDead() ? 0 : player.getHealth() + entityPlayer.getAbsorptionHearts();
            Location location = new Location(position, playerLocation.getYaw(), playerLocation.getPitch());
            boolean onFire = player.getFireTicks() > 0;
            boolean blocking = isBlocking(player);
            boolean crouching = player.isSneaking();
            boolean sprinting = player.isSprinting();
            playerInfoActions.add(new PlayerInfoAction(player.getUniqueId(), location, health, onFire, blocking, crouching, sprinting));

            ItemStack latestItem = practiceProfile.getLatestItem();
            ItemStack currentItem = player.getItemInHand();
            practiceProfile.setLatestItem(currentItem);
            if (currentItem.getType() != latestItem.getType() || currentItem.getDurability() != latestItem.getDurability()) {
                boolean enchanted = !currentItem.getEnchantments().isEmpty();
                playerInventoryActions.add(new PlayerInventoryAction(player.getUniqueId(), EquipmentSlot.MAIN_HAND, currentItem.getType(),
                        (byte) currentItem.getDurability(), enchanted));
            }

            if (tick % 5 == 0) {
                ItemStack[] oldArmor = practiceProfile.getLatestArmor();
                ItemStack[] armorContents = player.getInventory().getArmorContents();
                for (int i = 0, armorContentsLength = armorContents.length; i < armorContentsLength; i++) {
                    ItemStack armorContent = armorContents[i];
                    ItemStack compareItem = oldArmor[i];
                    if (((compareItem == null || armorContent == null) && compareItem != armorContent)
                            || armorContent.getType() != compareItem.getType()) {
                        if (armorContent == null) {
                            armorContent = new ItemStack(Material.AIR);
                        }
                        boolean enchanted = !armorContent.getEnchantments().isEmpty();
                        EquipmentSlot equipmentSlot = switch (i) {
                            case 0 -> EquipmentSlot.BOOTS;
                            case 1 -> EquipmentSlot.LEGGINGS;
                            case 2 -> EquipmentSlot.CHEST_PLATE;
                            default -> EquipmentSlot.HELMET;
                        };
                        playerInventoryActions.add(new PlayerInventoryAction(player.getUniqueId(), equipmentSlot, armorContent.getType(),
                                armorContent.getData().getData(), enchanted));
                    }
                }
                practiceProfile.setLatestArmor(armorContents);
            }
        }

        replay.addAction(ReplayAction.PLAYER_INFO, playerInfoActions);
        replay.addAction(ReplayAction.PLAYER_INVENTORY, playerInventoryActions);

        replay.setTicks(tick + 1);
    }

    @SneakyThrows
    private boolean isBlocking(Player player) {
        EntityHuman entityHuman = ((CraftPlayer) player).getHandle();
        Field gField = EntityHuman.class.getDeclaredField("g");
        gField.setAccessible(true);
        net.minecraft.server.v1_8_R3.ItemStack itemStack = (net.minecraft.server.v1_8_R3.ItemStack) gField.get(entityHuman);
        return itemStack != null && itemStack.getItem().e(itemStack) != EnumAnimation.NONE;
    }
}
