package dev.matswuuu.wada.visual.display;

import dev.matswuuu.wada.TypeRegistry;
import dev.matswuuu.wada.visual.display.item.ItemDisplay;
import dev.matswuuu.wada.visual.display.model.ModelDisplay;
import dev.matswuuu.wada.visual.display.texture.TextureDisplay;
import dev.matswuuu.wada.visual.display.text.TextDisplay;

public interface Display {

    TypeRegistry<Display> REGISTRY = new TypeRegistry<>(Display.class, map -> {
        map.put(TextureDisplay.TYPE, TextureDisplay.class);
        map.put(ModelDisplay.TYPE, ModelDisplay.class);
        map.put(TextDisplay.TYPE, TextDisplay.class);
    });

    String getType();

    Display copy();

}
