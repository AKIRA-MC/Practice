package fr.akiramc.practice.utils;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.event.PacketListenerAbstract;
import com.github.retrooper.packetevents.event.PacketListenerPriority;
import com.github.retrooper.packetevents.event.PacketSendEvent;
import com.github.retrooper.packetevents.netty.buffer.ByteBufHelper;
import com.github.retrooper.packetevents.protocol.packettype.PacketTypeCommon;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class PacketLogger extends PacketListenerAbstract {

    private final JavaPlugin plugin;

    // Map from Player UUID to packet count
    private final Map<UUID, AtomicInteger> packetCounts = new ConcurrentHashMap<>();

    // Map from Player UUID to total packet size
    private final Map<UUID, AtomicInteger> packetSizes = new ConcurrentHashMap<>();

    // Map from PacketType to count
    private final Map<PacketTypeCommon, AtomicInteger> packetTypeCounts = new ConcurrentHashMap<>();

    public PacketLogger(JavaPlugin plugin) {
        super(PacketListenerPriority.NORMAL);
        this.plugin = plugin;
        startLoggingTask();
        PacketEvents.getAPI().getEventManager().registerListener(this);
    }

    @Override
    public void onPacketSend(PacketSendEvent event) {
        Player bukkitPlayer = event.getPlayer();
        if (bukkitPlayer != null) {
            UUID uuid = bukkitPlayer.getUniqueId();
            packetCounts.computeIfAbsent(uuid, k -> new AtomicInteger()).incrementAndGet();

            int size = ByteBufHelper.copyBytes(event.getByteBuf()).length;
            packetSizes.computeIfAbsent(uuid, k -> new AtomicInteger()).addAndGet(size);
        }

        PacketTypeCommon packetType = event.getPacketType();
        packetTypeCounts.computeIfAbsent(packetType, k -> new AtomicInteger()).incrementAndGet();
    }

    private void startLoggingTask() {
        new BukkitRunnable() {
            @Override
            public void run() {
                logPacketData();
                resetData();
            }
        }.runTaskTimer(plugin, 20L, 20L); // Run every second (20 ticks)
    }

    private void logPacketData() {
        int totalPackets = packetCounts.values().stream().mapToInt(AtomicInteger::get).sum();
        int totalSize = packetSizes.values().stream().mapToInt(AtomicInteger::get).sum();

        Bukkit.getLogger().info("Total packets sent in the last second: " + totalPackets);
        Bukkit.getLogger().info("Total packet size: " + totalSize + " bytes");

        // Get top 3 most sent packets
        List<Map.Entry<PacketTypeCommon, AtomicInteger>> sortedPacketTypes = new ArrayList<>(packetTypeCounts.entrySet());
        sortedPacketTypes.sort((a, b) -> Integer.compare(b.getValue().get(), a.getValue().get()));

        Bukkit.getLogger().info("Top 3 most sent packets:");
        for (int i = 0; i < Math.min(3, sortedPacketTypes.size()); i++) {
            Map.Entry<PacketTypeCommon, AtomicInteger> entry = sortedPacketTypes.get(i);
            Bukkit.getLogger().info((i + 1) + ". " + entry.getKey().getName() + " - " + entry.getValue().get());
        }
    }

    private void resetData() {
        packetCounts.clear();
        packetSizes.clear();
        packetTypeCounts.clear();
    }
}
