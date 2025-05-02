package fr.akiramc.practice.profile.elo.function.list;

import fr.akiramc.practice.profile.data.EngineProfileData;
import fr.akiramc.practice.profile.elo.function.EloFunction;

public class GlobalEloFunction implements EloFunction<EngineProfileData> {
    @Override
    public int getElo(EngineProfileData data) {
        return data.getGlobalElo();
    }

    @Override
    public int getHighestElo(EngineProfileData data) {
        return data.getHighestGlobalElo();
    }

    @Override
    public int getMatches(EngineProfileData data) {
        return data.getGlobalMatches();
    }

    @Override
    public int getWins(EngineProfileData data) {
        return data.getGlobalWins();
    }

    @Override
    public int getWinStreak(EngineProfileData data) {
        return data.getGlobalWinStreak();
    }

    @Override
    public int getHighestWinStreak(EngineProfileData data) {
        return data.getGlobalHighestWinStreak();
    }

    @Override
    public long getPlayTime(EngineProfileData data) {
        return data.getPlayTime();
    }
}
