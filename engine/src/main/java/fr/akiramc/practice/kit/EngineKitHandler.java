package fr.akiramc.practice.kit;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.command.CommandHandler;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.kit.collection.KitCollection;
import fr.akiramc.practice.kit.command.KitCommand;
import fr.akiramc.practice.kit.command.types.KitType;
import fr.akiramc.practice.kit.command.types.MatchKitType;
import fr.akiramc.practice.kit.task.BoostedKitTask;
import fr.akiramc.practice.match.kits.MatchKit;
import lombok.Getter;
import lombok.Setter;

import java.util.*;

@Getter
@Setter
public class EngineKitHandler implements KitHandler {
    private final PracticeEngine practiceEngine;

    private final KitCollection kitCollection;

    private final Map<String, EngineKit> kits = new HashMap<>();

    private Kit boostedKit = null;

    public EngineKitHandler(PracticeEngine practiceEngine) {
        this.practiceEngine = practiceEngine;

        this.kitCollection = new KitCollection();
        List<EngineKit> kits = this.kitCollection.findAll(EngineKit.class).collectList().block();
        if (kits == null) {
            return;
        }

        kits.forEach(kit -> {
            this.kits.put(kit.getName(false), kit);

            if (kit.getName().equals("Sumo")) {
                kit.setSumo(true);
            }
        });

        CommandHandler commandHandler = BukkitAPI.getCommandHandler();
        commandHandler.registerType(new KitType(this), Kit.class);
        commandHandler.registerType(new MatchKitType(this), MatchKit.class);
        commandHandler.registerCommandWithSubCommands(new KitCommand(practiceEngine, this));

        new BoostedKitTask(practiceEngine, this);
    }

    @Override
    public Collection<Kit> getKits() {
        return Collections.unmodifiableCollection(this.kits.values());
    }

    @Override
    public EngineKit getKit(String name) {
        for (String s : kits.keySet()) {
            if (s.equalsIgnoreCase(name)) {
                return kits.get(s);
            }
        }
        return null;
    }

    @Override
    public void addKit(Kit kit) {
        this.kits.put(kit.getName(), (EngineKit) kit);
    }

    @Override
    public void removeKit(Kit kit) {
        this.kits.remove(kit.getName());

        this.kitCollection.deleteKit((EngineKit) kit).subscribe();
    }

    @Override
    public void saveKit(Kit kit) {
        this.kitCollection.updateKit((EngineKit) kit).subscribe();
    }
}
