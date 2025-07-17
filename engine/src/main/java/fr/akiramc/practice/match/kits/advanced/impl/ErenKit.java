package fr.akiramc.practice.match.kits.advanced.impl;

import fr.akiramc.bukkit.event.ServerTickEvent;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.particle.ParticleEffect;
import fr.akiramc.bukkit.util.schematics.Schematic;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.match.EngineMatchPlayer;
import fr.akiramc.practice.match.MatchPlayer;
import fr.akiramc.practice.match.kits.MatchKit;
import fr.akiramc.practice.match.kits.advanced.AdvancedMatchKit;
import fr.akiramc.practice.match.kits.advanced.power.ItemPower;
import fr.akiramc.practice.match.kits.advanced.power.impl.SimpleRightClickPower;
import fr.akiramc.practice.profile.PracticeProfile;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerQuitEvent;

import java.io.File;
import java.util.*;

public class ErenKit extends AdvancedMatchKit {
    public ErenKit(PracticeEngine practiceEngine) {
        super(practiceEngine, MatchKit.EREN);

        addPower(new AttackTitanPower(practiceEngine, this));
        addPower(new CrystalPeakPower(practiceEngine, this));
    }

    public class AttackTitanPower extends SimpleRightClickPower {
        private final Map<Player, LocationHistory> playerLocations = new HashMap<>();

        public AttackTitanPower(PracticeEngine practiceEngine, AdvancedMatchKit kit) {
            super(practiceEngine, kit);
        }

        @EventHandler
        public void onTick(ServerTickEvent event) {
            for (Player player : getPlayersInCompatibleMatches()) {
                playerLocations.computeIfAbsent(player, _ -> new LocationHistory())
                        .addLocation(player.getLocation());
            }

            if (event.getTicks() % 5 != 0) {
                return;
            }

            for (Player player : getPlayers()) {
                PracticeProfile profile = practiceEngine.getProfileHandler().getProfile(player);
                for (MatchPlayer matchPlayer : profile.getMatch().getMatchPlayers()) {
                    Player targetPlayer = matchPlayer.getPlayer();

                    if (targetPlayer == null || player.equals(targetPlayer) || !playerLocations.containsKey(targetPlayer)) {
                        continue;
                    }

                    LocationHistory history = playerLocations.get(targetPlayer);
                    Location oldLocation = history.getLocationTwoSecondsAgo();
                    if (oldLocation != null) {
                        displayBlackCircle(oldLocation, player);
                    }
                }
            }
        }

        private void displayBlackCircle(Location center, Player player) {
            double radius = 0.5;
            int particles = (int) (radius * 16);

            for (int i = 0; i < particles; i++) {
                double angle = 2 * Math.PI * i / particles;
                double x = center.getX() + radius * Math.cos(angle);
                double z = center.getZ() + radius * Math.sin(angle);
                Location particleLocation = new Location(center.getWorld(), x, center.getY() + 0.1, z);

                ParticleEffect.REDSTONE.display(new ParticleEffect.OrdinaryColor(Color.RED), particleLocation, Collections.singletonList(player));
            }
        }

        @EventHandler
        public void onQuit(PlayerQuitEvent event) {
            Player player = event.getPlayer();
            playerLocations.remove(player);
        }

        private static class LocationHistory {
            private final Location[] locations = new Location[40];
            private int index = 0;

            void addLocation(Location loc) {
                locations[index] = loc.clone();
                index = (index + 1) % locations.length;
            }

            Location getLocationTwoSecondsAgo() {
                if (locations[index] == null) {
                    for (Location location : locations) {
                        if (location != null) return location;
                    }
                    return null;
                }
                return locations[index];
            }
        }

        @Override
        public String getName() {
            return "Titan Assaillant";
        }

        @Override
        public ChatColor getColor() {
            return ChatColor.RED;
        }

        @Override
        public boolean onEnable(EngineMatchPlayer matchPlayer, Player player) {
            Collection<Player> opponents = getOpponents(player);
            Player target = null;
            boolean simpleDuel = isSimpleDuel(player);

            if (opponents.isEmpty()) {
                if (simpleDuel) {
                    player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "match_eren_offline_target"));
                } else {
                    player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "match_eren_no_target"));
                }
                return false;
            }

            if (opponents.size() == 1) {
                target = opponents.iterator().next();
            } else {
                for (Player opponent : opponents) {
                    if (isLookingAt(player, opponent)) {
                        target = opponent;
                        break;
                    }
                }
            }

            if (target == null) {
                player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "match_eren_no_target"));
                return false;
            }

            Location oldLocation = playerLocations.getOrDefault(target, new LocationHistory()).getLocationTwoSecondsAgo();
            if (oldLocation == null) {
                target.teleport(target.getLocation());
            } else {
                target.teleport(oldLocation);
            }

            player.playSound(player.getLocation(), Sound.ORB_PICKUP, 1f, 1f);
            return true;
        }

        @Override
        public int getCooldownAmount() {
            return 10;
        }
    }

    private class CrystalPeakPower extends ItemPower {
        private final Schematic schematic;

        public CrystalPeakPower(PracticeEngine practiceEngine, AdvancedMatchKit kit) {
            super(practiceEngine, kit);

            schematic = new Schematic(new File(practiceEngine.getDataFolder(), "schematics/EREN_ICE.schematic"), false, true);
        }

        @Override
        public String getName() {
            return "Pic de Cristal";
        }

        @Override
        public ChatColor getColor() {
            return ChatColor.DARK_AQUA;
        }

        @Override
        public boolean onEnable(EngineMatchPlayer matchPlayer, Player player) {
            Collection<Player> opponents = getOpponents(player);
            Player target = null;
            boolean simpleDuel = isSimpleDuel(player);

            if (opponents.isEmpty()) {
                if (simpleDuel) {
                    player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "match_eren_offline_target"));
                } else {
                    player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "match_eren_no_target"));
                }
                return false;
            }

            if (opponents.size() == 1) {
                target = opponents.iterator().next();
            } else {
                for (Player opponent : opponents) {
                    if (isLookingAt(player, opponent)) {
                        target = opponent;
                        break;
                    }
                }
            }

            if (target == null) {
                player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "match_eren_no_target"));
                return false;
            }

            Location targetLocation = target.getLocation().clone().add(0, 14, 0);
            targetLocation.setX(targetLocation.getBlockX() + 0.5);
            targetLocation.setZ(targetLocation.getBlockZ() + 0.5);
            targetLocation.setY(targetLocation.getBlockY());
            target.teleport(targetLocation);

            player.playSound(player.getLocation(), Sound.ORB_PICKUP, 1f, 1f);

            List<Location> locations = new ArrayList<>();
            schematic.paste(targetLocation, false, new Schematic.SchematicEvent() {
                @Override
                public Schematic.BlockInfo onPaste(Location loc, Schematic.BlockInfo info) {
                    Block block = loc.getBlock();
                    if (block.getType().isSolid()) {
                        info.data = 0;
                        info.material = Material.AIR;
                        return info;
                    }

                    matchPlayer.getMatch().getInteractionData().getPlacedBlocks().add(loc);
                    locations.add(loc);
                    return info;
                }
            });

            Bukkit.getScheduler().runTaskLater(practiceEngine, () -> {
                for (Location location : locations) {
                    location.getBlock().setType(Material.AIR);
                }
                locations.clear();
            }, 3 * 20);
            return true;
        }

        @Override
        public int getCooldownAmount() {
            return 30;
        }
    }
}
