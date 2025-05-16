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
import fr.akiramc.practice.match.kits.MatchKit;
import fr.akiramc.practice.match.task.MatchTask;
import fr.akiramc.practice.match.task.ReplayTask;
import fr.akiramc.practice.profile.EngineProfileHandler;
import fr.akiramc.practice.profile.PracticeProfile;
import fr.akiramc.practice.profile.data.ProfileData;
import fr.akiramc.practice.profile.elo.EloRanking;
import fr.akiramc.practice.replay.MatchReplay;
import fr.akiramc.practice.replay.Replay;
import fr.akiramc.practice.utils.DeathUtils;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.practice.EloRank;
import fr.akiramc.shared.profile.practice.PracticeStatisticData;
import fr.akiramc.shared.util.ObjectDataHelper;
import lombok.Getter;
import lombok.Setter;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.io.IOException;
import java.text.DecimalFormat;
import java.util.*;

@Getter
@Setter
public class EngineMatch implements Match, DataSerializable {
    public static final DecimalFormat HEALTH_FORMAT = new DecimalFormat("#0.0");

    private transient PracticeEngine practiceEngine;

    @SerializedName("_id")
    private UUID uniqueId = UUID.randomUUID();

    private EngineKit kit;
    private EngineArena arena;

    private transient MatchTask matchTask;

    private transient ReplayTask replayTask;

    private transient final List<MatchPlayer> matchPlayers = new ArrayList<>();

    private transient EngineArenaPosition position;
    private transient MatchInteractionData interactionData = new MatchInteractionData(this);

    private transient final List<PracticeProfile> spectators = new ArrayList<>();

    private EngineMatchTeam teamA;
    private EngineMatchTeam teamB;

    private boolean ranked;
    private boolean isFFA;

    private int eloChanges = -1;

    private transient boolean started = false;
    private transient boolean finished = false;
    private transient int startTimer = 5;

    private transient Replay replay;

    private int duration = 0;
    private long startTime = System.currentTimeMillis();

    private boolean nullified = false;
    private UUID manualNullified = null;
    private UUID nullifyPlayer = null;

    private transient MatchReplay replayProcess = null;

    private boolean specialKits = false;

    private boolean selectedBans = false;
    private boolean selectedPicks = false;
    private final List<MatchKit> bannedKits = new ArrayList<>();

    private transient int bestOf;
    private transient int teamAScore = 0;
    private transient int teamBScore = 0;
    private transient boolean randomArena;

    public EngineMatch() {
        this.practiceEngine = PracticeEngine.getInstance();
    }

    public EngineMatch(PracticeEngine practiceEngine, EngineKit kit, EngineArena arena,
                       EngineArenaPosition position, boolean ranked, boolean isFFA) {
        this(practiceEngine, kit, arena, position, ranked, isFFA, 1, false);
    }

    public EngineMatch(PracticeEngine practiceEngine, EngineKit kit, EngineArena arena, EngineArenaPosition position,
                       boolean ranked, boolean isFFA, int bestOf, boolean randomArena) {
        this.practiceEngine = practiceEngine;
        this.kit = kit;
        this.arena = arena;
        this.position = position;
        this.ranked = ranked;
        this.isFFA = isFFA;
        this.matchTask = new MatchTask(practiceEngine, this);
        this.replay = new Replay(getUniqueId(), this);
        this.replayTask = new ReplayTask(practiceEngine, this, replay);
        this.bestOf = bestOf;
        this.randomArena = randomArena;

        if (!kit.getKits().isEmpty()) {
            specialKits = true;
        }
    }

    @Override
    public void writeData(ObjectDataOutput output) throws IOException {
        output.writeLong(uniqueId.getMostSignificantBits());
        output.writeLong(uniqueId.getLeastSignificantBits());

        ObjectDataHelper.writeString(output, kit.getName(false));
        ObjectDataHelper.writeString(output, arena == null ? "$unknown" : arena.getName());

        teamA.writeData(output);
        teamB.writeData(output);

        output.writeBoolean(ranked);
        output.writeInt(eloChanges);
        output.writeBoolean(isFFA);

        output.writeInt(duration);
        output.writeLong(startTime);

        output.writeBoolean(nullified);
        output.writeLong(manualNullified == null ? 0 : manualNullified.getMostSignificantBits());
        output.writeLong(manualNullified == null ? 0 : manualNullified.getLeastSignificantBits());
        output.writeLong(nullifyPlayer == null ? 0 : nullifyPlayer.getMostSignificantBits());
        output.writeLong(nullifyPlayer == null ? 0 : nullifyPlayer.getLeastSignificantBits());
    }

