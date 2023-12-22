package fr.akiramc.practice.match.data;

import lombok.Getter;
import lombok.Setter;
import org.bukkit.entity.Item;
import org.bukkit.entity.Projectile;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class MatchInteractionData {
    private final List<Projectile> projectiles = new ArrayList<>();
    private final List<Item> droppedItems = new ArrayList<>();

    public void endMatch() {
        this.projectiles.forEach(Projectile::remove);
        this.droppedItems.forEach(Item::remove);
    }
}
