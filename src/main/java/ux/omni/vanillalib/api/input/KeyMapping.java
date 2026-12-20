package ux.omni.vanillalib.api.input;

import ux.omni.vanillalib.api.chat.Component;
import ux.omni.vanillalib.api.resources.Identifier;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class KeyMapping implements Comparable<KeyMapping> {
    private static final Map<String, KeyMapping> ALL = new HashMap<>();
    private final String name;
    private final int defaultKey;
    private final Category category;
    private int keyCode;
    private boolean isDown;
    private int clickCount;

    public KeyMapping(String name, int keyCode, Category category) {
        this.name = name;
        this.keyCode = keyCode;
        this.defaultKey = keyCode;
        this.category = category;
        ALL.put(name, this);
    }

    public boolean isDown() { return isDown; }
    public void setDown(boolean down) {
        if (down && !this.isDown) clickCount++;
        this.isDown = down;
    }

    public boolean consumeClick() {
        if (clickCount == 0) return false;
        clickCount--;
        return true;
    }

    public String getName() { return name; }
    public Category getCategory() { return category; }

    @Override
    public int compareTo(KeyMapping o) {
        return this.name.compareTo(o.name);
    }

    public static record Category(Identifier id) {
        public static final Category MOVEMENT = new Category(Identifier.of("minecraft", "movement"));
        public static final Category MISC = new Category(Identifier.of("minecraft", "misc"));
        public static final Category DEBUG = new Category(Identifier.of("minecraft", "debug"));
    }
}
