package fr.akiramc.practice.match.data;

import lombok.Getter;
import lombok.Setter;
import org.bukkit.entity.Projectile;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class MatchInteractionData {
    private final List<Projectile> projectiles = new ArrayList<>();

    public void endMatch() {
        this.projectiles.forEach(projectile -> {
            if (projectile != null && !projectile.isDead() && projectile.isValid()) {
                projectile.remove();
            }
        });
        projectiles.clear();
    }
}
