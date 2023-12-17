package fr.akiramc.practice.match;

import com.google.gson.annotations.Expose;
import com.hazelcast.nio.ObjectDataInput;
import com.hazelcast.nio.ObjectDataOutput;
import com.hazelcast.nio.serialization.DataSerializable;
import fr.akiramc.shared.util.ObjectDataHelper;
import lombok.Getter;
import lombok.Setter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

@Getter
@Setter
public class EngineMatchTeam implements MatchTeam, DataSerializable {
    @Expose(serialize = false, deserialize = false)
    private final EngineMatch match;

    @Expose
    private String name;

    @Expose
    private List<EngineMatchPlayer> matchPlayers;

    public EngineMatchTeam(EngineMatch match) {
        this.match = match;
    }

    public EngineMatchTeam(EngineMatch match, String name) {
        this.match = match;
        this.name = name;
        this.matchPlayers = new ArrayList<>();
    }

    @Override
    public void writeData(ObjectDataOutput output) throws IOException {
        ObjectDataHelper.writeString(output, name);
        output.writeInt(matchPlayers.size());
        for (EngineMatchPlayer matchPlayer : matchPlayers) {
            matchPlayer.writeData(output);
        }
    }

    @Override
    public void readData(ObjectDataInput input) throws IOException {
        this.name = ObjectDataHelper.readString(input);

        int size = input.readInt();
        this.matchPlayers = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            EngineMatchPlayer matchPlayer = new EngineMatchPlayer(this.match, this);
            matchPlayer.readData(input);

            this.matchPlayers.add(matchPlayer);
        }
    }

    @Override
    public Collection<MatchPlayer> getMatchPlayers() {
        return Collections.unmodifiableCollection(matchPlayers);
    }

    @Override
    public MatchPlayer getLeader() {
        return this.matchPlayers.get(0);
    }

    @Override
    public void addMatchPlayer(MatchPlayer matchPlayer) {
        this.matchPlayers.add((EngineMatchPlayer) matchPlayer);
    }

    @Override
    public Collection<MatchPlayer> getAlivePlayers() {
        List<MatchPlayer> alivePlayers = new ArrayList<>();
        for (MatchPlayer matchPlayer : this.matchPlayers) {
            if (!matchPlayer.isDead()) {
                alivePlayers.add(matchPlayer);
            }
        }
        return alivePlayers;
    }
}
