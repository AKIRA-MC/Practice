package fr.akiramc.practice.profile.menu.settings;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum SettingsType {
    PRACTICE(14),
    GLOBAL(11);

    private final int glassColor;
}
