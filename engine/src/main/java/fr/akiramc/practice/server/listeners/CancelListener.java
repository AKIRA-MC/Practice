package fr.akiramc.practice.server.listeners;

import fr.akiramc.practice.PracticeEngine;
import lombok.RequiredArgsConstructor;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockFadeEvent;
import org.bukkit.event.block.BlockFormEvent;
import org.bukkit.event.block.LeavesDecayEvent;
import org.bukkit.event.entity.EntityChangeBlockEvent;

@RequiredArgsConstructor
public class CancelListener implements Listener {
    private final PracticeEngine practiceEngine;

    @EventHandler
    public void onFade(BlockFadeEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void onForm(BlockFormEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void onDecay(LeavesDecayEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void onFall(EntityChangeBlockEvent event) {
        event.setCancelled(true);
    }
}
