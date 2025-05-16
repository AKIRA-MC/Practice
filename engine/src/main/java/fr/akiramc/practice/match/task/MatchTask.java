package fr.akiramc.practice.match.task;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.player.BukkitPlayer;
import fr.akiramc.bukkit.util.SitUtil;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.nms.Title;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.arena.ArenaPosition;
import fr.akiramc.practice.kit.menu.EditKitMenu;
import fr.akiramc.practice.match.EngineMatch;
import fr.akiramc.practice.match.EngineMatchPlayer;
import fr.akiramc.practice.match.MatchPlayer;
import fr.akiramc.practice.match.MatchTeam;
import fr.akiramc.practice.match.kits.menu.MatchBanKitMenu;
import fr.akiramc.practice.match.kits.menu.MatchPickKitMenu;
import fr.akiramc.practice.profile.PracticeProfile;
import fr.akiramc.practice.profile.data.ProfileData;
import fr.akiramc.practice.profile.queue.ProfileQueue;
import lombok.Setter;
import net.minecraft.server.v1_8_R3.*;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.craftbukkit.v1_8_R3.inventory.CraftItemStack;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Setter
public class MatchTask extends BukkitRunnable {
    public static Map<Integer, String> NUMBER_FORMAT = Map.of(
            5, "§a➎",
            4, "§a➍",
            3, "§e➌",
            2, "§6➋",
            1, "§c➊",
            0, "§a§l✔"
    );

    private final PracticeEngine practiceEngine;
    private final EngineMatch match;

    private boolean hasEnderPearl = false;

    private int ticksLeft = 20;

    public MatchTask(PracticeEngine practiceEngine, EngineMatch match) {
        this.practiceEngine = practiceEngine;
        this.match = match;
    }

    public void start() {
        List<ItemStack> enchantedItems = Arrays.stream(match.getKit().getItems())
                .filter(itemStack -> itemStack != null && itemStack.hasItemMeta() && itemStack.getItemMeta().hasEnchants())
                .toList();
        practiceEngine.getMatchHandler().addMatch(match);
        match.getArena().setFree(match.getPosition(), false);

        for (MatchPlayer matchPlayer : match.getTeamA().getMatchPlayers()) {
            this.initPlayer(matchPlayer, match.getPosition().getSpawn1(), enchantedItems);
        }

        for (MatchPlayer matchPlayer : match.getTeamB().getMatchPlayers()) {
            this.initPlayer(matchPlayer, match.getPosition().getSpawn2(), enchantedItems);
        }

        hasEnderPearl = Arrays.stream(match.getKit().getItems())
                .anyMatch(itemStack -> itemStack != null && itemStack.getType().name().contains("ENDER_PEARL"));

        this.runTaskTimer(practiceEngine, 0L, 1L);
    }

