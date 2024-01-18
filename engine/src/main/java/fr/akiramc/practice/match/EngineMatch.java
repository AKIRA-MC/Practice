package fr.akiramc.practice.match;

import com.google.gson.annotations.SerializedName;
import com.hazelcast.nio.ObjectDataInput;
import com.hazelcast.nio.ObjectDataOutput;
import com.hazelcast.nio.serialization.DataSerializable;
import fr.akiramc.bukkit.util.SitUtil;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.arena.EngineArena;
import fr.akiramc.practice.arena.EngineArenaPosition;
import fr.akiramc.practice.kit.EngineKit;
import fr.akiramc.practice.match.data.MatchInteractionData;
import fr.akiramc.practice.match.task.MatchTask;
import fr.akiramc.practice.profile.PracticeProfile;
import fr.akiramc.practice.profile.ProfileHandler;
import fr.akiramc.practice.profile.data.ProfileData;
import fr.akiramc.practice.profile.data.statistics.EloRank;
import fr.akiramc.practice.profile.data.statistics.RankedStatisticData;
import fr.akiramc.practice.utils.DeathUtils;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.util.ObjectDataHelper;
import lombok.Getter;
import lombok.Setter;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.io.IOException;
import java.text.DecimalFormat;
import java.util.*;

@Getter
@Setter
public class EngineMatch implements Match, DataSerializable {
    public static final DecimalFormat HEALTH_FORMAT = new DecimalFormat("##.#");

    private transient PracticeEngine practiceEngine;

    @SerializedName("_id")
    private UUID uniqueId = UUID.randomUUID();

    private EngineKit kit;
    private EngineArena arena;

    private transient MatchTask matchTask;
    private transient final List<MatchPlayer> matchPlayers = new ArrayList<>();

    private transient EngineArenaPosition position;
    private transient MatchInteractionData interactionData = new MatchInteractionData(this);

    private EngineMatchTeam teamA;
    private EngineMatchTeam teamB;

    private boolean ranked;
    private int eloChanges = -1;
    private boolean isFFA;

    private transient boolean started = false;
    private transient boolean finished = false;
    private transient int startTimer = 5;

    private int duration = 0;
    private long startTime = System.currentTimeMillis();

    public EngineMatch() {
        this.practiceEngine = PracticeEngine.getInstance();
    }

    public EngineMatch(PracticeEngine practiceEngine, EngineKit kit, EngineArena arena,
                       EngineArenaPosition position, boolean ranked, boolean isFFA) {
        this.practiceEngine = practiceEngine;
        this.kit = kit;
        this.arena = arena;
        this.position = position;
        this.ranked = ranked;
        this.isFFA = isFFA;
        this.matchTask = new MatchTask(practiceEngine, this);
    }

    @Override
    public void writeData(ObjectDataOutput output) throws IOException {
        output.writeLong(uniqueId.getMostSignificantBits());
        output.writeLong(uniqueId.getLeastSignificantBits());

        ObjectDataHelper.writeString(output, kit.getName());
        ObjectDataHelper.writeString(output, arena.getName());

        teamA.writeData(output);
        teamB.writeData(output);

        output.writeBoolean(ranked);
        output.writeBoolean(isFFA);

        output.writeInt(duration);
        output.writeLong(startTime);
    }

