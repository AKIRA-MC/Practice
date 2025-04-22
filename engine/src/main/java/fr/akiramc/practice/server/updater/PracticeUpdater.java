package fr.akiramc.practice.server.updater;

import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.shared.API;
import fr.akiramc.shared.server.ServerData;
import fr.akiramc.shared.server.ServerType;
import fr.akiramc.shared.server.ServerUpdater;
import fr.akiramc.shared.server.bukkit.BukkitServerType;
import org.bukkit.Bukkit;

public class PracticeUpdater implements ServerUpdater {
    private final PracticeEngine practiceEngine;

    public PracticeUpdater(PracticeEngine practiceEngine) {
        this.practiceEngine = practiceEngine;
    }

    @Override
    public ServerData updateServer() {
        return API.getServerHandler().createPracticeServerData(
                getServerId(Bukkit.getIp(), Bukkit.getPort()),
                "Practice",
                SERVER_ID,
                ServerType.BUKKIT,
                Bukkit.getPort(),
                Bukkit.getOnlinePlayers().size(),
                150,
                System.currentTimeMillis(),
                FIRST_UPDATE,
                BukkitServerType.PRACTICE
        );
    }
}