    private void initPlayer(MatchPlayer matchPlayer, Location toTeleport, List<ItemStack> enchantedItems) {
        Player player = matchPlayer.getPlayer();
        ProfileData profileData = practiceEngine.getProfileHandler().getProfileData(player.getUniqueId());
        PracticeProfile profile = matchPlayer.getProfile();
        BukkitPlayer bukkitPlayer = BukkitAPI.getPlayerHandler().getPlayer(player);

        if (profile.isSpectating()) {
            profile.getSpectatingMatch().removeSpectator(profile, false);
        }

        profile.setLastDuelUniqueId(null);
        profile.setLastDuelKit(null);
        profile.getLastQueueKits().clear();

        if (match.isRanked()) {
            profile.getLastQueueKits().addAll(profile.getQueues().stream().map(ProfileQueue::getKit).toList());
            profile.getLastQueueKits().add(match.getKit());
        } else if (match.getMatchPlayers().size() == 2) {
            match.getMatchPlayers().stream().filter(mp -> !mp.getUniqueId().equals(player.getUniqueId())).findFirst()
                    .map(MatchPlayer::getUniqueId).ifPresent(uuid -> {
                        profile.setLastDuelUniqueId(uuid);
                        profile.setLastDuelKit(match.getKit());
                        profile.getLastQueueKits().clear();
                    });
        }

        player.closeInventory();
        bukkitPlayer.clearInventory();
        profile.clearQueues();

        Map<Integer, ItemStack> savedInventory = profileData.getSavedInventory(match.getKit());
        if (savedInventory.isEmpty()) {
            player.getInventory().setContents(match.getKit().getItems());
        } else {
            EditKitMenu.getSavedInventoryOrDefault(match.getKit(), player, enchantedItems, savedInventory);
        }

        ItemStack[] contents = player.getInventory().getContents();
        for (int i = 0, contentsLength = contents.length; i < contentsLength; i++) {
            ItemStack content = contents[i];
            if (content != null && match.getKit().getCustomDamages().containsKey(content.getType())) {
                double damage = match.getKit().getCustomDamages().get(content.getType());
                player.getInventory().setItem(i, editAttackDamageAttribute(content, damage));
            }
        }

        player.getInventory().setArmorContents(match.getKit().getArmor());
        if (match.getArena().isAutomaticPositions()) {
            makeLookAtLocation(toTeleport, match.getPosition().getCenter());
        }
        player.teleport(toTeleport.clone().add(0, 0.5, 0));
        player.setGameMode(GameMode.SURVIVAL);

        Bukkit.getScheduler().runTaskLater(practiceEngine, () -> {
            if (!match.isFFA()) {
                SitUtil.sit(player, true);
                for (PotionEffect potionEffect : match.getKit().getPotionEffects()) {
                    player.addPotionEffect(potionEffect);
                }
            }
            player.updateInventory();
        }, 2L);

        profile.setMatch(match);
    }

    public void makeLookAtLocation(Location toChange, Location target) {
        double deltaX = target.getX() - toChange.getX();
        double deltaZ = target.getZ() - toChange.getZ();

        double yaw = Math.toDegrees(Math.atan2(deltaZ, deltaX)) - 90;

        toChange.setYaw((float) yaw);
        toChange.setPitch(0);
    }

    public ItemStack editAttackDamageAttribute(ItemStack sword, double damage) {
        net.minecraft.server.v1_8_R3.ItemStack nmsStack = CraftItemStack.asNMSCopy(sword);
        NBTTagCompound compound = nmsStack.hasTag() ? nmsStack.getTag() : new NBTTagCompound();

        NBTTagList modifiers = new NBTTagList();
        NBTTagCompound damageModifier = new NBTTagCompound();

        damageModifier.set("AttributeName", new NBTTagString("generic.attackDamage"));
        damageModifier.set("Name", new NBTTagString("generic.attackDamage"));
        damageModifier.set("Amount", new NBTTagDouble(damage));
        damageModifier.set("Operation", new NBTTagInt(0));
        // UUID aléatoire mais fixe pour éviter les doublons
        damageModifier.set("UUIDLeast", new NBTTagInt(894654));
        damageModifier.set("UUIDMost", new NBTTagInt(2872));
        // Slot de l'item

        modifiers.add(damageModifier);
        compound.set("AttributeModifiers", modifiers);
        nmsStack.setTag(compound);

        return CraftItemStack.asBukkitCopy(nmsStack);
    }

