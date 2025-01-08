package fr.akiramc.practice.tablist.listener;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.event.PacketListenerAbstract;
import com.github.retrooper.packetevents.event.PacketSendEvent;
import com.github.retrooper.packetevents.manager.server.ServerManager;
import com.github.retrooper.packetevents.manager.server.ServerVersion;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.protocol.player.UserProfile;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerPlayerInfo;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerPlayerInfoUpdate;
import fr.akiramc.practice.tablist.TablistHandler;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

import java.util.EnumSet;

@RequiredArgsConstructor
public class TeamsPacketListener extends PacketListenerAbstract {
    private final TablistHandler tablistHandler;

    @Override
    public void onPacketSend(PacketSendEvent event) {
        if (event.getPacketType() != PacketType.Play.Server.PLAYER_INFO && event.getPacketType() != PacketType.Play.Server.PLAYER_INFO_UPDATE && event.getPacketType() != PacketType.Play.Server.TEAMS) {
            return;
        }

        Player player = event.getPlayer();
        if (player == null) {
            return;
        }

        if (event.getPacketType() == PacketType.Play.Server.PLAYER_INFO) {
            WrapperPlayServerPlayerInfo infoPacket = new WrapperPlayServerPlayerInfo(event);
            WrapperPlayServerPlayerInfo.Action action = infoPacket.getAction();
            if (action != WrapperPlayServerPlayerInfo.Action.ADD_PLAYER) {
                return;
            }

            for (WrapperPlayServerPlayerInfo.PlayerData data : infoPacket.getPlayerDataList()) {
                UserProfile userProfile = data.getUserProfile();
                if (userProfile == null) {
                    continue;
                }

                this.preventGlitch(player, userProfile);
            }
        }
    }

    private void preventGlitch(Player player, UserProfile userProfile) {
        if (player == null) {
            return;
        }

        Player online = Bukkit.getPlayer(userProfile.getUUID());
        if (online == null) {
            return;
        }

        Scoreboard scoreboard = player.getScoreboard();
        Team team = scoreboard.getTeam("rtab");

        if (team == null) {
            team = scoreboard.registerNewTeam("rtab");
        }

        if (!team.hasEntry(online.getName())) {
            team.addEntry(online.getName());
        }
    }
}