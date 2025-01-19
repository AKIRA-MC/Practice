package fr.akiramc.practice.leaderboard;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.effect.entity.FakeEntity;
import fr.akiramc.bukkit.effect.entity.defaults.HumanFakeEntity;
import fr.akiramc.bukkit.effect.entity.handler.FakeEntityInteractionHandler;
import fr.akiramc.bukkit.hologram.Hologram;
import fr.akiramc.bukkit.hologram.HologramBuilder;
import fr.akiramc.bukkit.hologram.line.TextLine;
import fr.akiramc.bukkit.util.Skin;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.profile.data.statistics.EloRank;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.entity.Player;

public class LeaderboardFakeEntity {
    private final PracticeEngine practiceEngine;

    private final Location location;

    private HumanFakeEntity fakeEntity = null;
    private Hologram hologram = null;

    public LeaderboardFakeEntity(PracticeEngine practiceEngine, Location location) {
        this.practiceEngine = practiceEngine;
        this.location = location;
    }

    public void updateFakeEntity(EngineLeaderboardData data, int place) {
        if (fakeEntity != null) {
            fakeEntity.remove();
            fakeEntity = null;
        }

        if (data.getSkinSignature() == null) {
            return;
        }

        fakeEntity = BukkitAPI.getEffectHandler().getFakeEntityHandler().spawnHumanEntity(location);
        fakeEntity.setSkin(new Skin(data.getSkinValue(), data.getSkinSignature()));

        EloRank eloRank = EloRank.getRank(data.getElo());

        ChatColor primary = place == 1 ? ChatColor.AQUA : place == 2 ? ChatColor.YELLOW : ChatColor.WHITE;
        ChatColor secondary = place == 1 ? ChatColor.DARK_AQUA : place == 2 ? ChatColor.GOLD : ChatColor.GRAY;
        if (hologram == null) {
            hologram = new HologramBuilder(location.clone().add(0, 2.1, 0))
                    .line(new TextLine("§8» " + primary + "§lGlobal " + secondary + "§l#" + primary + "§l" + place + " §8«"))
                    .line(new TextLine("§c..."))
                    .build();
        }
        ((TextLine) hologram.getLine(1)).setText(data.getPrefix() + data.getUsername() + " §8(" + eloRank.getColor() + data.getElo() + "§8)");

        fakeEntity.setInteractionHandler(new FakeEntityInteractionHandler() {
            @Override
            public void onInteract(FakeEntity fakeEntity, Player player, boolean b) {
                player.performCommand("stats " + data.getUsername());
            }
        });
    }
}
