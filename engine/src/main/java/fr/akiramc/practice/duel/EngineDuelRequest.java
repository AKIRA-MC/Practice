package fr.akiramc.practice.duel;

import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.arena.EngineArena;
import fr.akiramc.practice.kit.EngineKit;
import fr.akiramc.practice.profile.PracticeProfile;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import lombok.Getter;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.entity.Player;

import java.util.UUID;

@Getter
public class EngineDuelRequest implements DuelRequest {
    private final PracticeEngine practiceEngine;

    private final UUID senderId;
    private final UUID receiverId;
    private final EngineArena arena;
    private final EngineKit kit;

    private final long sentTime = System.currentTimeMillis();

    public EngineDuelRequest(PracticeEngine practiceEngine, UUID senderId, UUID receiverId, EngineArena arena, EngineKit kit) {
        this.practiceEngine = practiceEngine;
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.arena = arena;
        this.kit = kit;
    }

    @Override
    public boolean isValid() {
        return System.currentTimeMillis() - sentTime < 15_000;
    }

    @Override
    public void send(Player player, Player target) {
        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
        Profile targetProfile = API.getProfileHandler().getProfile(target.getUniqueId());

        PracticeProfile targetPracticeProfile = practiceEngine.getProfileHandler().getProfile(target);
        targetPracticeProfile.addDuelRequest(this);

        PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player);
        if (practiceProfile.getLastDuelKit() != null) {
            practiceProfile.setLastDuelKit(null);
            practiceProfile.setLastDuelUniqueId(null);
            if (practiceProfile.isInLobby()) {
                practiceProfile.refreshInventory();
            }
        }

        player.sendMessage(CC.prefix("Vous avez un envoyé un duel à " +
                (targetPracticeProfile.isInParty() ? "la party de " : "") +
                targetProfile.getDisplayPrefix().substring(0, 2) + targetProfile.getDisplayName() +
                " §favec le kit " + "§e" + kit.getName() + " §fet l'arène §e" + arena.getFormattedName() + "§f.", CC.AKIRA_PREFIX));
        TextComponent clickMe = this.getClickableComponent(player, targetPracticeProfile, profile);

        target.spigot().sendMessage(clickMe);
    }

    private TextComponent getClickableComponent(Player player, PracticeProfile targetPracticeProfile, Profile profile) {
        TextComponent clickMe = new TextComponent(CC.prefix((targetPracticeProfile.isInParty() ? "La party de " : "") +
                profile.getDisplayPrefix().substring(0, 2) + profile.getDisplayName() +
                (targetPracticeProfile.isInParty() ? " §8(§7" + targetPracticeProfile.getParty().getMembers().size() + "§8)" : "") +
                " §fvous a envoyé un duel avec le kit §e" + kit.getName() + " §fsur l'arène §e" + arena.getFormattedName() + "§f. §a[§2§l✔ §aAccepter]", CC.AKIRA_PREFIX));
        clickMe.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/accept " + player.getName()));
        return clickMe;
    }
}
