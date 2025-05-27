package fr.akiramc.practice.kit.command.types;

import fr.akiramc.bukkit.command.parameter.PType;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.practice.kit.EngineKitHandler;
import fr.akiramc.practice.match.kits.MatchKit;
import lombok.RequiredArgsConstructor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@RequiredArgsConstructor
public class MatchKitType implements PType<MatchKit> {
    private final EngineKitHandler kitHandler;

    @Override
    public MatchKit transform(CommandSender sender, String string) {
        MatchKit kit = Arrays.stream(MatchKit.values()).filter(matchKit -> matchKit.name().equalsIgnoreCase(string)).findFirst().orElse(null);

        if (kit == null) {
            if (sender instanceof Player player) {
                sender.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "match_kit_not_exist", "§cCe match kit n'existe pas."));
            }
            return null;
        }

        return kit;
    }

    @Override
    public List<String> complete(Player sender, String source) {
        List<String> completions = new ArrayList<>();

        for (MatchKit kit : MatchKit.values()) {
            if (kit.name().toLowerCase().startsWith(source.toLowerCase())) {
                completions.add(kit.name());
            }
        }

        return completions;
    }
}
