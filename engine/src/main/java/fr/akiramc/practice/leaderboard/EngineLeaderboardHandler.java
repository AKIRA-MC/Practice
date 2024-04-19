package fr.akiramc.practice.leaderboard;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.command.CommandHandler;
import fr.akiramc.bukkit.hologram.Hologram;
import fr.akiramc.bukkit.hologram.HologramBuilder;
import fr.akiramc.bukkit.hologram.line.Line;
import fr.akiramc.bukkit.hologram.line.SpacerLine;
import fr.akiramc.bukkit.hologram.line.TextLine;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.kit.Kit;
import fr.akiramc.practice.leaderboard.command.LeaderboardCommand;
import fr.akiramc.practice.profile.EnginePracticeProfile;
import fr.akiramc.practice.profile.EngineProfileHandler;
import fr.akiramc.practice.profile.data.ProfileData;
import fr.akiramc.practice.profile.data.statistics.EloRank;
import fr.akiramc.practice.profile.data.statistics.RankedStatisticData;
import fr.akiramc.practice.profile.elo.EloRanking;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import lombok.Getter;
import org.bukkit.Bukkit;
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
        this.leaderboardsLocation = new Location(world, 15.5, 99.5, 12.5);
        this.teleportLeaderboardsLocation = new Location(world, 11.5, 99, 12.5, -90, 0);

        this.firstLeaderboardEntity = new LeaderboardFakeEntity(practiceEngine, new Location(world, 0.5, 100.5, 29.5, -180, 0));
        this.secondLeaderboardEntity = new LeaderboardFakeEntity(practiceEngine, new Location(world, -1.5, 100, 29.5, -180, 0));
        this.thirdLeaderboardEntity = new LeaderboardFakeEntity(practiceEngine, new Location(world, 2.5, 100, 29.5, -180, 0));

        this.updateLeaderboards();
        API.getExecutorService().scheduleAtFixedRate(this::updateLeaderboards, 0, 10, TimeUnit.SECONDS);
    }

    @Override
    public void updateLeaderboards() {
        iterations++;
        try {
            this.updateGlobalLeaderboard();
            this.updateKitLeaderboards();

            if (iterations % 3 == 0) {
                this.refreshFakeEntities();
            }

            for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
                EnginePracticeProfile profile = this.practiceEngine.getProfileHandler().getProfile(onlinePlayer);
                showLeaderboard(profile, onlinePlayer);
            }
        } catch (Exception e) {
            e.printStackTrace();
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

            String value = i > 3 ? null : profile.getDisplayTextureValue();
            String signature = i > 3 ? null : profile.getDisplayTextureSignature();

            String prefix = profile.getDisplayPrefix().substring(0, 2);
            EngineLeaderboardData leaderboardData = new EngineLeaderboardData(uniqueId,
                    profile.getDisplayName(),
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

        for (Kit kit : practiceEngine.getSeasonHandler().getCurrentSeason().getKits()) {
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

                String value = i > 3 ? null : profile.getTextureValue();
                String signature = i > 3 ? null : profile.getTextureSignature();

                RankedStatisticData stats = profileData.getStatistics(kit);
                String prefix = profile.getDisplayPrefix().substring(0, 2);
                EngineLeaderboardData leaderboardData = new EngineLeaderboardData(
                        uniqueId,
                        profile.getDisplayName(),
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
        Kit kit = profile.getLeaderboardKit();
        HologramBuilder builder = new HologramBuilder(this.leaderboardsLocation)
                .line(new TextLine("§8§m+----------------------+"))
                .line(new TextLine(CC.prefix("Classement §6§l" + (kit == null ? "Global" : kit.getName()) + " ")))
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
            builder.line(new TextLine("§f" + (i + 1) + "§8. " + data.getPrefix() + data.getUsername() + " §8» " + eloRank.getColor() + data.getElo()));
        }
        builder.line(new TextLine("§8§m+----------------------+"));

        Hologram nonRenderedHologram = builder.getNonRenderedHologram();
        Hologram hologram = profile.getLeaderboardHologram();
        if (hologram != null && hologram.getLines().size() == nonRenderedHologram.getLines().size()) {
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
    }

    @Override
    public Collection<LeaderboardData> getGlobalLeaderboard() {
        return Collections.unmodifiableCollection(this.globalLeaderboard);
    }

    @Override
    public Collection<LeaderboardData> getKitLeaderboard(Kit kit) {
        return Collections.unmodifiableCollection(this.kitLeaderboards.get(kit));
    }
}
