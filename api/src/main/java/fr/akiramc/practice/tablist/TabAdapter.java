package fr.akiramc.practice.tablist;

import org.bukkit.entity.Player;

import java.util.List;

public interface TabAdapter {
    List<TabEntry> getLines(Player player);
}