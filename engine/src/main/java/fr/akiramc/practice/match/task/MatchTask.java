package fr.akiramc.practice.match.task;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.player.BukkitPlayer;
import fr.akiramc.bukkit.util.SitUtil;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.nms.Title;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.arena.ArenaPosition;
import fr.akiramc.practice.kit.Kit;
import fr.akiramc.practice.kit.menu.EditKitMenu;
import fr.akiramc.practice.match.EngineMatch;
import fr.akiramc.practice.match.EngineMatchPlayer;
import fr.akiramc.practice.match.MatchPlayer;
import fr.akiramc.practice.match.MatchTeam;
import fr.akiramc.practice.match.kits.menu.MatchBanKitMenu;
import fr.akiramc.practice.match.kits.menu.MatchPickKitMenu;
import fr.akiramc.practice.match.listener.MatchDataListener;
import fr.akiramc.practice.profile.PracticeProfile;
import fr.akiramc.practice.profile.data.ProfileData;
import fr.akiramc.practice.profile.queue.ProfileQueue;
import fr.akiramc.shared.profile.practice.EloRank;
import lombok.Setter;
import net.akiramc.spigot.knockback.Knockback;
import net.akiramc.spigot.knockback.KnockbackHandler;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.minecraft.server.v1_8_R3.*;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.craftbukkit.v1_8_R3.inventory.CraftItemStack;
import org.bukkit.entity.Player;
import org.bukkit.entity.Zombie;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Setter
public class MatchTask extends BukkitRunnable {
    public static Map<Integer, String> NUMBER_FORMAT = Map.of(
            5, "§a➎",
            4, "§a➍",
            3, "§e➌",
            2, "§6➋",
            1, "§c➊",
            0, "§a§l"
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

        for (PracticeProfile onlineProfile : practiceEngine.getProfileHandler().getOnlineProfiles()) {
            if (onlineProfile.getFollowingPlayer() == null) {
                continue;
            }

            if (match.getMatchPlayers().stream().anyMatch(matchPlayer -> matchPlayer.getUniqueId().equals(onlineProfile.getFollowingPlayer().getUniqueId()))) {
                if (onlineProfile.isInLobby()) {
                    match.addSpectator(onlineProfile);
                }
            }
        }

        hasEnderPearl = Arrays.stream(match.getKit().getItems())
                .anyMatch(itemStack -> itemStack != null && itemStack.getType().name().contains("ENDER_PEARL"));

        if (match.isProRankedMatch()) {
            UUID teamAId = match.getTeamA().getLeader().getUniqueId();
            UUID teamBId = match.getTeamB().getLeader().getUniqueId();
            ProfileData teamAData = practiceEngine.getProfileHandler().getProfileData(teamAId);
            ProfileData teamBData = practiceEngine.getProfileHandler().getProfileData(teamBId);

            PracticeProfile teamAProfile = practiceEngine.getProfileHandler().getProfile(teamAId);
            PracticeProfile teamBProfile = practiceEngine.getProfileHandler().getProfile(teamBId);

            Kit kit = match.isRandomKit() ? practiceEngine.getKitHandler().getKit("Random") : match.getKit();

            if (teamAProfile != null && teamBProfile != null && teamAData != null && teamBData != null) {
                int teamAElo = teamAData.getStatistics(kit).getElo();
                String firstFormat = teamAProfile.getNameColor() + teamAProfile.getName() + " §8(" + EloRank.getRank(teamAElo).getColor() + teamAElo + "§8)";
                int teamBElo = teamBData.getStatistics(kit).getElo();
                String secondFormat = teamBProfile.getNameColor() + teamBProfile.getName() + " §8(" + EloRank.getRank(teamBElo).getColor() + teamBElo + "§8)";
                for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
                    TextComponent textComponent = new TextComponent(CC.translate(CC.AKIRA_PREFIX, onlinePlayer, "pro_ranked_match", kit.getName(), firstFormat, secondFormat));
                    textComponent.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/spec " + match.getTeamA().getLeader().getName()));
                    onlinePlayer.spigot().sendMessage(textComponent);
                }
            }
        }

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

        Knockback<?, ?, ?, ?> knockback;
        if (match.getKit().getKnockbackProfile() == null) {
            knockback = KnockbackHandler.INSTANCE.getKnockbackProfile("vanilla");
        } else {
            knockback = KnockbackHandler.INSTANCE.getKnockbackProfile(match.getKit().getKnockbackProfile());
        }
        player.setKnockback(knockback);

        player.setWalkSpeed(0.2F);
        player.setFireTicks(0);
        player.setFallDistance(0);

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
        player.setAllowFlight(false);

