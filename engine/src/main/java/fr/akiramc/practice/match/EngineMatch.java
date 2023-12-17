package fr.akiramc.practice.match;

import fr.akiramc.bukkit.util.SitUtil;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.practice.Practice;
import fr.akiramc.practice.arena.EngineArena;
import fr.akiramc.practice.arena.EngineArenaPosition;
import fr.akiramc.practice.kit.EngineKit;
import fr.akiramc.practice.match.task.MatchTask;
import fr.akiramc.practice.profile.PracticeProfile;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.*;

@Getter
@Setter
public class EngineMatch implements Match {
    private final EngineKit kit;
    private final EngineArena arena;
    private final EngineArenaPosition position;
    private EngineMatchTeam teamA;
    private EngineMatchTeam teamB;

    private final boolean ranked;
    private final boolean isFFA;
    private boolean started = false;

    private boolean finished = false;
    private int startTimer = 5;
    private int duration = 0;
    private long startTime = System.currentTimeMillis();

    private final MatchTask matchTask = new MatchTask(this);
    private final List<MatchPlayer> matchPlayers = new ArrayList<>();

    public EngineMatch(EngineKit kit, EngineArena arena, EngineArenaPosition position, boolean ranked, boolean isFFA) {
        this.kit = kit;
        this.arena = arena;
        this.position = position;
        this.ranked = ranked;
        this.isFFA = isFFA;
    }

    @Override
    public Collection<MatchPlayer> getMatchPlayers() {
        return Collections.unmodifiableCollection(matchPlayers);
    }

    @Override
    public void setTeamA(MatchTeam teamA) {
        this.teamA = (EngineMatchTeam) teamA;
        this.matchPlayers.addAll(teamA.getMatchPlayers());
    }

    @Override
    public void setTeamB(MatchTeam teamB) {
        this.teamB = (EngineMatchTeam) teamB;
        this.matchPlayers.addAll(teamB.getMatchPlayers());
    }

    @Override
    public void start() {
        this.started = true;

        EngineMatchTeam teamA = getTeamA();
        EngineMatchTeam teamB = getTeamB();

        Profile leaderA = API.getProfileHandler().getProfile(teamA.getLeader().getUniqueId());
        Profile leaderB = API.getProfileHandler().getProfile(teamB.getLeader().getUniqueId());

        String base = "Le match contre %s§f sur l'arène §e%s§f a débuté.";
        String teamAMessage = String.format(
                base,
                teamB.getMatchPlayers().size() > 1 ? "l'équipe de " + leaderA.getRanks().getColor() + leaderA.getName() : leaderA.getRanks().getColor() + leaderA.getName() +
                        (this.ranked ? " §favec un ranking de " /*todo get ranking*/ : ""),
                arena.getName()
        );
        String teamBMessage = String.format(
                base,
                teamA.getMatchPlayers().size() > 1 ? "l'équipe de " + leaderB.getRanks().getColor() + leaderB.getName() : leaderB.getRanks().getColor() + leaderB.getName() +
                        (this.ranked ? " §favec un ranking de " /*todo get ranking*/ : ""),
                arena.getName()
        );

        for (MatchPlayer matchPlayer : teamA.getMatchPlayers()) {
            Player player = matchPlayer.getPlayer();

            if (player != null) {
                SitUtil.sit(player, false);
                player.sendMessage(CC.prefix(teamAMessage));
                player.playSound(player.getLocation(), Sound.LEVEL_UP, 1.0F, 1.0F);
            }
        }

        for (MatchPlayer matchPlayer : teamB.getMatchPlayers()) {
            Player player = matchPlayer.getPlayer();

            if (player != null) {
                SitUtil.sit(player, false);
                player.sendMessage(CC.prefix(teamBMessage));
                player.playSound(player.getLocation(), Sound.LEVEL_UP, 1.0F, 1.0F);
            }
        }
    }

    @Override
    public MatchPlayer getMatchPlayer(UUID uniqueId) {
        for (MatchPlayer matchPlayer : matchPlayers) {
            if (matchPlayer.getUniqueId().equals(uniqueId)) {
                return matchPlayer;
            }
        }
        return null;
    }

    @Override
    public void testEnd() {
        if (this.isFFA) {
            this.finished = true;
        } else {
            if (this.teamA.getAlivePlayers().isEmpty() || this.teamB.getAlivePlayers().isEmpty()) {
                this.finished = true;
            }
        }
    }

    @Override
    public void endMatch() {
        Practice.getMatchHandler().removeMatch(this);
        this.matchTask.cancel();
        for (MatchPlayer matchPlayer : this.matchPlayers) {
            PracticeProfile practiceProfile = Practice.getProfileHandler().getProfile(matchPlayer.getUniqueId());
            if (this.equals(practiceProfile.getMatch())) {
                practiceProfile.setMatch(null);
            }
        }
        this.matchTask.cancel();
    }

    public void createStartTask() {
        this.matchTask.start();
    }
}
