package fr.akiramc.practice.match.task;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.player.BukkitPlayer;
import fr.akiramc.bukkit.util.SitUtil;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.bukkit.util.nms.Title;
import fr.akiramc.practice.Practice;
import fr.akiramc.practice.match.EngineMatch;
import fr.akiramc.practice.match.MatchPlayer;
import fr.akiramc.practice.profile.PracticeProfile;
import fr.akiramc.practice.profile.data.ProfileData;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class MatchTask extends BukkitRunnable {
    public static Map<Integer, String> NUMBER_FORMAT = Map.of(
            5, "§a➎",
            4, "§a➍",
            3, "§e➌",
            2, "§6➋",
            1, "§c➊",
            0, "§a§l✔"
    );

    private final EngineMatch match;

    public MatchTask(EngineMatch match) {
        this.match = match;
    }

    public void start() {
        List<ItemStack> enchantedItems = Arrays.stream(match.getKit().getItems())
                .filter(itemStack -> itemStack.hasItemMeta() && itemStack.getItemMeta().hasEnchants())
                .toList();
        Practice.getMatchHandler().addMatch(match);

        for (MatchPlayer matchPlayer : match.getTeamA().getMatchPlayers()) {
            this.initPlayer(matchPlayer, match.getPosition().getSpawn1(), enchantedItems);
        }

        for (MatchPlayer matchPlayer : match.getTeamB().getMatchPlayers()) {
            this.initPlayer(matchPlayer, match.getPosition().getSpawn2(), enchantedItems);
        }

        this.runTaskTimer(Practice.getPlugin(), 0L, 20L);
    }

    private void initPlayer(MatchPlayer matchPlayer, Location toTeleport, List<ItemStack> enchantedItems) {
        Player player = matchPlayer.getPlayer();
        ProfileData profileData = Practice.getProfileHandler().getProfileData(player.getUniqueId());
        PracticeProfile profile = matchPlayer.getProfile();
        BukkitPlayer bukkitPlayer = BukkitAPI.getPlayerHandler().getPlayer(player);
        Profile akiraProfile = API.getProfileHandler().getProfile(player.getUniqueId());

        bukkitPlayer.clearInventory();

        Map<Integer, ItemStack> savedInventory = profileData.getSavedInventory(match.getKit());
        if (savedInventory.isEmpty()) {
            player.getInventory().setContents(match.getKit().getItems());
        } else {
            savedInventory.forEach((integer, itemStack) -> {
                for (ItemStack enchantedItem : enchantedItems) {
                    if (enchantedItem.getType() == itemStack.getType() && enchantedItem.getDurability() == itemStack.getDurability()) {
                        itemStack = new ItemBuilder(itemStack).addEnchantments(enchantedItem.getEnchantments()).toItemStack();
                    }
                }
                player.getInventory().setItem(integer, itemStack);
            });
        }

        player.getInventory().setArmorContents(match.getKit().getArmor());
        player.teleport(toTeleport);
        Bukkit.getScheduler().runTaskLater(Practice.getPlugin(), () -> {
            SitUtil.sit(player, true);
            player.updateInventory();
        }, 2L);

        profile.setMatch(match);
    }

    @Override
    public void run() {
        if (!match.isStarted()) {
            for (MatchPlayer matchPlayer : match.getMatchPlayers()) {
                Player player = matchPlayer.getPlayer();

                if (player != null) {
                    if (match.getStartTimer() != 0) {
                        player.sendMessage(CC.prefix("Début du match dans §e" + match.getStartTimer() + "§f secondes"));
                    }
                    Title.sendTitle(player, 0, 30, 0, NUMBER_FORMAT.getOrDefault(match.getStartTimer(), ""), "");
                    player.playSound(player.getLocation(), Sound.ORB_PICKUP, 1.0F, 1.0F);
                }
            }

            if (match.getStartTimer() == 0) {
                match.start();
                return;
            }

            match.setStartTimer(match.getStartTimer() - 1);
            return;
        }

        match.setDuration(match.getDuration() + 1);
    }
}
