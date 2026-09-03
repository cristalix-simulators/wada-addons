package dev.matswuuu.wada.visual.display.item;

import dev.matswuuu.wada.TypeRegistry;
import dev.matswuuu.wada.visual.display.Display;

public interface ItemDisplay extends Display {

    // Generic because ItemStack are different on client and server
    <T> T getItem();

    default boolean isValid() {
        return getItem() != null;
    }

}
