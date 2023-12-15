package fr.akiramc.practice.match.task;

import fr.akiramc.bukkit.util.SitUtil;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.practice.Practice;
import fr.akiramc.practice.match.EngineMatch;
import fr.akiramc.practice.match.EngineMatchTeam;
import fr.akiramc.practice.match.MatchPlayer;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class MatchTask extends BukkitRunnable {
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
            if (match.getDuration() == 5) {
                match.start();
                return;
            }

            for (MatchPlayer matchPlayer : match.getMatchPlayers()) {
                Player player = matchPlayer.getPlayer();
                player.sendMessage(CC.prefix("§7Le match commence dans §e" + (5 - match.getDuration()) + " §fsecondes."));
            }
        }

        match.setDuration(match.getDuration() - 1);
    }
}
