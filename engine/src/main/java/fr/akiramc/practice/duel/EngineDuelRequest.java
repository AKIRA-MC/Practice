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
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.UUID;

@Getter
public class EngineDuelRequest implements DuelRequest {
    private final PracticeEngine practiceEngine;

    private final UUID senderId;
    private final UUID receiverId;
    private final EngineArena arena;
    private final EngineKit kit;
    private final int bestOf;
    private final boolean randomArena;

    private final long sentTime = System.currentTimeMillis();

    public EngineDuelRequest(PracticeEngine practiceEngine, UUID senderId, UUID receiverId, EngineArena arena, EngineKit kit, int bestOf, boolean randomArena) {
        this.practiceEngine = practiceEngine;
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.arena = arena;
        this.kit = kit;
        this.bestOf = bestOf;
        this.randomArena = randomArena;
    }

    @Override
    public boolean isValid() {
        return System.currentTimeMillis() - sentTime < 15_000;
    }

    @Override
    public void send(Player player, Player target) {
        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
        Profile targetProfile = API.getProfileHandler().getProfile(target.getUniqueId());

        PracticeProfile senderPracticeProfile = practiceEngine.getProfileHandler().getProfile(player);
        PracticeProfile targetPracticeProfile = practiceEngine.getProfileHandler().getProfile(target);
        targetPracticeProfile.addDuelRequest(this);

        if (targetPracticeProfile.isInParty()) {
            player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "duel_request_sent_party",
                    "Vous avez un envoyé un duel à la party de {0} §7(§a{1}§7) §favec le kit §e{2} §fet l'arène §e{3}{4}",
                    targetPracticeProfile.getNameColor() + targetProfile.getDisplayName(),
                    String.valueOf(targetPracticeProfile.getParty().getMembers().size()),
                    kit.getName(),
                    arena.getFormattedName(),
                    bestOf == 1 ? "§f." : " " + CC.translate(player, "best_of") + " " + bestOf + "§f."));
        } else {
            player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "duel_request_sent",
                    "Vous avez un envoyé un duel à {0} §favec le kit §e{1} §fet l'arène §e{2}{3}",
                    targetPracticeProfile.getNameColor() + targetProfile.getDisplayName(),
                    kit.getName(),
                    arena.getFormattedName(),
                    bestOf == 1 ? "§f." : " " + CC.translate(player, "best_of") + " " + bestOf + "§f."));
        }
        player.playSound(player.getLocation(), Sound.ORB_PICKUP, 1f, 1f);

        target.spigot().sendMessage(this.getClickableComponent(target, player, senderPracticeProfile, targetPracticeProfile, profile));
    }

    private TextComponent getClickableComponent(Player target, Player player, PracticeProfile senderPracticeProfile, PracticeProfile targetPracticeProfile, Profile profile) {
        TextComponent clickMe;

        if (targetPracticeProfile.isInParty()) {
            clickMe = new TextComponent(CC.translateOrDefault(CC.AKIRA_PREFIX, target, "duel_request_received_party",
                    "La party de {0}{1} §fvous a envoyé un duel avec le kit §e{2} §fsur l'arène §e{3}{4} §a[§2§l✔ §aAccepter]",
                    senderPracticeProfile.getNameColor() + profile.getDisplayName(),
                    " §8(§7" + targetPracticeProfile.getParty().getMembers().size() + "§8)",
                    kit.getName(),
                    arena.getFormattedName(),
                    bestOf == 1 ? "§f." : " §fen §6Best of " + bestOf + "§f."));
        } else {
            clickMe = new TextComponent(CC.translateOrDefault(CC.AKIRA_PREFIX, target, "duel_request_received",
                    "{0} §fvous a envoyé un duel avec le kit §e{1} §fsur l'arène §e{2}{3} §a[§2§l✔ §aAccepter]",
                    senderPracticeProfile.getNameColor() + profile.getDisplayName(),
                    kit.getName(),
                    arena.getFormattedName(),
                    bestOf == 1 ? "§f." : " §fen §6Best of " + bestOf + "§f."));
        }
        clickMe.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/accept " + player.getName()));
        return clickMe;
    }
}
