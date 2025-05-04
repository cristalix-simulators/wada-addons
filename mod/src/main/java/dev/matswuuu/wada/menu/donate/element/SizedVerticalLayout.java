package dev.matswuuu.wada.menu.donate.element;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.element.VerticalLayout;
import ru.cristalix.enginex.util.math.V3;

@Accessors(chain = true)
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SizedVerticalLayout extends VerticalLayout {

    V3 minSize;

    @Override
    public void rescale() {
        super.rescale();
        if (minSize == null) return;

        val x = Math.max(minSize.getX(), size.getX());
        val y = Math.max(minSize.getY(), size.getY());
        setSize(new V3(x, y));
    }

}