        Bukkit.getScheduler().runTaskLater(practiceEngine, () -> {
            if (!match.isFFA() && match.getKit().isStartSit()) {
                SitUtil.sit(player, true);
            }
            for (PotionEffect potionEffect : match.getKit().getPotionEffects()) {
                player.addPotionEffect(potionEffect);
            }
            player.updateInventory();

            for (MatchPlayer matchMatchPlayer : match.getMatchPlayers()) {
                Player matchPlayer1 = matchMatchPlayer.getPlayer();
                if (matchPlayer1 != null && matchPlayer1.isOnline()) {
                    player.hidePlayer(matchPlayer1);
                    player.showPlayer(matchPlayer1);
                }
            }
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
            updateEnderPearlCooldown();
            return;
        }

        ticksLeft = 20;
        if (!match.isStarted()) {
            match.setStartDuration(match.getStartDuration() + 1);

            boolean specialKits = match.isSpecialKits() && (!match.isSelectedBans() || !match.isSelectedPicks());

            for (MatchPlayer matchPlayer : match.getMatchPlayers()) {
                Player player = matchPlayer.getPlayer();

                if (player != null) {
                    ProfileData profileData = practiceEngine.getProfileHandler().getProfileData(player.getUniqueId());

                    if (!specialKits) {
                        if (match.getStartTimer() != 0) {
                            player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "match_task_start_countdown", "Début du match dans §e{0}§f secondes", String.valueOf(match.getStartTimer())));
                        } else {
                            Bukkit.getScheduler().runTaskLater(practiceEngine, () -> {
                                Title.clearTitle(player);
                            }, 30);
                        }
                        if (profileData.getSettings().isTitles()) {
                            Title.sendTitle(player, 0, 30, 0, NUMBER_FORMAT.getOrDefault(match.getStartTimer(), ""), "");
                        }
                    } else if (match.getStartTimer() == 5) {
                        if (match.isSelectedBans()) {
                            player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "match_task_pick_kit_time", "Vous avez un total de §b5 secondes§f pour choisir un §6pick§f."));
                        }

                        if (!match.isSelectedBans()) {
                            player.playSound(player.getLocation(), Sound.LEVEL_UP, 1.0F, 2f);

                            if (match.isFFA()) {
                                match.setStartTimer(0);
                            } else {
                                MatchTeam team = match.getTeam(player.getUniqueId());
                                if (team.getLeader() != null && team.getLeader().equals(matchPlayer)) {
                                    player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "match_task_ban_kit_time", "Vous avez un total de §b5 secondes§f pour choisir un §cban§f."));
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

                match.start();
                return;
            }

            match.setStartTimer(match.getStartTimer() - 1);
            return;
        }

        for (PracticeProfile spectator : match.getSpectators()) {
            Player player = spectator.getPlayer();
            if (player == null) {
                match.removeSpectator(spectator, false);
                continue;
            }

            ArenaPosition arena = match.getPosition();
            if (!player.getWorld().equals(arena.getCenter().getWorld()) || player.getLocation().distance(arena.getCenter()) > 333) {
                player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "match_task_teleported_center", "§cVous avez été téléporté au centre de l'arène car vous étiez trop loin"));
                player.teleport(arena.getCenter());
            }
        }

        match.setDuration(match.getDuration() + 1);

        int maxMatchDuration = match.getKit().getMaxMatchMinutes() * 60;

        if (maxMatchDuration > 5 * 60 && maxMatchDuration - match.getDuration() == 5 * 60) {
            broadcastTimeRemaining(5 * 60);
        } else if (maxMatchDuration - match.getDuration() == 2 * 60) {
            broadcastTimeRemaining(2 * 60);
        } else if (maxMatchDuration - match.getDuration() == 60) {
            broadcastTimeRemaining(60);
        } else if (maxMatchDuration - match.getDuration() == 30) {
            broadcastTimeRemaining(30);
        } else if (maxMatchDuration - match.getDuration() == 10) {
            broadcastTimeRemaining(10);
        } else if (maxMatchDuration - match.getDuration() >= 1 && maxMatchDuration - match.getDuration() <= 5) {
            broadcastTimeRemaining(maxMatchDuration - match.getDuration());
        }

        if (match.getDuration() >= maxMatchDuration) {
            List<MatchPlayer> playersOrderedByDamageTaken = match.getMatchPlayers().stream()
                    .filter(matchPlayer -> !matchPlayer.isDead())
                    .sorted((mp1, mp2) -> {
                        double damageTaken1 = mp1.getDamageTaken();
                        double damageTaken2 = mp2.getDamageTaken();
                        return Double.compare(damageTaken2, damageTaken1);
                    }).toList();

            for (int i = 0; i < playersOrderedByDamageTaken.size() - 1; i++) {
                MatchPlayer matchPlayer = playersOrderedByDamageTaken.get(i);
                Player player = matchPlayer.getPlayer();

                if (player != null) {
                    matchPlayer.handleDeath(player, player.getKiller());
                } else {
                    Zombie zombie = matchPlayer.getOfflinePlayerData().getZombie();
                    if (zombie != null) {
                        zombie.damage(999L);
                    }
                }
            }
        }
    }

    private void updateEnderPearlCooldown() {
        if (hasEnderPearl) {
            for (MatchPlayer matchPlayer : match.getMatchPlayers()) {
                EngineMatchPlayer engineMatchPlayer = (EngineMatchPlayer) matchPlayer;
                long lastPearl = engineMatchPlayer.getLastPearl();
                if (lastPearl != 0 && System.currentTimeMillis() - lastPearl < MatchDataListener.ENDER_PEARL_COOLDOWN) {
                    Player player = matchPlayer.getPlayer();
                    if (player == null) {
                        continue;
                    }

                    long timeLeft = MatchDataListener.ENDER_PEARL_COOLDOWN - (System.currentTimeMillis() - lastPearl);
                    float total = (float) timeLeft / MatchDataListener.ENDER_PEARL_COOLDOWN;
                    int secondsLeft = (int) (timeLeft / 1000);
                    player.setLevel(secondsLeft);
                    player.setExp(total);
                }
            }
        }
    }

    private void broadcastTimeRemaining(int time) {
        for (MatchPlayer matchPlayer : match.getMatchPlayers()) {
            Player player = matchPlayer.getPlayer();
            String plural = time > 1 ? "s" : "";
            if (player != null) {
                if (time > 60) {
                    player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "match_task_time_remaining_minutes", String.valueOf(time / 60), plural));
                } else {
                    player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "match_task_time_remaining_seconds", String.valueOf(time), plural));
                }
            }
        }
    }
}
