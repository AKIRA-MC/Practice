package fr.akiramc.practice.profile.elo.function.list;

import fr.akiramc.practice.kit.Kit;
import fr.akiramc.practice.profile.data.EngineProfileData;
import fr.akiramc.practice.profile.elo.function.EloFunction;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class KitEloFunction implements EloFunction<EngineProfileData> {
    private final Kit kit;

    @Override
    public int getElo(EngineProfileData data) {
        return data.getStatistics(kit).getElo();
    }

    @Override
    public int getHighestElo(EngineProfileData data) {
        return data.getStatistics(kit).getHighestElo();
    }

    @Override
    public int getMatches(EngineProfileData data) {
        return data.getStatistics(kit).getMatches();
    }

    @Override
    public int getWins(EngineProfileData data) {
        return data.getStatistics(kit).getWins();
    }

    @Override
    public int getWinStreak(EngineProfileData data) {
        return data.getStatistics(kit).getWinStreak();
    }

    @Override
    public int getHighestWinStreak(EngineProfileData data) {
        return data.getStatistics(kit).getHighestWinStreak();
    }

    @Override
    public long getPlayTime(EngineProfileData data) {
        return data.getPlayTime();
    }
}
