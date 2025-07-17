package fr.akiramc.practice.item.list.spectator;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.item.ItemState;
import fr.akiramc.practice.item.PracticeItem;
import fr.akiramc.practice.match.EngineMatch;
import fr.akiramc.practice.match.menu.MatchSpectatorMenu;
import fr.akiramc.practice.profile.PracticeProfile;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.List;

@RequiredArgsConstructor
public class SpecTeleportPracticeItem implements PracticeItem {
    private final PracticeEngine practiceEngine;

    @Override
    public Material getMaterial() {
        return Material.COMPASS;
    }

    @Override
    public String getName(PracticeProfile profile, Player player) {
        return CC.translateOrDefault(player, "spectate_item_name_teleporter", "§6§lTéléporteur");
    }

    @Override
    public void onClick(PracticeProfile profile, Player player) {
        if (profile.isSpectating()) {
            BukkitAPI.getMenuHandler().openMenu(player, new MatchSpectatorMenu(practiceEngine, (EngineMatch) profile.getSpectatingMatch()));
        }
    }

    @Override
    public int getSlot(PracticeProfile profile, Player player) {
        return 0;
    }

    @Override
    public Collection<ItemState> getStates() {
        return List.of(ItemState.SPEC, ItemState.REPLAY);
    }
}
