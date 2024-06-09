package fr.akiramc.practice.profile.data.statistics;

import com.hazelcast.nio.ObjectDataInput;
import com.hazelcast.nio.ObjectDataOutput;
import com.hazelcast.nio.serialization.DataSerializable;
import fr.akiramc.practice.PracticeEngine;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.IOException;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EngineRankedStatisticData implements RankedStatisticData, DataSerializable {
    private int elo = 1400;
    private int highestElo = 1400;
    private int wins = 0;
    private int matches = 0;
    private int winStreak = 0;
    private int highestWinStreak = 0;
    private int upRankElo = 0;
    private int downRankElo = 0;
    private boolean upRankMatch = false;
    private boolean downRankMatch = false;

    @Override
    public void writeData(ObjectDataOutput output) throws IOException {
        output.writeInt(elo);
        output.writeInt(highestElo);
        output.writeInt(wins);
        output.writeInt(matches);
        output.writeInt(winStreak);
        output.writeInt(highestWinStreak);
        output.writeInt(upRankElo);
        output.writeInt(downRankElo);
        output.writeBoolean(upRankMatch);
        output.writeBoolean(downRankMatch);
    }

    @Override
    public void readData(ObjectDataInput input) throws IOException {
        elo = input.readInt();
        highestElo = input.readInt();
        wins = input.readInt();
        matches = input.readInt();
        winStreak = input.readInt();
        highestWinStreak = input.readInt();
        upRankElo = input.readInt();
        downRankElo = input.readInt();
        upRankMatch = input.readBoolean();
        downRankMatch = input.readBoolean();
    }

    @Override
    public EngineRankedStatisticData clone() {
        return new EngineRankedStatisticData(elo, highestElo, wins, matches, winStreak, highestWinStreak, upRankElo,
                downRankElo, upRankMatch, downRankMatch);
    }
}
