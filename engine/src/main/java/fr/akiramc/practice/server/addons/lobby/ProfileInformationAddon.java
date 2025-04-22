package fr.akiramc.practice.server.addons.lobby;

import fr.akiramc.bukkit.scoreboard.sidebar.Sidebar;
import fr.akiramc.bukkit.scoreboard.sidebar.SidebarAddon;
import fr.akiramc.bukkit.scoreboard.sidebar.entries.SidebarEntry;
import fr.akiramc.practice.PracticeEngine;

import java.util.Arrays;
import java.util.List;

public class ProfileInformationAddon extends SidebarAddon {
    private final PracticeEngine practiceEngine;

    public ProfileInformationAddon(PracticeEngine practiceEngine) {
        super(practiceEngine, "profile-information");

        this.practiceEngine = practiceEngine;
    }

    @Override
    public Iterable<? extends SidebarEntry> registerEntries(Sidebar sidebar, List<SidebarEntry> currentEntries) {
        return Arrays.asList();
    }
}
