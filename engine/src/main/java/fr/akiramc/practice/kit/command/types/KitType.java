package fr.akiramc.practice.kit.command.types;

import fr.akiramc.bukkit.command.parameter.PType;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.practice.kit.EngineKitHandler;
import fr.akiramc.practice.kit.Kit;
import lombok.RequiredArgsConstructor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
public class KitType implements PType<Kit> {
    private final EngineKitHandler kitHandler;

    @Override
    public Kit transform(CommandSender sender, String string) {
        Kit kit = kitHandler.getKit(string);

        if (kit == null) {
            if (sender instanceof Player player) {
                sender.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "kit_not_exist", "§cCe kit n'existe pas."));
            }
            return null;
        }

        return kit;
    }

    @Override
    public List<String> complete(Player sender, String source) {
        List<String> completions = new ArrayList<>();

        for (Kit kit : kitHandler.getKits()) {
            if (kit.getName(false).toLowerCase().startsWith(source.toLowerCase())) {
                completions.add(kit.getName(false));
            }
        }

        return (completions);
    }
}