    @Override
    public void readData(ObjectDataInput input) throws IOException {
        this.uniqueId = new UUID(input.readLong(), input.readLong());

        this.kit = practiceEngine.getKitHandler().getKit(ObjectDataHelper.readString(input));
        this.arena = practiceEngine.getArenaHandler().getArena(ObjectDataHelper.readString(input));

        this.teamA = new EngineMatchTeam(practiceEngine, this);
        this.teamA.readData(input);

        this.teamB = new EngineMatchTeam(practiceEngine, this);
        this.teamB.readData(input);

        this.ranked = input.readBoolean();
        this.isFFA = input.readBoolean();

        this.duration = input.readInt();
        this.startTime = input.readLong();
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

        String teamAMessage;
        String teamBMessage;
        if (isFFA) {
            teamAMessage = "Le match FFA sur l'arène §e" + arena.getName() + "§f a débuté.";
            teamBMessage = "Le match FFA sur l'arène §e" + arena.getName() + "§f a débuté.";
        } else {
            MatchPlayer leaderAPlayer = teamA.getLeader();
            MatchPlayer leaderBPlayer = teamB.getLeader();
            Profile leaderA = API.getProfileHandler().getProfile(leaderAPlayer.getUniqueId());
            Profile leaderB = API.getProfileHandler().getProfile(leaderBPlayer.getUniqueId());
            ProfileData leaderAData = practiceEngine.getProfileHandler().loadProfileData(leaderAPlayer.getUniqueId());
            ProfileData leaderBData = practiceEngine.getProfileHandler().loadProfileData(leaderBPlayer.getUniqueId());

            String base = "Le match contre %s§f sur l'arène §e%s§f a débuté.";

            String leaderBFormat = leaderB == null ? "§7" + leaderBPlayer : leaderB.getRanks().getColor() + leaderB.getName();
            teamAMessage = String.format(
                    base,
                    teamB.getMatchPlayers().size() > 1 ? "l'équipe de " + leaderBFormat :
                            leaderBFormat + (this.ranked ? " §favec un ranking de " + leaderBData.getEloFormat(kit) : ""),
                    arena.getName()
            );

            String leaderAFormat = leaderA == null ? "§7" + leaderAPlayer : leaderA.getRanks().getColor() + leaderA.getName();
            teamBMessage = String.format(
                    base,
                    teamA.getMatchPlayers().size() > 1 ? "l'équipe de " + leaderAFormat :
                            leaderAFormat + (this.ranked ? " §favec un ranking de " + leaderAData.getEloFormat(kit) : ""),
                    arena.getName()
            );
        }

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
            if (this.teamA.getAlivePlayers().size() == 1) {
                this.finished = true;
            }
        } else {
            if (this.teamA.getAlivePlayers().isEmpty() || this.teamB.getAlivePlayers().isEmpty()) {
                this.finished = true;
            }
        }
    }

    @Override
    public void endMatch() {
        practiceEngine.getMatchHandler().removeMatch(this);
        this.matchTask.cancel();

        for (MatchPlayer matchPlayer : this.matchPlayers) {
            PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(matchPlayer.getUniqueId());
            if (practiceProfile != null && this.equals(practiceProfile.getMatch())) {
                practiceProfile.setMatch(null);
            }
        }

        for (MatchPlayer matchPlayer : this.getMatchPlayers()) {
            Player player = matchPlayer.getPlayer();

            if (player != null && !matchPlayer.isDead()) {
                matchPlayer.setDeathInventory(player.getInventory().getContents());
                matchPlayer.setDeathArmor(player.getInventory().getArmorContents());
                matchPlayer.setDeathHealth((int) player.getHealth());
                matchPlayer.setFoodLevel(player.getFoodLevel());
                matchPlayer.setPotionEffects(new ArrayList<>(player.getActivePotionEffects()));
            }
        }

        Bukkit.getScheduler().runTaskLater(practiceEngine, () -> {
            for (MatchPlayer matchPlayer : this.getMatchPlayers()) {
                Player player = matchPlayer.getPlayer();

                if (player != null && !matchPlayer.isDead()) {
                    PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());

                    if (practiceProfile.isInLobby()) {
                        practiceProfile.refreshInventory();
                        practiceProfile.teleportToSpawn();
                    }
                }
            }
        }, 4 * 20);

        MatchTeam winningTeam = this.getWinningTeam();
        boolean party = this.teamA.getMatchPlayers().size() > 1 || this.teamB.getMatchPlayers().size() > 1;
        if (winningTeam == null) {
            return;
        }

        API.getExecutorService().execute(() -> {
            ProfileHandler profileHandler = practiceEngine.getProfileHandler();
            ProfileData winnerData = profileHandler.loadProfileData(winningTeam.getLeader().getUniqueId());
            ProfileData loserData = profileHandler.loadProfileData(winningTeam.equals(this.teamA) ?
                    this.teamB.getLeader().getUniqueId() : this.teamA.getLeader().getUniqueId());

            int eloChanges = practiceEngine.getMatchHandler().getEloChanges(winnerData.getElo(kit), loserData.getElo(kit));
            if (this.ranked) {
                this.eloChanges = eloChanges;
                int elo = winnerData.getElo(kit);
                int highestElo = winnerData.getStatistics(kit).getHighestElo();
                if (winnerData.getStatistics(kit).isUpRankMatch() && elo >= highestElo) {
                    Bukkit.getScheduler().runTaskLater(practiceEngine, () -> {
                        Player winner = Bukkit.getPlayer(winnerData.getUniqueId());
                        if (winner != null) {
                            EloRank eloRank = EloRank.getRank(winnerData.getElo(kit) + 1);
                            practiceEngine.getProfileHandler().getProfile(winner).createUpRankAnimation(eloRank, winner);
                        }
                    }, 4 * 20);
                }
                winnerData.onWin(this, eloChanges);
                loserData.onLose(this, eloChanges);
                profileHandler.saveProfileData(winnerData);
                profileHandler.saveProfileData(loserData);
            }

            if (isFFA) {
                MatchPlayer winner = winningTeam.getAlivePlayers().get(0);
                this.broadcast(CC.prefix("§a" + winner.getName() + " §fa gagné le match."));

                this.getTeamA().removeMatchPlayer(winner);
                this.getTeamB().addMatchPlayer(winner);
            } else if (party) {
                this.broadcast(CC.prefix("L'équipe de §a" + winningTeam.getName() + " §fa gagné le match contre l'équipe de §c" +
                        (winningTeam.equals(this.teamA) ? this.teamB.getName() : this.teamA.getName()) + "§f."));
            } else {
                RankedStatisticData winnerStats = winnerData.getStatistics(kit);
                RankedStatisticData loserStats = loserData.getStatistics(kit);
                String winnerEloString = this.ranked ? " (" + winnerStats.getElo() + (winnerStats.isUpRankMatch() ? "*" : "") + ") " +
                        "(+" + eloChanges + ")" : "";
                String loserEloString = this.ranked ? " (" + loserStats.getElo() + (loserStats.isDownRankMatch() ? "*" : "") + ") " +
                        "(-" + eloChanges + ")" : "";
                this.broadcast(CC.prefix("§a" + winningTeam.getLeader().getName() + winnerEloString + " §fa gagné le match contre §c" +
                        (winningTeam.equals(this.teamA) ? this.teamB.getLeader().getName() : this.teamA.getLeader().getName()) + loserEloString + "§f."));
            }

            practiceEngine.getMatchHandler().saveMatch(this);
            for (MatchPlayer matchPlayer : matchPlayers) {
                profileHandler.loadProfileData(matchPlayer.getUniqueId(), profileData -> {
                    profileData.addPlayedMatch(this.uniqueId);
                    profileHandler.saveProfileData(profileData);
                });
            }

            TextComponent textComponent = new TextComponent(CC.prefix("Un §erésumé§f du match est disponible. §e[§6≡ §eRésumé]"));
            textComponent.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/match " + this.uniqueId.toString()));
            this.broadcast(textComponent);

            this.interactionData.endMatch();
        });
    }

    @Override
    public void broadcast(String text) {
        for (MatchPlayer matchPlayer : this.matchPlayers) {
            Player player = matchPlayer.getPlayer();
            if (player != null) {
                player.sendMessage(text);
            }
        }
    }

    @Override
    public void broadcast(TextComponent text) {
        for (MatchPlayer matchPlayer : this.matchPlayers) {
            Player player = matchPlayer.getPlayer();
            if (player != null) {
                player.spigot().sendMessage(text);
            }
        }
    }

    @Override
    public MatchTeam getWinningTeam() {
        if (this.teamA.getAlivePlayers().isEmpty()) {
            return this.teamB;
        } else if (this.teamB.getAlivePlayers().isEmpty()) {
            return this.teamA;
        } else {
            return null;
        }
    }

    @Override
    public MatchTeam getLosingTeam() {
        if (this.teamA.getAlivePlayers().isEmpty()) {
            return this.teamA;
        } else if (this.teamB.getAlivePlayers().isEmpty()) {
            return this.teamB;
        } else {
            return null;
        }
    }

    public void createStartTask() {
        this.matchTask.start();
    }

    @Override
    public void sendDeathMessage(MatchPlayer matchPlayer, Player player, Player killer) {
        String deathReason = DeathUtils.getDeathMessage(player);

        for (MatchPlayer otherMatchPlayer : this.matchPlayers) {
            MatchTeam team = otherMatchPlayer.getTeam();

            Player otherPlayer = otherMatchPlayer.getPlayer();
            if (otherPlayer == null) {
                continue;
            }
            StringBuilder message = new StringBuilder(CC.prefix((matchPlayer.getTeam().equals(team) ? "§a" : "§c") +
                    matchPlayer.getName() + " §f" + deathReason));
            if (killer != null) {
                message.append(" par ").append(matchPlayer.getTeam().equals(team) ? "§c" : "§a").append(killer.getName())
                        .append(" §8(§c").append(HEALTH_FORMAT.format(killer.getHealth() / 2D)).append("§4❤§8)");
            }
            otherPlayer.sendMessage(message.toString());
        }
    }

    @Override
    public String getId() {
        return this.uniqueId.toString().substring(0, 6);
    }
}