    @Override
    public void run() {
        if (ticksLeft-- > 0) {
            return;
        }

        ticksLeft = 20;
        if (!match.isStarted()) {
            boolean specialKits = match.isSpecialKits() && (!match.isSelectedBans() || !match.isSelectedPicks());

            for (MatchPlayer matchPlayer : match.getMatchPlayers()) {
                Player player = matchPlayer.getPlayer();

                if (player != null) {
                    if (!specialKits) {
                        if (match.getStartTimer() != 0) {
                            player.sendMessage(CC.prefix("Début du match dans §e" + match.getStartTimer() + "§f secondes", CC.AKIRA_PREFIX));
                        } else {
                            Bukkit.getScheduler().runTaskLater(practiceEngine, () -> {
                                Title.clearTitle(player);
                            }, 30);
                        }
                        Title.sendTitle(player, 0, 30, 0, NUMBER_FORMAT.getOrDefault(match.getStartTimer(), ""), "");
                    } else if (match.getStartTimer() == 5) {
                        if (match.isSelectedBans()) {
                            player.sendMessage(CC.prefix("Vous avez un total de §b5 secondes§f pour choisir un §6pick§f.", CC.AKIRA_PREFIX));
                        }

                        if (!match.isSelectedBans()) {
                            player.playSound(player.getLocation(), Sound.LEVEL_UP, 1.0F, 2f);

                            if (match.isFFA()) {
                                match.setStartTimer(0);
                            } else {
                                MatchTeam team = match.getTeam(player.getUniqueId());
                                if (team.getLeader() != null && team.getLeader().equals(matchPlayer)) {
                                    player.sendMessage(CC.prefix("Vous avez un total de §b5 secondes§f pour choisir un §cban§f.", CC.AKIRA_PREFIX));
                                    BukkitAPI.getMenuHandler().openMenu(player, new MatchBanKitMenu(match, (EngineMatchPlayer) matchPlayer));
                                }
                            }
                        }
                    }

                    if (match.getStartTimer() <= 3) {
                        player.playSound(player.getLocation(), Sound.ORB_PICKUP, 1.0F, 1.0F);
                    }
                }
            }

            if (match.getStartTimer() == 0) {
                if (specialKits) {
                    if (match.isSelectedBans()) {
                        match.setStartTimer(3);
                        match.setSelectedPicks(true);

                        for (MatchPlayer matchPlayer : match.getMatchPlayers()) {
                            Player player = matchPlayer.getPlayer();
                            if (player != null) {
                                player.closeInventory();
                            }
                        }
                        run();
                    } else {
                        for (MatchPlayer matchPlayer : match.getMatchPlayers()) {
                            EngineMatchPlayer engineMatchPlayer = (EngineMatchPlayer) matchPlayer;
                            if (engineMatchPlayer.getBannedKit() != null) {
                                match.getBannedKits().add(engineMatchPlayer.getBannedKit());
                            }

                            Player player = matchPlayer.getPlayer();
                            if (player != null) {
                                BukkitAPI.getMenuHandler().openMenu(player, new MatchPickKitMenu(match, (EngineMatchPlayer) matchPlayer));
                                player.playSound(player.getLocation(), Sound.LEVEL_UP, 1.0F, 2f);
                            }
                        }

                        match.setStartTimer(4);
                        match.setSelectedBans(true);
                    }
                    return;
                }

                practiceEngine.getExecutorService().execute(match::start);
                return;
            }

            match.setStartTimer(match.getStartTimer() - 1);
            return;
        }

        if (hasEnderPearl) {
            for (MatchPlayer matchPlayer : match.getMatchPlayers()) {
                EngineMatchPlayer engineMatchPlayer = (EngineMatchPlayer) matchPlayer;
                Player player = matchPlayer.getPlayer();
                long lastPearl = engineMatchPlayer.getLastPearl();
                if (player != null && lastPearl != 0 && System.currentTimeMillis() - lastPearl < 15000) {
                    player.setLevel((int) ((15000 - (System.currentTimeMillis() - lastPearl)) / 1000));
                }
            }
        }

        for (PracticeProfile spectator : match.getSpectators()) {
            Player player = spectator.getPlayer();
            if (player == null) {
                match.removeSpectator(spectator, false);
                continue;
            }

            ArenaPosition arena = match.getPosition();
            if (!player.getWorld().equals(arena.getCenter().getWorld()) || player.getLocation().distance(arena.getCenter()) > 333) {
                player.sendMessage(CC.prefix("§cVous avez été téléporté au centre de l'arène car vous étiez trop loin", CC.AKIRA_PREFIX));
                player.teleport(arena.getCenter());
            }
        }

        match.setDuration(match.getDuration() + 1);
    }
}
