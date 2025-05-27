package fr.akiramc.practice.item.list.party;

import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.item.PracticeItem;
import fr.akiramc.practice.item.ItemState;
import fr.akiramc.practice.party.Party;
import fr.akiramc.practice.profile.PracticeProfile;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.List;

@RequiredArgsConstructor
public class PartyLeavePracticeItem implements PracticeItem {
    private final PracticeEngine practiceEngine;

    @Override
    public Material getMaterial() {
        return Material.INK_SACK;
    }

    @Override
    public int getData() {
        return 1;
    }

    @Override
    public String getName(PracticeProfile profile, Player player) {
        return CC.translateOrDefault(player, "party_leave_item_name", "§c§lQuitter la Party");
    }

    @Override
    public void onClick(PracticeProfile profile, Player player) {
        Party party = profile.getParty();
        if (party == null) {
            return;
        }

        if (party.getPartyMember(player.getUniqueId()).isLeader()) {
            party.disband();
        } else {
            player.performCommand("party leave");
        }

    }

    @Override
    public int getSlot(PracticeProfile profile, Player player) {
        return 8;
    }

    @Override
    public Collection<ItemState> getStates() {
        return List.of(ItemState.PARTY);
    }
}
