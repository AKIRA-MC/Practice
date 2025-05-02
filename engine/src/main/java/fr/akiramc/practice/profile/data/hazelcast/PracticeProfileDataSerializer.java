package fr.akiramc.practice.profile.data.hazelcast;

import com.hazelcast.nio.ObjectDataInput;
import com.hazelcast.nio.ObjectDataOutput;
import com.hazelcast.nio.serialization.StreamSerializer;
import fr.akiramc.practice.profile.data.EngineProfileData;
import fr.akiramc.shared.profile.practice.WrapperProfileData;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;

public class PracticeProfileDataSerializer implements StreamSerializer<WrapperProfileData> {
    @Override
    public void write(@NotNull ObjectDataOutput objectDataOutput, @NotNull WrapperProfileData profileData) throws IOException {
        profileData.writeData(objectDataOutput);
    }

    @Override
    public @NotNull WrapperProfileData read(@NotNull ObjectDataInput objectDataInput) throws IOException {
        EngineProfileData engineProfileData = new EngineProfileData();
        engineProfileData.readData(objectDataInput);
        return engineProfileData;
    }

    @Override
    public int getTypeId() {
        return 1000;
    }
}
