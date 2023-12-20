package fr.akiramc.practice.match;

import com.google.gson.annotations.SerializedName;
import com.hazelcast.nio.ObjectDataInput;
import com.hazelcast.nio.ObjectDataOutput;
import com.hazelcast.nio.serialization.DataSerializable;
import fr.akiramc.bukkit.util.SitUtil;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.practice.Practice;
import fr.akiramc.practice.arena.EngineArena;
import fr.akiramc.practice.arena.EngineArenaPosition;
import fr.akiramc.practice.kit.EngineKit;
import fr.akiramc.practice.match.data.MatchInteractionData;
import fr.akiramc.practice.match.task.MatchTask;
import fr.akiramc.practice.profile.PracticeProfile;
import fr.akiramc.practice.profile.ProfileHandler;
import fr.akiramc.practice.utils.DeathUtils;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.util.ObjectDataHelper;
import lombok.Getter;
import lombok.NoArgsConstructor;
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
@NoArgsConstructor
public class EngineMatch implements Match, DataSerializable {
    public static final DecimalFormat HEALTH_FORMAT = new DecimalFormat("##.#");
    private transient final MatchTask matchTask = new MatchTask(this);
    private transient final List<MatchPlayer> matchPlayers = new ArrayList<>();
    @SerializedName("_id")
    private UUID uniqueId = UUID.randomUUID();
    private EngineKit kit;
    private EngineArena arena;
    private transient EngineArenaPosition position;
    private transient MatchInteractionData interactionData = new MatchInteractionData();
    private EngineMatchTeam teamA;
    private EngineMatchTeam teamB;
    private boolean ranked;
    private boolean isFFA;
    private transient boolean started = false;
    private transient boolean finished = false;
    private transient int startTimer = 5;
    private int duration = 0;
    private long startTime = System.currentTimeMillis();

    public EngineMatch(EngineKit kit, EngineArena arena, EngineArenaPosition position, boolean ranked, boolean isFFA) {
        this.kit = kit;
        this.arena = arena;
        this.position = position;
        this.ranked = ranked;
        this.isFFA = isFFA;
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

        this.kit = (EngineKit) Practice.getKitHandler().getKit(ObjectDataHelper.readString(input));
        this.arena = (EngineArena) Practice.getArenaHandler().getArena(ObjectDataHelper.readString(input));

        this.teamA = new EngineMatchTeam(this);
        this.teamA.readData(input);

        this.teamB = new EngineMatchTeam(this);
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

        Profile leaderA = API.getProfileHandler().getProfile(teamA.getLeader().getUniqueId());
        Profile leaderB = API.getProfileHandler().getProfile(teamB.getLeader().getUniqueId());

        String base = "Le match contre %s§f sur l'arène §e%s§f a débuté.";
        String teamAMessage = String.format(
                base,
                teamB.getMatchPlayers().size() > 1 ? "l'équipe de " + leaderB.getRanks().getColor() + leaderB.getName() :
                        leaderB.getRanks().getColor() + leaderB.getName() +
                                (this.ranked ? " §favec un ranking de " /*todo get ranking*/ : ""),
                arena.getName()
        );
        String teamBMessage = String.format(
                base,
                teamA.getMatchPlayers().size() > 1 ? "l'équipe de " + leaderA.getRanks().getColor() + leaderA.getName() :
                        leaderA.getRanks().getColor() + leaderA.getName() +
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
        Practice.getMatchHandler().removeMatch(this);
        this.matchTask.cancel();

        for (MatchPlayer matchPlayer : this.matchPlayers) {
            PracticeProfile practiceProfile = Practice.getProfileHandler().getProfile(matchPlayer.getUniqueId());
            if (this.equals(practiceProfile.getMatch())) {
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

        Bukkit.getScheduler().runTaskLater(Practice.getPlugin(), () -> {
            for (MatchPlayer matchPlayer : this.getMatchPlayers()) {
                Player player = matchPlayer.getPlayer();

                if (player != null && !matchPlayer.isDead()) {
                    PracticeProfile practiceProfile = Practice.getProfileHandler().getProfile(player.getUniqueId());
                    practiceProfile.refreshInventory();
                    practiceProfile.teleportToSpawn();
                }
            }
        }, 4 * 20);

        MatchTeam winningTeam = this.getWinningTeam();
        boolean party = this.teamA.getMatchPlayers().size() > 1 || this.teamB.getMatchPlayers().size() > 1;
        if (winningTeam == null) {
            return;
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
            this.broadcast(CC.prefix("§a" + winningTeam.getLeader().getName() + " §fa gagné le match contre §c" +
                    (winningTeam.equals(this.teamA) ? this.teamB.getLeader().getName() : this.teamA.getLeader().getName()) + "§f."));
        }
        for (int i = 0; i < 100; i++) {
            uniqueId = UUID.randomUUID();

            Practice.getMatchHandler().saveMatch(this);
            ProfileHandler profileHandler = Practice.getProfileHandler();

            for (MatchPlayer matchPlayer : matchPlayers) {
                profileHandler.loadProfileData(matchPlayer.getUniqueId(), profileData -> {
                    profileData.addPlayedMatch(this.uniqueId);
                    profileHandler.saveProfileData(profileData);
                });
            }
        }


        TextComponent textComponent = new TextComponent(CC.prefix("Un §erésumé§f du match est disponible. §e[§6≡ §eRésumé]"));
        textComponent.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/match " + this.uniqueId.toString()));
        this.broadcast(textComponent);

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
                    player.getName() + " §f" + deathReason));
            if (killer != null) {
                message.append(" par ").append(matchPlayer.getTeam().equals(team) ? "§c" : "§a").append(killer.getName())
                        .append(" §8(§c").append(HEALTH_FORMAT.format(killer.getHealth())).append("§4❤§8)");
            }
            otherPlayer.sendMessage(message.toString());
        }
    }

    @Override
    public String getId() {
        return this.uniqueId.toString().substring(0, 6);
    }
}
