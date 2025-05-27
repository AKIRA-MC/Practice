package fr.akiramc.practice.item.list.party;

import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.item.ItemState;
import fr.akiramc.practice.item.PracticeItem;
import fr.akiramc.practice.party.Party;
import fr.akiramc.practice.party.PartyMember;
import fr.akiramc.practice.profile.PracticeProfile;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.List;

@RequiredArgsConstructor
public class PartyInfoPracticeItem implements PracticeItem {
    private final PracticeEngine practiceEngine;

    @Override
    public Material getMaterial() {
        return Material.PAPER;
    }

    @Override
    public boolean hasGlow() {
        return true;
    }

    @Override
    public String getName(PracticeProfile profile, Player player) {
        return CC.translateOrDefault(player, "party_info_item_name", "§f§lInformations");
    }

    @Override
    public void onClick(PracticeProfile profile, Player player) {
        Party party = profile.getParty();
        if (party == null) {
            return;
        }

        player.sendMessage(CC.translateOrDefault(player, "party_info_header", "§f§m+-------§e§m-------§6§m--------------§e§m-------§f§m-------+"));
        player.sendMessage("");
        player.sendMessage(CC.translateOrDefault(player, "party_info_title", " §8» §6§lInformations sur la Party"));
        player.sendMessage("");

        StringBuilder members = new StringBuilder();
        for (PartyMember member : party.getMembers()) {
            if (member.isLeader()) {
                members.append("§a").append(member.getName());
                break;
            }
        }

        for (PartyMember member : party.getMembers()) {
            if (member.isLeader()) {
                continue;
            }
            members.append("§7, ").append(member.getName());
        }

        player.sendMessage(CC.translateOrDefault(player, "party_info_members", "  §7■ §eMembres §7(§e{0}§7): §f{1}", 
            String.valueOf(party.getMembers().size()), 
            members.toString()));
        player.sendMessage("");
        player.sendMessage(CC.translateOrDefault(player, "party_info_footer", "§f§m+-------§e§m-------§6§m--------------§e§m-------§f§m-------+"));
    }

    @Override
    public int getSlot(PracticeProfile profile, Player player) {
        return 6;
    }

    @Override
    public Collection<ItemState> getStates() {
        return List.of(ItemState.PARTY);
    }
}
