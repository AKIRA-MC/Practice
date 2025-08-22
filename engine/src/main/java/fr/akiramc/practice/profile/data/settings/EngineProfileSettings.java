package fr.akiramc.practice.profile.data.settings;

import com.hazelcast.nio.ObjectDataInput;
import com.hazelcast.nio.ObjectDataOutput;
import com.hazelcast.nio.serialization.DataSerializable;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.bukkit.Bukkit;

import java.io.IOException;

@Getter
@Setter
@NoArgsConstructor
public class EngineProfileSettings implements ProfileSettings, DataSerializable {
    private boolean duelRequests = true;
    private boolean onlyRanked = true;
    private int pingRange = -1;
    private boolean eloTab = false;
    private boolean lobbyVisibility = true;
    private boolean partyInvites = true;
    private boolean peakEloInTabElo = true;
    private boolean titles = true;
    private boolean blockHitSounds = false;
    private boolean rankPrefix = true;
    private boolean flying = false;

    @Override
    public void writeData(ObjectDataOutput output) throws IOException {
        output.writeBoolean(duelRequests);
        output.writeBoolean(onlyRanked);
        output.writeInt(pingRange);
        output.writeBoolean(eloTab);
        output.writeBoolean(lobbyVisibility);
        output.writeBoolean(partyInvites);
        output.writeBoolean(peakEloInTabElo);
        output.writeBoolean(titles);
        output.writeBoolean(blockHitSounds);
        output.writeBoolean(rankPrefix);
        output.writeBoolean(flying);
    }

    @Override
    public void readData(ObjectDataInput input) throws IOException {
        duelRequests = input.readBoolean();
        onlyRanked = input.readBoolean();
        pingRange = input.readInt();
        eloTab = input.readBoolean();
        lobbyVisibility = input.readBoolean();
        partyInvites = input.readBoolean();
        peakEloInTabElo = input.readBoolean();
        titles = input.readBoolean();
        blockHitSounds = input.readBoolean();
        rankPrefix = input.readBoolean();
        flying = input.readBoolean();
    }

    public boolean isLobbyVisibility() {
        return Bukkit.getOnlinePlayers().size() <= 200 && lobbyVisibility;
    }
}
