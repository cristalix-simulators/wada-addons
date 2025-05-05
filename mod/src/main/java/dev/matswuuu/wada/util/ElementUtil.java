package dev.matswuuu.wada.util;

import lombok.experimental.UtilityClass;
import ru.cristalix.enginex.element.AbstractElement;
import ru.cristalix.enginex.util.math.V3;

@UtilityClass
public class ElementUtil {

    public V3 calculateSize(AbstractElement<?> element, V3 inset, double spacing) {
        double currentOffset = 0;
        double maxX = 0;
        for (AbstractElement<?> child : element.getChildren()) {
            if (!child.isEnabled()) continue;

            double sizeX = child.getSize().getX();
            if (sizeX > maxX) maxX = sizeX;
            currentOffset += child.getSize().getY() + spacing;
        }

        return new V3(maxX + inset.getX() * 2, currentOffset + inset.getY() * 2);
    }

}
