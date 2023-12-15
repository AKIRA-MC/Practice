package fr.akiramc.practice.match.task;

import fr.akiramc.bukkit.util.SitUtil;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.nms.Title;
import fr.akiramc.practice.Practice;
import fr.akiramc.practice.match.EngineMatch;
import fr.akiramc.practice.match.EngineMatchTeam;
import fr.akiramc.practice.match.MatchPlayer;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Map;

public class MatchTask extends BukkitRunnable {
    public static Map<Integer, String> NUMBER_FORMAT = Map.of(
            5, "§a➎",
            4, "§a➍",
            3, "§e➌",
            2, "§6➋",
            1, "§c➊",
            0, "§a§l✔"
    );

    private final EngineMatch match;

    public MatchTask(EngineMatch match) {
        this.match = match;
    }

    public void start() {
        EngineMatchTeam teamA = match.getTeamA();
        EngineMatchTeam teamB = match.getTeamB();

        for (MatchPlayer matchPlayer : teamA.getMatchPlayers()) {
            Player player = matchPlayer.getPlayer();
            player.teleport(match.getPosition().getSpawn1());
            SitUtil.sit(player, true);
        }

        for (MatchPlayer matchPlayer : teamB.getMatchPlayers()) {
            Player player = matchPlayer.getPlayer();
            player.teleport(match.getPosition().getSpawn2());
            SitUtil.sit(player, true);
        }

        this.runTaskTimer(Practice.getPlugin(), 0L, 20L);
    }

    @Override
    public void run() {
        if (!match.isStarted()) {
            for (MatchPlayer matchPlayer : match.getMatchPlayers()) {
                Player player = matchPlayer.getPlayer();

                if (player != null) {
                    Title.sendTitle(player, 0, 30, 0, NUMBER_FORMAT.getOrDefault(match.getStartTimer(), ""), "");
                }
            }

            if (match.getStartTimer() == 0) {
                match.start();
                return;
            }

            match.setStartTimer(match.getStartTimer() - 1);
            return;
        }

        match.setDuration(match.getDuration() + 1);
    }
}
