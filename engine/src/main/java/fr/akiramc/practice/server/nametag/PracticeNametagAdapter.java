package fr.akiramc.practice.server.nametag;

import com.viaversion.viaversion.api.Via;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import fr.akiramc.bukkit.effect.entity.defaults.EngineHumanFakeEntity;
import fr.akiramc.bukkit.nametag.BufferedNametag;
import fr.akiramc.bukkit.nametag.HealthView;
import fr.akiramc.bukkit.nametag.NametagAdapter;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.match.EngineMatch;
import fr.akiramc.practice.match.Match;
import fr.akiramc.practice.match.MatchPlayer;
import fr.akiramc.practice.profile.PracticeProfile;
import fr.akiramc.practice.profile.data.ProfileData;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.rank.Rank;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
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
        Map<String, BufferedNametag> nametags = new HashMap<>();
        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player);

        Match match = practiceProfile.getMatch();
        MatchPlayer matchPlayer = match == null ? null : match.getMatchPlayer(player.getUniqueId());
        EngineMatch spectatingMatch = (EngineMatch) practiceProfile.getSpectatingMatch();
        boolean oneSeven = Via.getAPI().getPlayerProtocolVersion(player).olderThan(ProtocolVersion.v1_8);
        ProfileData profileData = practiceEngine.getProfileHandler().getProfileData(player.getUniqueId());

        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            Profile profile = API.getProfileHandler().getProfile(onlinePlayer.getUniqueId());
            if (profile == null) {
                continue;
            }

            PracticeProfile onlinePracticeProfile = practiceEngine.getProfileHandler().getProfile(onlinePlayer);
            if (onlinePracticeProfile == null) {
                continue;
            }

            if (onlinePracticeProfile.getMatch() != null && onlinePracticeProfile.getMatch().equals(match)) {
                MatchPlayer otherMatchPlayer = onlinePracticeProfile.getMatch().getMatchPlayer(onlinePlayer.getUniqueId());

                boolean teamMatch = match.getMatchPlayers().size() >= 3 && !match.isFFA();

                if (teamMatch) {
                    ChatColor color = otherMatchPlayer.getTeam().equals(matchPlayer.getTeam()) ? ChatColor.GREEN : ChatColor.RED;
                    nametags.put(onlinePlayer.getName(), new BufferedNametag(onlinePlayer.getUniqueId().toString().substring(0, 6), color.toString(), "",
                            otherMatchPlayer.equals(match), true, onlinePlayer.getName()));
                    continue;
                }
            }

            if (practiceProfile.isSpectating()) {
                if (onlinePracticeProfile.getMatch() != null && onlinePracticeProfile.getMatch().equals(spectatingMatch)) {
                    MatchPlayer otherMatchPlayer = onlinePracticeProfile.getMatch().getMatchPlayer(onlinePlayer.getUniqueId());
                    String color = onlinePracticeProfile.getMatch().isFFA() ? onlinePracticeProfile.getNameColor().toString() : otherMatchPlayer.getTeam().getColor().toString();

                    nametags.put(onlinePlayer.getName(), new BufferedNametag("-" + onlinePlayer.getUniqueId().toString().substring(0, 6),
                            color, "",
                            true, true, onlinePlayer.getName()));
                    continue;
                }
            }

            Rank rank = profile.getDisplayRank();

            if (onlinePracticeProfile.isSpectating()) {
                nametags.put(onlinePlayer.getName(), new BufferedNametag("-zz", "§7§o",
                        "", true, true, onlinePlayer.getName()));
            } else {
                ProfileData otherProfileData = practiceEngine.getProfileHandler().getProfileData(onlinePlayer.getUniqueId());
                boolean rankDisabled = !otherProfileData.getSettings().isRankPrefix();

                String nameColor = onlinePracticeProfile.getNameColor().toString();
                String rankColor = rank.getName().substring(0, 2);
                String nameWithoutColor = rank.getName().substring(2);
                String prefixFormatted = oneSeven || profileData.getSettings().isEloTab() || practiceProfile.getMatch() != null || rankDisabled ?
                        profile.getDisguise().isDisguised() ? "§7" : nameColor :
                        (profile.getDisplayRank().isSpaceAfterPrefix() ? rankColor + "[" + nameWithoutColor + "] " + nameColor : "§7");

                nametags.put(onlinePlayer.getName(), new BufferedNametag("-" + alphabetRank.get(rank) + onlinePlayer.getUniqueId().toString().substring(0, 6), "§" +
                        alphabetRank.get(rank) + prefixFormatted, "", false, true,
                        onlinePlayer.getName()));

            }
        }

        if (practiceProfile.isSpectating() && spectatingMatch.getReplayProcess() != null) {
            for (EngineHumanFakeEntity value : spectatingMatch.getReplayProcess().getFakeEntities().values()) {
                String name = value.getGameProfile().getName();
                nametags.put(name, new BufferedNametag("-" + value.getUniqueId().toString().substring(0, 6),
                        value.getTeamPrefix(), "", true, true, name));
            }
        }

        return nametags.values().stream().toList();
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