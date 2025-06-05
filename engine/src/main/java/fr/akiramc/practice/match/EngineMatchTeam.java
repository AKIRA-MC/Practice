package fr.akiramc.practice.match;

import com.hazelcast.nio.ObjectDataInput;
import com.hazelcast.nio.ObjectDataOutput;
import com.hazelcast.nio.serialization.DataSerializable;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.shared.util.ObjectDataHelper;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.ChatColor;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Getter
@Setter
public class EngineMatchTeam implements MatchTeam, DataSerializable {
    private transient final PracticeEngine practiceEngine;

    private transient final EngineMatch match;

    private String name;
    private List<EngineMatchPlayer> matchPlayers = new ArrayList<>();

    public EngineMatchTeam(PracticeEngine practiceEngine, EngineMatch match) {
        this.practiceEngine = practiceEngine;
        this.match = match;
    }

    public EngineMatchTeam(PracticeEngine practiceEngine, EngineMatch match, String name) {
        this.practiceEngine = practiceEngine;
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
            EngineMatchPlayer matchPlayer = new EngineMatchPlayer(practiceEngine, this.match, this);
            matchPlayer.readData(input);

            this.matchPlayers.add(matchPlayer);
        }
    }

    @Override
    public List<MatchPlayer> getMatchPlayers() {
        return Collections.unmodifiableList(matchPlayers);
    }

    @Override
    public MatchPlayer getLeader() {
        if (this.matchPlayers.isEmpty()) {
            return null;
        }

        return this.matchPlayers.get(0);
    }

    @Override
    public void addMatchPlayer(MatchPlayer matchPlayer) {
        this.matchPlayers.add((EngineMatchPlayer) matchPlayer);
    }

    @Override
    public List<MatchPlayer> getAlivePlayers() {
        List<MatchPlayer> alivePlayers = new ArrayList<>();
        for (MatchPlayer matchPlayer : this.matchPlayers) {
            if (!matchPlayer.isDead()) {
                alivePlayers.add(matchPlayer);
            }
        }
        return alivePlayers;
    }

    @Override
    public void removeMatchPlayer(MatchPlayer player) {
        this.matchPlayers.remove((EngineMatchPlayer) player);
    }

    @Override
    public ChatColor getColor() {
        return match.isFFA() || match.getMatchPlayers().size() <= 2 ? this.matchPlayers.isEmpty() ? ChatColor.GRAY :
                ChatColor.getByChar(this.matchPlayers.getFirst().getProfile().getNameColor().getCode())
                : match.getTeamA() == this ? ChatColor.GREEN : ChatColor.RED;
    }
}
