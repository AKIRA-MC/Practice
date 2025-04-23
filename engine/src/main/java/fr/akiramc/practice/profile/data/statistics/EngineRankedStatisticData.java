package fr.akiramc.practice.profile.data.statistics;

import com.hazelcast.nio.serialization.DataSerializable;
import fr.akiramc.shared.profile.practice.statistics.WrapperPracticeStatisticData;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EngineRankedStatisticData extends WrapperPracticeStatisticData implements RankedStatisticData, DataSerializable {
}
