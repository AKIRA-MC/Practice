package fr.akiramc.practice;

import com.google.common.util.concurrent.ListeningScheduledExecutorService;
import com.google.common.util.concurrent.MoreExecutors;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.practice.arena.EngineArenaHandler;
import fr.akiramc.practice.duel.EngineDuelHandler;
import fr.akiramc.practice.item.EngineItemHandler;
import fr.akiramc.practice.kit.EngineKitHandler;
import fr.akiramc.practice.leaderboard.EngineLeaderboardHandler;
import fr.akiramc.practice.match.EngineMatchHandler;
import fr.akiramc.practice.party.EnginePartyHandler;
import fr.akiramc.practice.profile.EngineProfileHandler;
import fr.akiramc.practice.profile.cosmetics.entity.PetEntityRegistry;
import fr.akiramc.practice.replay.ReplayHandler;
import fr.akiramc.practice.season.EngineSeasonHandler;
import fr.akiramc.practice.server.EngineServerHandler;
import fr.akiramc.shared.util.concurrent.CombinedExecutor;
import lombok.Getter;
import org.bukkit.plugin.java.JavaPlugin;

@Getter
public class PracticeEngine extends JavaPlugin implements Practice.Implementation {
    @Getter
    private static PracticeEngine instance;

    private ListeningScheduledExecutorService executorService;
    private EngineServerHandler serverHandler;
    private EngineArenaHandler arenaHandler;
    private EngineKitHandler kitHandler;
    private EngineSeasonHandler seasonHandler;
    private EngineProfileHandler profileHandler;
    private EngineMatchHandler matchHandler;
    private EnginePartyHandler partyHandler;
    private EngineDuelHandler duelHandler;
    private EngineItemHandler itemHandler;
    private EngineLeaderboardHandler leaderboardHandler;

    private ReplayHandler replayHandler;

    @Override
    public void onEnable() {
        Practice.setImplementation(instance = this);
        
        // Register custom pet entities
        PetEntityRegistry.registerEntities();

        this.executorService = MoreExecutors.listeningDecorator(new CombinedExecutor(BukkitEngine.getInstance().getClientAPI(), "Practice"));
        this.serverHandler = new EngineServerHandler(this);
        this.kitHandler = new EngineKitHandler(this);
        this.arenaHandler = new EngineArenaHandler(this);
        this.seasonHandler = new EngineSeasonHandler(this);
        this.profileHandler = new EngineProfileHandler(this);
        this.matchHandler = new EngineMatchHandler(this);
        this.partyHandler = new EnginePartyHandler(this);
        this.duelHandler = new EngineDuelHandler(this);
        this.itemHandler = new EngineItemHandler(this);
        this.leaderboardHandler = new EngineLeaderboardHandler(this);

        this.replayHandler = new ReplayHandler(this);
    }

    @Override
    public JavaPlugin getPlugin() {
        return this;
    }
}
