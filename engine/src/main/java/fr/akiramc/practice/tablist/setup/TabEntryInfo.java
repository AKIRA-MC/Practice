package fr.akiramc.practice.tablist.setup;

import com.github.retrooper.packetevents.protocol.player.UserProfile;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerPlayerInfo;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerTeams;
import fr.akiramc.bukkit.util.Skin;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@RequiredArgsConstructor
public class TabEntryInfo {
    private final UserProfile profile;

    private int ping = 0;
    private Skin skin = null;
    private String prefix = "", suffix = "";
    private WrapperPlayServerPlayerInfo.PlayerData playerData = null;

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof TabEntryInfo)) {
            return false;
        }
        if (o != this) {
            return false;
        }

        return ((TabEntryInfo) o).getProfile().equals(this.profile);
    }

    @Override
    public int hashCode() {
        return this.profile.getUUID().hashCode() + 645;
    }
}