    @Override
    public void readData(ObjectDataInput input) throws IOException {
        this.uniqueId = new UUID(input.readLong(), input.readLong());

        this.kit = practiceEngine.getKitHandler().getKit(ObjectDataHelper.readString(input));
        String arenaName = ObjectDataHelper.readString(input);
        if (arenaName.equals("$unknown")) {
            this.arena = null;
        } else {
            this.arena = practiceEngine.getArenaHandler().getArena(arenaName);
        }

        this.teamA = new EngineMatchTeam(practiceEngine, this);
        this.teamA.readData(input);

        this.teamB = new EngineMatchTeam(practiceEngine, this);
        this.teamB.readData(input);

        this.ranked = input.readBoolean();
        this.eloChanges = input.readInt();
        this.isFFA = input.readBoolean();

        this.duration = input.readInt();
        this.startTime = input.readLong();

        this.nullified = input.readBoolean();
        this.manualNullified = new UUID(input.readLong(), input.readLong());
        if (manualNullified.getLeastSignificantBits() == 0 && manualNullified.getMostSignificantBits() == 0) {
            this.manualNullified = null;
        }
        this.nullifyPlayer = new UUID(input.readLong(), input.readLong());
        if (nullifyPlayer.getLeastSignificantBits() == 0 && nullifyPlayer.getMostSignificantBits() == 0) {
            this.nullifyPlayer = null;
        }
    }

    @Override
    public Collection<MatchPlayer> getMatchPlayers() {
        return Collections.unmodifiableCollection(matchPlayers);
    }

    @Override
    public MatchPlayer getNextMatchPlayer(MatchPlayer matchPlayer) {
        List<MatchPlayer> matchPlayers = new ArrayList<>();
        matchPlayers.addAll(teamA.getMatchPlayers());
        matchPlayers.addAll(teamB.getMatchPlayers());

        int index = matchPlayers.indexOf(matchPlayer);
        if (index == -1) {
            return null;
        }

        if (index + 1 >= matchPlayers.size()) {
            return matchPlayers.getFirst();
        } else {
            return matchPlayers.get(index + 1);
        }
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
            String defaultMessage = "Le match FFA sur l'arène §e" + arena.getFormattedName() + "§f a débuté.";
            teamAMessage = defaultMessage;
            teamBMessage = defaultMessage;
        } else {
            MatchPlayer leaderAPlayer = teamA.getLeader();
            MatchPlayer leaderBPlayer = teamB.getLeader();
            Profile leaderA = API.getProfileHandler().getProfile(leaderAPlayer.getUniqueId());
            Profile leaderB = API.getProfileHandler().getProfile(leaderBPlayer.getUniqueId());
            ProfileData leaderAData = practiceEngine.getProfileHandler().loadProfileData(leaderAPlayer.getUniqueId());
            ProfileData leaderBData = practiceEngine.getProfileHandler().loadProfileData(leaderBPlayer.getUniqueId());

            String base = "Le match contre %s§f sur l'arène §e%s§f a débuté.";
            teamAMessage = getStartMessage(teamB, leaderBPlayer, leaderB, leaderBData, base);
            teamBMessage = getStartMessage(teamA, leaderAPlayer, leaderA, leaderAData, base);
        }

