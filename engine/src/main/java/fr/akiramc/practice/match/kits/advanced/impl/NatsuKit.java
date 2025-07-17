package fr.akiramc.practice.match.kits.advanced.impl;

import fr.akiramc.bukkit.scheduler.ActionRunnable;
import fr.akiramc.bukkit.scheduler.Scheduler;
import fr.akiramc.bukkit.util.particle.ParticleEffect;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.match.EngineMatchPlayer;
import fr.akiramc.practice.match.kits.MatchKit;
import fr.akiramc.practice.match.kits.advanced.AdvancedMatchKit;
import fr.akiramc.practice.match.kits.advanced.power.impl.SimpleRightClickPower;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class NatsuKit extends AdvancedMatchKit {
    public NatsuKit(PracticeEngine practiceEngine) {
        super(practiceEngine, MatchKit.NATSU);

        addPower(new FireDragonRoar(practiceEngine, this));
    }


    private class FireDragonRoar extends SimpleRightClickPower {
        private static final String FIRE_ZONE_METADATA = "hurlement_dragon_feu";
        private static final String ACCELERATED_FIRE_METADATA = "accelerated_fire";

        private final Map<Player, List<Location>> lavaBlocks = new HashMap<>();
        private final Map<Player, List<Location>> fireParticlesBlocks = new HashMap<>();
        private final Map<Player, List<Player>> playersInZone = new HashMap<>();
        private final List<Player> zoneActive = new ArrayList<>();

        public FireDragonRoar(PracticeEngine practiceEngine, AdvancedMatchKit kit) {
            super(practiceEngine, kit);
        }

        @Override
        public String getName() {
            return "Fire Dragon's Roar";
        }

        @Override
        public ChatColor getColor() {
            return ChatColor.GOLD;
        }

        @Override
        public boolean onEnable(EngineMatchPlayer matchPlayer, Player player) {
            Location startLocation = player.getLocation();
            Vector direction = startLocation.getDirection().normalize();
            Vector rightVector = new Vector(-direction.getZ(), 0, direction.getX()).normalize();

            player.playSound(player.getLocation(), Sound.ENDERDRAGON_GROWL, 1f, 1.2f);
            player.getWorld().playSound(player.getLocation(), Sound.GHAST_FIREBALL, 1f, 0.8f);

            List<Location> fireBlocks = new ArrayList<>();
            List<Location> lavaBlocks = new ArrayList<>();
            for (int length = 1; length <= 20; length++) {
                for (int width = -2; width <= 2; width++) {
                    for (int height = 0; height < 5; height++) {
                        Location zoneLoc = startLocation.clone()
                                .add(direction.clone().multiply(length))
                                .add(rightVector.clone().multiply(width))
                                .add(0, height, 0);

                        Block block = zoneLoc.getBlock();

                        boolean isLavaBlock = (length + width + height) % 2 == 0;
                        if (isLavaBlock) {
                            if (!block.getType().isSolid()) {
                                block.setType(Material.STATIONARY_LAVA);
                                block.setMetadata(FIRE_ZONE_METADATA, new FixedMetadataValue(practiceEngine, true));
                                lavaBlocks.add(block.getLocation());
                            }
                        } else {
                            fireBlocks.add(block.getLocation());
                        }
                    }
                }
            }

            this.fireParticlesBlocks.put(player, fireBlocks);
            this.lavaBlocks.put(player, lavaBlocks);
            this.zoneActive.add(player);

            new Scheduler.Builder()
                    .asTimerTask(5)
                    .addTimerCanceller(10 * 20, () -> /*this.clearZone(player)*/System.out.println("t"))
                    .asTask(new ActionRunnable() {
                        @Override
                        public void run() {
                            if (!zoneActive.contains(player)) {
                                cancel();
                                return;
                            }

                            for (Location loc : fireParticlesBlocks.get(player)) {
                                ParticleEffect.FLAME.display(0.2f, 0.2f, 0.2f, 0.1f, 2, loc, 50);
                                ParticleEffect.LAVA.display(0.1f, 0.1f, 0.1f, 0f, 1, loc, 50);
                            }

                            List<Player> tempPlayersInZone = new ArrayList<>();
                            for (Location loc : lavaBlocks) {
                                for (Player nearby : getNearbyPlayers(player, loc, 1)) {
                                    if (!nearby.equals(player)) {
                                        tempPlayersInZone.add(nearby);
                                    }
                                }
                            }
                            for (Location loc : fireBlocks) {
                                for (Player nearby : getNearbyPlayers(player, loc, 1)) {
                                    if (!nearby.equals(player)) {
                                        tempPlayersInZone.add(nearby);
                                    }
                                }
                            }

                            for (Player target : tempPlayersInZone) {
                                target.setMetadata(ACCELERATED_FIRE_METADATA, new FixedMetadataValue(practiceEngine, true));
                            }

                            playersInZone.put(player, tempPlayersInZone);
                        }
                    })
                    .run();
            return true;
        }

        @EventHandler
        public void onPlayerMove(PlayerMoveEvent event) {
            Player player = event.getPlayer();
            if (player.hasMetadata(ACCELERATED_FIRE_METADATA)) {

            }

            if (false/*!zoneActive*/) {
                return;
            }


            // Retirer le metadata si le joueur sort de la zone
            /*if ( && !playersInZone.contains(player.getUniqueId())) {
                player.removeMetadata(ACCELERATED_FIRE_METADATA, plugin);
            }*/
        }

        @EventHandler
        public void onQuit(PlayerQuitEvent event) {
            Player player = event.getPlayer();

            if (lavaBlocks.containsKey(player)) {
                lavaBlocks.get(player).forEach(location -> location.getBlock().setType(Material.AIR));
                fireParticlesBlocks.get(player).forEach(location -> location.getBlock().setType(Material.AIR));
            }
        }
    }
}
