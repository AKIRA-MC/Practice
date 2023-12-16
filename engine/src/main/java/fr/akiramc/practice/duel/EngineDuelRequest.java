package fr.akiramc.practice.duel;

import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.practice.Practice;
import fr.akiramc.practice.arena.Arena;
import fr.akiramc.practice.arena.EngineArena;
import fr.akiramc.practice.kit.EngineKit;
import fr.akiramc.practice.kit.Kit;
import fr.akiramc.practice.profile.PracticeProfile;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import lombok.Getter;
import org.bukkit.entity.Player;

import java.util.UUID;

@Getter
public class EngineDuelRequest implements DuelRequest {
    private final UUID senderId;
    private final UUID receiverId;
    private final EngineArena arena;
    private final EngineKit kit;

    private final long sentTime = System.currentTimeMillis();

    public EngineDuelRequest(UUID senderId, UUID receiverId, EngineArena arena, EngineKit kit) {
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.arena = arena;
        this.kit = kit;
    }

    @Override
    public boolean isValid() {
        return System.currentTimeMillis() - sentTime < 30000;
    }

    @Override
    public void send(Player player, Player target) {
        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
        Profile targetProfile = API.getProfileHandler().getProfile(target.getUniqueId());

        PracticeProfile practiceProfile = Practice.getProfileHandler().getProfile(player);
        PracticeProfile targetPracticeProfile = Practice.getProfileHandler().getProfile(target);

        player.sendMessage(CC.prefix("Vous avez un envoyé un duel "));
    }
}
