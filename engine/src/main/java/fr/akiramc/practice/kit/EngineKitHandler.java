package fr.akiramc.practice.kit;

import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.kit.collection.KitCollection;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class EngineKitHandler implements KitHandler {
    private final PracticeEngine practiceEngine;

    private final KitCollection kitCollection;

    private final Map<String, EngineKit> kits = new HashMap<>();

    public EngineKitHandler(PracticeEngine practiceEngine) {
        this.practiceEngine = practiceEngine;

        this.kitCollection = new KitCollection();

        this.kitCollection.findAll(EngineKit.class).subscribe(kit -> this.kits.put(kit.getName(), kit), throwable -> {
        }, () -> this.practiceEngine.getArenaHandler().loadArenas());
    }

    @Override
    public Collection<Kit> getKits() {
        return Collections.unmodifiableCollection(this.kits.values());
    }

    @Override
    public EngineKit getKit(String name) {
        return this.kits.get(name);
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
