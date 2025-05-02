package fr.akiramc.practice.server.nametag;

import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.kit.Kit;
import fr.akiramc.practice.profile.data.ProfileData;
import fr.akiramc.practice.tablist.TabAdapter;
import fr.akiramc.practice.tablist.TabEntry;
import fr.akiramc.shared.profile.practice.EloRank;
import fr.akiramc.shared.profile.practice.PracticeStatisticData;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class PracticeTabAdapter implements TabAdapter {
    private final PracticeEngine practiceEngine;

    public PracticeTabAdapter(PracticeEngine practiceEngine) {
        this.practiceEngine = practiceEngine;
    }

    @Override
    public List<TabEntry> getLines(Player player) {
        List<TabEntry> entries = new ArrayList<>();

        ProfileData profile = practiceEngine.getProfileHandler().getProfileData(player.getUniqueId());
        if (profile == null) {
            return entries;
        }

        entries.add(new TabEntry(1, 0, "§6§lElo Ratings"));

        EloRank eloRank = EloRank.getRank(profile.getGlobalElo());
        EloRank highest = EloRank.getRank(profile.getHighestGlobalElo());
        entries.add(new TabEntry(0, 2, "§6Global"));
        entries.add(new TabEntry(1, 2, eloRank.getColor().toString() + profile.getGlobalElo() + " §8(" + highest.getColor().toString() +
                profile.getHighestGlobalElo() + "§8)"));
        entries.add(new TabEntry(2, 2, eloRank.getFullName()));

        int y = 4;
        for (Kit kit : practiceEngine.getSeasonHandler().getCurrentSeasonKits()) {
            if (kit.isRanked()) {
                PracticeStatisticData statistics = profile.getStatistics(kit);
                entries.addAll(getTabEntry(kit, statistics, y));
                y++;
            }
        }

        y++;
        for (Kit kit : practiceEngine.getSeasonHandler().getCurrentSeasonKits()) {
            if (!kit.isRanked()) {
                PracticeStatisticData statistics = profile.getStatistics(kit);
                entries.addAll(getTabEntry(kit, statistics, y));
                y++;
            }
        }

        return entries;
    }

    private List<TabEntry> getTabEntry(Kit kit, PracticeStatisticData data, int y) {
        EloRank eloRank = EloRank.getRank(data.getElo());
        EloRank highest = EloRank.getRank(data.getHighestElo());
        List<TabEntry> entries = new ArrayList<>();
        entries.add(new TabEntry(0, y, "§6" + kit.getName()));
        entries.add(new TabEntry(1, y, eloRank.getColor().toString() + data.getElo() + " §8(" + highest.getColor().toString() +
                data.getHighestElo() + "§8)"));
        entries.add(new TabEntry(2, y, eloRank.getFullName()));
        return entries;
    }
}
