package fr.akiramc.practice.tablist;

import com.github.retrooper.packetevents.PacketEvents;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.tablist.listener.TabListener;
import fr.akiramc.practice.tablist.listener.TeamsPacketListener;
import fr.akiramc.practice.tablist.setup.TabLayout;
import fr.akiramc.practice.tablist.thread.TablistThread;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Getter
@Setter
public class TablistHandler {
    private final Map<UUID, TabLayout> layoutMapping = new ConcurrentHashMap<>();

    private final PracticeEngine practiceEngine;

    private TabAdapter adapter;
    private TablistThread thread;

    private boolean hook;
    private long ticks = 40L;

    public TablistHandler(PracticeEngine practiceEngine) {
        this.practiceEngine = practiceEngine;

        PacketEvents.getAPI().getEventManager().registerListener(new TeamsPacketListener(this));
        Bukkit.getPluginManager().registerEvents(new TabListener(this), practiceEngine);
    }

    public void registerAdapter(TabAdapter tabAdapter, long ticks) {
        this.adapter = tabAdapter;

        this.ticks = Math.max(ticks, 40L);
        this.thread = new TablistThread(this);
        this.thread.start();
    }
}