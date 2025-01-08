package fr.akiramc.practice.tablist.thread;

import fr.akiramc.practice.tablist.TablistHandler;
import fr.akiramc.practice.tablist.setup.TabLayout;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;

@Log4j2
@RequiredArgsConstructor
public class TablistThread extends Thread {
    private final TablistHandler handler;

    @Override
    public void run() {
        while (true) {
            try {
                this.tick();
            } catch (Exception e) {
                e.printStackTrace();
            }

            try {
                Thread.sleep(handler.getTicks() * 50L);
            } catch (InterruptedException e) {
                //
            }
        }
    }

    private void tick() {
        for (TabLayout layout : handler.getLayoutMapping().values()) {
            layout.refresh();
        }
    }
}