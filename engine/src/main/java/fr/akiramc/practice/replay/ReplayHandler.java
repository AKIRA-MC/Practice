package fr.akiramc.practice.replay;

import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.replay.collection.ReplayCollection;

import java.util.function.Consumer;

public class ReplayHandler {
    private final PracticeEngine practiceEngine;

    private final ReplayCollection replayCollection;

    public ReplayHandler(PracticeEngine practiceEngine) {
        this.practiceEngine = practiceEngine;
        this.replayCollection = new ReplayCollection(practiceEngine);
    }

    public void loadReplay(String id, Consumer<Replay> consumer) {
        replayCollection.loadReplay(id).subscribe(consumer);
    }

    public void exists(String id, Consumer<Boolean> consumer) {
        replayCollection.exists(id).subscribe(consumer);
    }

    public void saveReplay(Replay replay) {
        replayCollection.saveReplay(replay).subscribe(_ -> replay.destroy());
    }
}
