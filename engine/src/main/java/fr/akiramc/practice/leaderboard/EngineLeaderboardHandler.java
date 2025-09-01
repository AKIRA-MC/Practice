package fr.akiramc.practice.leaderboard;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.command.CommandHandler;
import fr.akiramc.bukkit.hologram.Hologram;
import fr.akiramc.bukkit.hologram.HologramBuilder;
import fr.akiramc.bukkit.hologram.line.Line;
import fr.akiramc.bukkit.hologram.line.SpacerLine;
import fr.akiramc.bukkit.hologram.line.TextLine;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.kit.Kit;
import fr.akiramc.practice.leaderboard.command.LeaderboardCommand;
import fr.akiramc.practice.profile.EnginePracticeProfile;
import fr.akiramc.practice.profile.EngineProfileHandler;
import fr.akiramc.practice.profile.data.ProfileData;
import fr.akiramc.practice.profile.elo.EloRanking;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.practice.EloRank;
import fr.akiramc.shared.profile.practice.PracticeStatisticData;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.concurrent.TimeUnit;

@Getter
public class EngineLeaderboardHandler implements LeaderboardHandler {
    private final PracticeEngine practiceEngine;

    private final List<EngineLeaderboardData> globalLeaderboard = new ArrayList<>();
    private final Map<Kit, List<EngineLeaderboardData>> kitLeaderboards = new HashMap<>();

    private final Location leaderboardsLocation;
    private final Location teleportLeaderboardsLocation;

    private final LeaderboardFakeEntity firstLeaderboardEntity;
    private final LeaderboardFakeEntity secondLeaderboardEntity;
    private final LeaderboardFakeEntity thirdLeaderboardEntity;

    private int iterations = 0;

    public EngineLeaderboardHandler(PracticeEngine practiceEngine) {
        this.practiceEngine = practiceEngine;

        CommandHandler commandHandler = BukkitAPI.getCommandHandler();
        commandHandler.registerCommands(new LeaderboardCommand(practiceEngine, this));

        World world = practiceEngine.getServerHandler().getWorld();
        this.leaderboardsLocation = new Location(world, 16.5, 141.5, -30.5);
        this.teleportLeaderboardsLocation = new Location(world, 16.5, 141, -26.5, 180, 0);

        this.firstLeaderboardEntity = new LeaderboardFakeEntity(practiceEngine, new Location(world, 0.5, 143.0, -39, 0, 0));
        this.secondLeaderboardEntity = new LeaderboardFakeEntity(practiceEngine, new Location(world, -3.5, 142.5, -39, 0, 0));
        this.thirdLeaderboardEntity = new LeaderboardFakeEntity(practiceEngine, new Location(world, 4.5, 142.5, -39, 0, 0));

        this.updateLeaderboards();
        practiceEngine.getExecutorService().scheduleAtFixedRate(this::updateLeaderboards, 0, 20, TimeUnit.SECONDS);
    }

