package fr.akiramc.practice.profile.data;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class ItemData {
    private final int materialId;
    private final int amount;
    private final short data;
    private final String customName;
}
