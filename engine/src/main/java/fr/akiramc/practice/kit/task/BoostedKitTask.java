package fr.akiramc.practice.kit.task;

import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.kit.EngineKitHandler;
import fr.akiramc.practice.kit.Kit;
import fr.akiramc.shared.profile.practice.PracticeSeason;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class BoostedKitTask extends BukkitRunnable {
    private final PracticeEngine practiceEngine;
    private final EngineKitHandler engineKitHandler;

    public BoostedKitTask(PracticeEngine practiceEngine, EngineKitHandler engineKitHandler) {
        this.practiceEngine = practiceEngine;
        this.engineKitHandler = engineKitHandler;

        this.runTaskTimer(practiceEngine, 0L, 30 * 60 * 20L);
    }

    @Override
    public void run() {
        PracticeSeason currentSeason = practiceEngine.getSeasonHandler().getCurrentSeason();
        List<Kit> validKits = engineKitHandler.getKits().stream().filter(kit -> currentSeason.getLadders().contains(kit.getName()))
                .collect(Collectors.toList());
        Collections.shuffle(validKits);
        if (validKits.isEmpty()) {
            return;
        }

        Kit randomKit = validKits.getFirst();
        engineKitHandler.setBoostedKit(randomKit);

        Bukkit.broadcastMessage(" ");
        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            onlinePlayer.sendMessage(CC.translate(onlinePlayer, "message_boosted_kit", randomKit.getName()));
        }
        Bukkit.broadcastMessage(" ");
    }
}