    @Override
    public void updateLeaderboards() {
        iterations++;
        this.updateGlobalLeaderboard();
        this.updateKitLeaderboards();

        if (iterations % 3 == 0 || iterations == 1) {
            this.refreshFakeEntities();
        }

        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            EnginePracticeProfile profile = this.practiceEngine.getProfileHandler().getProfile(onlinePlayer);
            showLeaderboard(profile, onlinePlayer);
        }
    }

    public void refreshFakeEntities() {
        if (!globalLeaderboard.isEmpty()) {
            firstLeaderboardEntity.updateFakeEntity(globalLeaderboard.get(0), 1);
        }

        if (globalLeaderboard.size() > 1) {
            secondLeaderboardEntity.updateFakeEntity(globalLeaderboard.get(1), 2);
        }

        if (globalLeaderboard.size() > 2) {
            thirdLeaderboardEntity.updateFakeEntity(globalLeaderboard.get(2), 3);
        }
    }

    private void updateGlobalLeaderboard() {
        EngineProfileHandler profileHandler = practiceEngine.getProfileHandler();

        this.globalLeaderboard.clear();
        for (int i = 1; i <= 100; i++) {
            EloRanking.RankingData rankingData = profileHandler.getGlobalRanking().getRankingData(i);
            if (rankingData == null) {
                break;
            }

            UUID uniqueId = rankingData.getUniqueId();
            Profile profile = API.getProfileHandler().loadProfile(uniqueId);
            if (profile == null) {
                continue;
            }

            ProfileData profileData = profileHandler.loadProfileData(uniqueId);
            if (profileData == null) {
                continue;
            }

            String value = i > 10 ? null : profile.getTextureValue();
            String signature = i > 10 ? null : profile.getTextureSignature();

            String prefix = API.getProfileHandler().getColor(profile.getUniqueId()).toString();
            EngineLeaderboardData leaderboardData = new EngineLeaderboardData(uniqueId,
                    profile.getName(),
                    prefix,
                    rankingData.getElo(),
                    profileData.getHighestGlobalElo(),
                    profileData.getGlobalMatches(),
                    profileData.getGlobalWins(),
                    profileData.getGlobalWinStreak(),
                    profileData.getGlobalHighestWinStreak(),
                    profileData.getPlayTime(),
                    value,
                    signature);
            this.globalLeaderboard.add(leaderboardData);
        }
    }

    private void updateKitLeaderboards() {
        EngineProfileHandler profileHandler = practiceEngine.getProfileHandler();

        for (Kit kit : practiceEngine.getSeasonHandler().getCurrentSeasonKits()) {
            List<EngineLeaderboardData> leaderboardDataList = new ArrayList<>();
            for (int i = 1; i <= 100; i++) {
                EloRanking.RankingData rankingData = profileHandler.getEloRankings().get(kit).getRankingData(i);
                if (rankingData == null) {
                    break;
                }

                UUID uniqueId = rankingData.getUniqueId();
                Profile profile = API.getProfileHandler().loadProfile(uniqueId);
                if (profile == null) {
                    continue;
                }

                ProfileData profileData = profileHandler.loadProfileData(uniqueId);
                if (profileData == null) {
                    continue;
                }

                String value = i > 10 ? null : profile.getTextureValue();
                String signature = i > 10 ? null : profile.getTextureSignature();

                PracticeStatisticData stats = profileData.getStatistics(kit);
                String prefix = API.getProfileHandler().getColor(profile.getUniqueId()).toString();
                EngineLeaderboardData leaderboardData = new EngineLeaderboardData(
                        uniqueId,
                        profile.getName(),
                        prefix,
                        rankingData.getElo(),
                        stats.getHighestElo(),
                        stats.getMatches(),
                        stats.getWins(),
                        stats.getWinStreak(),
                        stats.getHighestWinStreak(),
                        -1,
                        value,
                        signature);
                leaderboardDataList.add(leaderboardData);
            }
            this.kitLeaderboards.put(kit, leaderboardDataList);
        }
    }

    public void showLeaderboard(EnginePracticeProfile profile, Player player) {
        practiceEngine.getExecutorService().execute(() -> {
            Kit kit = profile.getLeaderboardKit();

            // Note: We're keeping the hologram structure as is since it's a critical display element
            // The hologram itself isn't player-specific in the way it's constructed
            HologramBuilder builder = new HologramBuilder(this.leaderboardsLocation)
                    .line(new TextLine("§f§m+---§e§m---§6§m----------§e§m---§f§m---+"))
                    .line(new TextLine("§e§l» §fLeaderboard §6§l" + (kit == null ? "Global" : kit.getName()) + " §e§l«"))
                    .line(SpacerLine.createSmall());

            List<EngineLeaderboardData> leaderboardDataList = kit == null ? this.globalLeaderboard : this.kitLeaderboards.get(kit);
            if (leaderboardDataList == null) {
                return;
            }

            for (int i = 0; i < 10; i++) {
                if (i >= leaderboardDataList.size()) {
                    break;
                }

                EngineLeaderboardData data = leaderboardDataList.get(i);
                EloRank eloRank = EloRank.getRank(data.getElo());
                ChatColor color = switch (i) {
                    case 0 -> ChatColor.GOLD;
                    case 1 -> ChatColor.GRAY;
                    case 2 -> ChatColor.YELLOW;
                    default -> ChatColor.WHITE;
                };
                builder.line(new TextLine(color.toString() + (i + 1) + " §8» " + data.getPrefix() + data.getUsername() + " §8(" + eloRank.getColor().toString() + data.getElo() + "§8)"
                ));
            }
            builder.line(new TextLine("§f§m+---§e§m---§6§m----------§e§m---§f§m---+"));

            Hologram nonRenderedHologram = builder.getNonRenderedHologram();
            Hologram hologram = profile.getLeaderboardHologram();
            if (hologram != null && hologram.getLines().size() == nonRenderedHologram.getLines().size() && !BukkitAPI.isLegacyVersion(player)) {
                int i = -1;
                for (Line<?> line : nonRenderedHologram.getLines()) {
                    i++;
                    if (line instanceof TextLine textLine && hologram.getLines().get(i) instanceof TextLine otherTextLine) {
                        otherTextLine.setText(textLine.getText());
                    }
                }
            } else {
                if (hologram != null) {
                    hologram.remove();
                }
                profile.setLeaderboardHologram(builder.buildFor(Collections.singleton(player)));
            }

        });
    }

    @Override
    public List<LeaderboardData> getGlobalLeaderboard() {
        return Collections.unmodifiableList(this.globalLeaderboard);
    }

    @Override
    public List<LeaderboardData> getKitLeaderboard(Kit kit) {
        return Collections.unmodifiableList(this.kitLeaderboards.get(kit));
    }
}