        setupTeam(teamA, teamAMessage);
        setupTeam(teamB, teamBMessage);
    }

    private String getStartMessage(EngineMatchTeam team, MatchPlayer leaderPlayer, Profile leader, ProfileData leaderData, String base) {
        String teamAMessage;
        String color = leader == null ? null : practiceEngine.getProfileHandler().getProfile(leader.getUniqueId()).getNameColor().toString();
        String leaderBFormat = leader == null ? "§7" + leaderPlayer.getName() : color + leader.getDisplayName();
        teamAMessage = String.format(
                base,
                team.getMatchPlayers().size() > 1 ? "l'équipe de " + leaderBFormat :
                        leaderBFormat + (this.ranked ? " §favec un ranking de " + leaderData.getEloFormat(kit) : ""),
                arena.getFormattedName()
        );
        return teamAMessage;
    }

    private void setupTeam(EngineMatchTeam teamB, String teamBMessage) {
        for (MatchPlayer matchPlayer : teamB.getMatchPlayers()) {
            EngineMatchPlayer engineMatchPlayer = (EngineMatchPlayer) matchPlayer;
            Player player = matchPlayer.getPlayer();

            if (player != null) {
                SitUtil.sit(player, false);
                if (engineMatchPlayer.getSelectedKit() != null) {
                    engineMatchPlayer.getSelectedKit().getKit().onStart(matchPlayer, player);
                } else {
                    MatchKit.values()[0].getKit().onStart(matchPlayer, player);
                }
                player.sendMessage(CC.prefix(teamBMessage, CC.AKIRA_PREFIX));
                player.playSound(player.getLocation(), Sound.LEVEL_UP, 1.0F, 1.0F);

                for (MatchPlayer matchPlayer1 : matchPlayers) {
                    Player matchPlayer1Player = matchPlayer1.getPlayer();
                    if (matchPlayer1Player != null) {
                        matchPlayer1Player.hidePlayer(player);
                        matchPlayer1Player.showPlayer(player);
                    }
                }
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

    public MatchTeam getTeam(UUID uniqueId) {
        for (MatchPlayer matchPlayer : teamA.getMatchPlayers()) {
            if (matchPlayer.getUniqueId().equals(uniqueId)) {
                return teamA;
            }
        }

        return teamB;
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
        this.replayTask.cancel();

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

        for (MatchPlayer matchPlayer : this.matchPlayers) {
            PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(matchPlayer.getUniqueId());
            if (practiceProfile != null && this.equals(practiceProfile.getMatch())) {
                practiceProfile.setMatch(null);

                if (!matchPlayer.isDead()) {
                    addSpectator(practiceProfile, true);
                }
            }
        }

        replayTask.run();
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

            for (PracticeProfile spectator : new ArrayList<>(this.spectators)) {
                Player player = spectator.getPlayer();
                if (player != null && spectator.getMatch() == null) {
                    removeSpectator(spectator, false);
                }
            }

            arena.setFree(position, true);
        }, 4 * 20);

        MatchTeam winningTeam = this.getWinningTeam();
        boolean party = this.teamA.getMatchPlayers().size() > 1 || this.teamB.getMatchPlayers().size() > 1;
        if (winningTeam == null) {
            return;
        }

        practiceEngine.getExecutorService().execute(() -> {
            EngineProfileHandler profileHandler = practiceEngine.getProfileHandler();

            ProfileData winnerData;
            ProfileData loserData;
            if (this.ranked) {
                winnerData = profileHandler.loadProfileData(winningTeam.getLeader().getUniqueId());
                loserData = profileHandler.loadProfileData(winningTeam.equals(this.teamA) ?
                        this.teamB.getLeader().getUniqueId() : this.teamA.getLeader().getUniqueId());

                int winnerElo = winnerData.getElo(kit);
                int loserElo = loserData.getElo(kit);
                int eloChanges = practiceEngine.getMatchHandler().getEloChanges(winnerElo, loserElo);

                int winnerGlobalElo = winnerData.getGlobalElo();
                int loserGlobalElo = loserData.getGlobalElo();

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

                EloRanking eloRanking = profileHandler.getEloRankings().get(kit);
                if (eloRanking != null) {
                    eloRanking.onEloChange(winnerData.getUniqueId(), winnerElo, winnerData.getElo(kit));
                    eloRanking.onEloChange(loserData.getUniqueId(), loserElo, loserData.getElo(kit));
                }

                EloRanking globalRanking = profileHandler.getGlobalRanking();
                globalRanking.onEloChange(winnerData.getUniqueId(), winnerGlobalElo, winnerData.getGlobalElo());
                globalRanking.onEloChange(loserData.getUniqueId(), loserGlobalElo, loserData.getGlobalElo());
            } else {
                loserData = null;
                winnerData = null;
            }

            if (isFFA) {
                MatchPlayer winner = winningTeam.getAlivePlayers().getFirst();
                this.broadcast(CC.prefix("§a" + winner.getName() + " §fa gagné le match.", CC.AKIRA_PREFIX));

                this.getTeamA().removeMatchPlayer(winner);
                this.getTeamB().addMatchPlayer(winner);
            } else if (party) {
                this.broadcast(CC.prefix("L'équipe de §a" + winningTeam.getName() + " §fa gagné le match contre l'équipe de §c" +
                        (winningTeam.equals(this.teamA) ? this.teamB.getName() : this.teamA.getName()) + "§f.", CC.AKIRA_PREFIX));
            } else {
                PracticeStatisticData winnerStats = this.ranked ? winnerData.getStatistics(kit) : null;
                PracticeStatisticData loserStats = this.ranked ? loserData.getStatistics(kit) : null;
                String winnerEloString = this.ranked ? " (" + winnerStats.getElo() + (winnerStats.isUpRankMatch() ? "*" : "") + ") " +
                        "(+" + eloChanges + ")" : "";
                String loserEloString = this.ranked ? " (" + loserStats.getElo() + (loserStats.isDownRankMatch() ? "*" : "") + ") " +
                        "(-" + eloChanges + ")" : "";
                this.broadcast(CC.prefix("§a" + winningTeam.getLeader().getName() + winnerEloString + " §fa gagné le match contre §c" +
                                (winningTeam.equals(this.teamA) ? this.teamB.getLeader().getName() : this.teamA.getLeader().getName()) + loserEloString + "§f.",
                        CC.AKIRA_PREFIX));
            }

            practiceEngine.getMatchHandler().saveMatch(this);
            practiceEngine.getReplayHandler().saveReplay(replay);
            for (MatchPlayer matchPlayer : matchPlayers) {
                profileHandler.loadProfileData(matchPlayer.getUniqueId(), profileData -> {
                    profileData.setPlayTime(profileData.getPlayTime() + (this.duration * 1000L));
                    profileHandler.saveProfileData(profileData);
                });
            }

            TextComponent textComponent = new TextComponent(CC.prefix("Un §erésumé§f du match est disponible. §e[§6≡ §eRésumé]", CC.AKIRA_PREFIX));
            textComponent.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/match " + this.uniqueId.toString()));
            this.broadcast(textComponent);

            bestOfLock:
            if (bestOf > 1) {
                if (winningTeam == teamA) {
                    teamAScore++;
                } else {
                    teamBScore++;
                }

                int winsNeeded = (int) Math.ceil(bestOf / 2.0);
                boolean teamAWon = teamAScore >= winsNeeded;
                boolean teamBWon = teamBScore >= winsNeeded;

                String teamAColor = teamAWon ? "§6" : teamBWon ? "§7" : (winningTeam == teamA ? "§a" : "§c");
                String teamBColor = teamBWon ? "§6" : teamAWon ? "§7" : (winningTeam == teamB ? "§a" : "§c");
                String teamADisplay = teamAColor + teamA.getName() + " §8[" + teamAColor + teamAScore + "§8]";
                String teamBDisplay = "§8[" + teamBColor + teamBScore + "§8] " + teamBColor + teamB.getName();
                this.broadcast(CC.prefix("§fScore : " + teamADisplay + " §7- " + teamBDisplay, CC.AKIRA_PREFIX));

                if (teamAScore >= winsNeeded || teamBScore >= winsNeeded) {
                    break bestOfLock;
                }

                Bukkit.getScheduler().runTaskLater(practiceEngine, () -> {
                    EngineArenaPosition arenaPosition = arena.getFreePosition();
                    if (arenaPosition == null) {
                        this.broadcast(CC.prefix("§cIl n'y a plus de place dans cette arène, le best of ne peut pas continuer", CC.AKIRA_PREFIX));
                        return;
                    }

                    List<MatchPlayer> teamAValidPlayers = teamA.getMatchPlayers().stream()
                            .filter(matchPlayer -> matchPlayer.getProfile().getMatch() == null)
                            .filter(matchPlayer -> matchPlayer.getProfile() != null && matchPlayer.getProfile().getPlayer() != null)
                            .toList();
                    List<MatchPlayer> teamBValidPlayers = teamB.getMatchPlayers().stream()
                            .filter(matchPlayer -> matchPlayer.getProfile().getMatch() == null)
                            .filter(matchPlayer -> matchPlayer.getProfile() != null && matchPlayer.getProfile().getPlayer() != null)
                            .toList();
                    if (teamAValidPlayers.isEmpty() || teamBValidPlayers.isEmpty()) {
                        this.broadcast(CC.prefix("§cUn des deux équipes n'a plus de joueurs, le best of ne peut pas continuer", CC.AKIRA_PREFIX));
                        return;
                    }

                    EngineArena randomArena =  practiceEngine.getArenaHandler().getRandomArena(kit);
                    EngineArenaPosition randomArenaPosition = randomArena.getFreePosition();

                    EngineMatch newMatch = new EngineMatch(practiceEngine, kit, randomArena, randomArenaPosition, ranked, isFFA, bestOf, this.randomArena);
                    newMatch.setTeamAScore(teamAScore);
                    newMatch.setTeamBScore(teamBScore);

                    EngineMatchTeam teamA = new EngineMatchTeam(practiceEngine, newMatch, this.teamA.getName());
                    for (MatchPlayer matchPlayer : teamAValidPlayers) {
                        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(matchPlayer.getUniqueId());
                        if (practiceProfile.isSpectating()) {
                            practiceProfile.getSpectatingMatch().removeSpectator(practiceProfile, false);
                        }

                        teamA.addMatchPlayer(new EngineMatchPlayer(practiceEngine, newMatch, teamA, matchPlayer.getName(), matchPlayer.getUniqueId()));
                    }
                    newMatch.setTeamA(teamA);

                    EngineMatchTeam teamB = new EngineMatchTeam(practiceEngine, newMatch, this.teamB.getName());
                    for (MatchPlayer matchPlayer : teamBValidPlayers) {
                        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(matchPlayer.getUniqueId());
                        if (practiceProfile.isSpectating()) {
                            practiceProfile.getSpectatingMatch().removeSpectator(practiceProfile, false);
                        }

                        teamB.addMatchPlayer(new EngineMatchPlayer(practiceEngine, newMatch, teamB, matchPlayer.getName(), matchPlayer.getUniqueId()));
                    }
                    newMatch.setTeamB(teamB);

                    newMatch.createStartTask();
                }, 3 * 20);
            }
        });
        this.interactionData.endMatch();
    }

    @Override
    public void broadcast(String text) {
        for (MatchPlayer matchPlayer : this.matchPlayers) {
            Player player = matchPlayer.getPlayer();
            if (player != null) {
                player.sendMessage(text);
            }
        }

        for (PracticeProfile spectator : this.spectators) {
            if (this.matchPlayers.stream().anyMatch(matchPlayer -> matchPlayer.getUniqueId().equals(spectator.getUniqueId()))) {
                continue;
            }

            Player player = spectator.getPlayer();
            if (player != null) {
                player.sendMessage(text);
            }
        }
    }

    @Override
    public void broadcast(TextComponent text) {
        List<UUID> alreadySent = new ArrayList<>();
        for (MatchPlayer matchPlayer : this.matchPlayers) {
            Player player = matchPlayer.getPlayer();
            if (player != null) {
                player.spigot().sendMessage(text);
                alreadySent.add(matchPlayer.getUniqueId());
            }
        }

        for (PracticeProfile spectator : this.spectators) {
            Player player = spectator.getPlayer();
            if (player != null && !alreadySent.contains(spectator.getUniqueId())) {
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
        this.replayTask.start();
    }

    @Override
    public void sendDeathMessage(MatchPlayer matchPlayer, Player player, Player killer) {
        List<UUID> alreadySent = new ArrayList<>();
        for (MatchPlayer otherMatchPlayer : this.matchPlayers) {
            MatchTeam team = otherMatchPlayer.getTeam();

            Player otherPlayer = otherMatchPlayer.getPlayer();
            if (otherPlayer == null) {
                continue;
            }

            otherPlayer.sendMessage(getDeathMessage(matchPlayer, player, killer, matchPlayer.getTeam().equals(team) ? "§c" : "§a"));
            alreadySent.add(otherMatchPlayer.getUniqueId());
        }

        for (PracticeProfile spectator : this.spectators) {
            Player otherPlayer = spectator.getPlayer();
            if (otherPlayer == null || alreadySent.contains(spectator.getUniqueId())) {
                continue;
            }

            String color = matchPlayer.getTeam().equals(teamA) ? "§c" : "§a";
            otherPlayer.sendMessage(getDeathMessage(matchPlayer, player, killer, color));
        }
    }

    private String getDeathMessage(MatchPlayer matchPlayer, Player player, Player killer, String teamColor) {
        String deathReason = DeathUtils.getDeathMessage(player);

        StringBuilder message = new StringBuilder(CC.prefix(teamColor + matchPlayer.getName() + " §f" + deathReason, CC.AKIRA_PREFIX));
        if (killer != null) {
            message.append(" par ").append(teamColor.equals("§c") ? "§a" : "§c").append(killer.getName())
                    .append(" §8(§c").append(HEALTH_FORMAT.format(killer.getHealth() / 2D)).append("§c❤§8)");
        }

        return message.toString();
    }

    @Override
    public String getId() {
        return this.uniqueId.toString().substring(0, 6);
    }

    @Override
    public void addSpectator(PracticeProfile spectator) {
        addSpectator(spectator, false);
    }

    public void addSpectator(PracticeProfile spectator, boolean noAction) {
        Player player = spectator.getPlayer();
        if (player != null) {
            this.spectators.add(spectator);
            spectator.setSpectatingMatch(this);

            player.setAllowFlight(true);
            player.setFlying(true);

            if (!noAction) {
                boolean teleported = false;
                for (MatchPlayer matchPlayer : this.getMatchPlayers()) {
                    Player matchPlayerPlayer = matchPlayer.getPlayer();
                    if (matchPlayerPlayer != null && !matchPlayer.isDead()) {
                        player.teleport(matchPlayerPlayer);
                        teleported = true;
                        break;
                    }
                }

                if (!teleported) {
                    player.teleport(position.getCenter().clone().add(0, 1, 0));
                }
                spectator.refreshInventory();
            } else {
                spectator.getBukkitPlayer().clearInventory();
                player.setFlySpeed(0.1f);
            }

            for (MatchPlayer matchPlayer : this.getMatchPlayers()) {
                Player matchPlayerPlayer = matchPlayer.getPlayer();
                if (matchPlayerPlayer != null && !matchPlayer.isDead()) {
                    matchPlayerPlayer.hidePlayer(player);
                }
            }

            Bukkit.getScheduler().runTaskLater(practiceEngine, () -> {
                for (PracticeProfile practiceProfile : this.getSpectators()) {
                    Player otherPlayer = practiceProfile.getPlayer();
                    if (otherPlayer != null) {
                        player.showPlayer(otherPlayer);
                        otherPlayer.showPlayer(player);
                    }
                }
            }, 1);

            if (!noAction) {
                spectator.clearQueues();
                spectator.setLastDuelUniqueId(null);
                spectator.setLastDuelKit(null);
                spectator.getLastQueueKits().clear();
            }

            player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, Integer.MAX_VALUE, 0, false, false));
        }
    }

    @Override
    public void removeSpectator(PracticeProfile spectator, boolean newMatch) {
        this.spectators.remove(spectator);
        spectator.setSpectatingMatch(null);

        Player player = spectator.getPlayer();
        if (player != null) {
            player.setAllowFlight(false);

            if (!newMatch) {
                spectator.teleportToSpawn();
                spectator.refreshInventory();

                Bukkit.getOnlinePlayers().forEach(onlinePlayer -> onlinePlayer.showPlayer(player));
            }
        }

        if (replayProcess != null) {
            replayProcess.cancel(true);
        }
    }
}
