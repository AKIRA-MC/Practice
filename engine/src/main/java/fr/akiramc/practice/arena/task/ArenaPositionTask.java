package fr.akiramc.practice.arena.task;

import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.arena.Arena;
import fr.akiramc.practice.arena.ArenaPosition;
import fr.akiramc.practice.arena.EngineArena;
import fr.akiramc.practice.arena.EngineArenaHandler;

import java.util.concurrent.TimeUnit;

public class ArenaPositionTask implements Runnable {
    private final PracticeEngine practiceEngine;
    private final EngineArenaHandler arenaHandler;

    public ArenaPositionTask(PracticeEngine practiceEngine, EngineArenaHandler arenaHandler) {
        this.practiceEngine = practiceEngine;
        this.arenaHandler = arenaHandler;

        practiceEngine.getExecutorService().scheduleAtFixedRate(this, 5_000, 50, TimeUnit.MILLISECONDS);
    }

    @Override
    public void run() {
        for (Arena arena : arenaHandler.getArenas()) {
            EngineArena engineArena = (EngineArena) arena;

            if (engineArena.getArenaPosition() == null || engineArena.getArenaPosition().getSnapshot() == null) {
                continue;
            }

            if (arena.getFreePositions().size() <= 3) {
                ArenaPosition arenaPosition = arena.createNewPosition();
                arena.addPosition(arenaPosition);
            }
        }
    }
}
