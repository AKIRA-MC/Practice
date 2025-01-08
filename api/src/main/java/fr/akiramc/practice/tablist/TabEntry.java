package fr.akiramc.practice.tablist;

import fr.akiramc.bukkit.util.Skin;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Getter
@Setter
@Accessors(chain = true)
public class TabEntry {
    private final int x, y;
    private String text;
    private int ping = 0;
    private Skin skin = null;

    public TabEntry(int x, int y, String text) {
        this.x = x;
        this.y = y;
        this.text = text;
    }

    public TabEntry(int x, int y, String text, int ping) {
        this.x = x;
        this.y = y;
        this.text = text;
        this.ping = ping;
    }

    public TabEntry(int x, int y, String text, Skin skin) {
        this.x = x;
        this.y = y;
        this.text = text;
        this.skin = skin;
    }

    public TabEntry(int x, int y, String text, int ping, Skin skin) {
        this.x = x;
        this.y = y;
        this.text = text;
        this.ping = ping;
        this.skin = skin;
    }
}