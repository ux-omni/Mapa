package ux.omni.vanillalib.api.chat;

import java.util.ArrayList;
import java.util.List;

public class MutableComponent implements Component {
    private final ComponentContents contents;
    private final List<Component> siblings = new ArrayList<>();
    private Style style = Style.EMPTY;

    public MutableComponent(ComponentContents contents) {
        this.contents = contents;
    }

    @Override
    public ComponentContents getContents() {
        return contents;
    }

    @Override
    public List<Component> getSiblings() {
        return siblings;
    }

    @Override
    public Style getStyle() {
        return style;
    }

    public MutableComponent setStyle(Style style) {
        this.style = style;
        return this;
    }

    public MutableComponent withStyle(Style style) {
        return setStyle(this.style.applyTo(style));
    }

    public MutableComponent append(String text) {
        return append(Component.literal(text));
    }

    public MutableComponent append(Component component) {
        this.siblings.add(component);
        return this;
    }
}
