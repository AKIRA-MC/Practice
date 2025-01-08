package fr.akiramc.practice.profile.data.settings;

import com.hazelcast.nio.ObjectDataInput;
import com.hazelcast.nio.ObjectDataOutput;
import com.hazelcast.nio.serialization.DataSerializable;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.IOException;

@Getter
@Setter
@NoArgsConstructor
public class EngineProfileSettings implements ProfileSettings, DataSerializable {
    private boolean duelRequests = true;
    private boolean onlyRanked = true;
    private int pingRange = -1;
    private boolean eloTab = true;

    @Override
    public void writeData(ObjectDataOutput output) throws IOException {
        output.writeBoolean(duelRequests);
        output.writeBoolean(onlyRanked);
        output.writeInt(pingRange);
        output.writeBoolean(eloTab);
    }

    @Override
    public void readData(ObjectDataInput input) throws IOException {
        duelRequests = input.readBoolean();
        onlyRanked = input.readBoolean();
        pingRange = input.readInt();
        eloTab = input.readBoolean();
    }
}
