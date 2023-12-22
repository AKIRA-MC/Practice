package fr.akiramc.practice.arena;

import fr.akiramc.practice.Practice;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.bukkit.Location;

@Getter
@Setter
@RequiredArgsConstructor
public class EngineArenaPosition implements ArenaPosition {
    private Location corner1;
    private Location corner2;
    private Location center;
    private Location spawn1;
    private Location spawn2;
    private Location pasteLocation;

    public EngineArenaPosition(Location location) {
        this.center = location;
        this.corner1 = location;
        this.corner2 = location;
    }

    @Override
    public boolean isValid() {
        return corner1 != null && corner2 != null && spawn1 != null && spawn2 != null;
    }

    @Override
    public boolean isFree() {
        if (!isValid())
            return false;

        return Practice.getMatchHandler().getMatches().stream().noneMatch(match -> match.getPosition().equals(this));
    }
}
