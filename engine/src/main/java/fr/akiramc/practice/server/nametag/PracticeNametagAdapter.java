package fr.akiramc.practice.server.nametag;

import fr.akiramc.bukkit.nametag.BufferedNametag;
import fr.akiramc.bukkit.nametag.HealthView;
import fr.akiramc.bukkit.nametag.NametagAdapter;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.match.Match;
import fr.akiramc.practice.match.MatchPlayer;
import fr.akiramc.practice.profile.PracticeProfile;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.modules.prestige.ProfilePrestige;
import fr.akiramc.shared.rank.Rank;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.*;

public class PracticeNametagAdapter implements NametagAdapter {
    private final PracticeEngine practiceEngine;

    private final Map<Rank, String> alphabetRank = new HashMap<>();

    public PracticeNametagAdapter(PracticeEngine practiceEngine) {
        this.practiceEngine = practiceEngine;

        List<Rank> allRanks = new ArrayList<>(API.getRankHandler().getRanks());
        allRanks.sort(Comparator.comparingInt(Rank::getWeight).reversed());

        String alphabet = "abcdefghijklmnopqrstuvwxyz";
        for (Rank allRank : allRanks) {
            alphabetRank.put(allRank, alphabet.substring(0, 1));
            alphabet = alphabet.substring(1);
        }
    }

    @Override
    public List<BufferedNametag> getPlate(Player player) {
        List<BufferedNametag> nametags = new ArrayList<>();
        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player);

        Match match = practiceProfile.getMatch();
        MatchPlayer matchPlayer = match == null ? null : match.getMatchPlayer(player.getUniqueId());
        Match spectatingMatch = practiceProfile.getSpectatingMatch();

        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            Profile profile = API.getProfileHandler().getProfile(onlinePlayer.getUniqueId());
            if (profile == null) {
                continue;
            }

            PracticeProfile onlinePracticeProfile = practiceEngine.getProfileHandler().getProfile(onlinePlayer);
            if (onlinePracticeProfile.getMatch() != null && onlinePracticeProfile.getMatch().equals(match)) {
                MatchPlayer otherMatchPlayer = onlinePracticeProfile.getMatch().getMatchPlayer(onlinePlayer.getUniqueId());
                String color = otherMatchPlayer.getTeam().equals(matchPlayer.getTeam()) ? "§a" : "§c";
                if (match.isFFA() && !otherMatchPlayer.equals(matchPlayer)) {
                    color = "§c";
                }
                nametags.add(new BufferedNametag(onlinePlayer.getUniqueId().toString().substring(0, 6), color, "",
                        otherMatchPlayer.equals(match), true, onlinePlayer.getName()));
                continue;
            }

            if (practiceProfile.isSpectating()) {
                if (onlinePracticeProfile.getMatch() != null && onlinePracticeProfile.getMatch().equals(spectatingMatch)) {
                    MatchPlayer otherMatchPlayer = onlinePracticeProfile.getMatch().getMatchPlayer(onlinePlayer.getUniqueId());
                    String color = otherMatchPlayer.getTeam().equals(spectatingMatch.getTeamA()) ? "§a" : "§c";
                    if (spectatingMatch.isFFA()) {
                        color = "§c";
                    }
                    nametags.add(new BufferedNametag(onlinePlayer.getUniqueId().toString().substring(0, 6), color, "",
                            true, true, onlinePlayer.getName()));
                    continue;
                }
            }

            Rank rank = profile.getDisplayRank();

            String prefixFormatted = profile.getDisplayPrefix() + (profile.getDisplayRank().isSpaceAfterPrefix() ? " " : "");
            nametags.add(new BufferedNametag("-" + alphabetRank.get(rank) + onlinePlayer.getUniqueId().toString().substring(0, 6), "§" +
                    alphabetRank.get(rank) + prefixFormatted, "", false, true,
                    onlinePlayer.getName()));
        }

        return nametags;
    }

    @Override
    public HealthView showHealthBelowName(Player player) {
        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player);
        if (practiceProfile.isSpectating() && practiceProfile.getSpectatingMatch().getKit().isShowHealth()) {
            return HealthView.HEALTH;
        }

        return practiceProfile.getMatch() != null && practiceProfile.getMatch().getKit().isShowHealth() ? HealthView.HEALTH : null;
    }
}