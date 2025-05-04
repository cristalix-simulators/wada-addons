package dev.matswuuu.wada.menu.donate.element;

import dev.matswuuu.wada.menu.donate.TagData;
import lombok.val;
import ru.cristalix.enginex.element.Flex;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.element.VerticalLayout;
import ru.cristalix.enginex.util.LayoutPriority;
import ru.cristalix.enginex.util.color.Palette;

import java.util.List;

public class TagLayout extends Flex {

    public TagLayout(List<TagData> tags) {
        super(LayoutPriority.HORIZONTAL, 258, 4);

        for (val tagData : tags) {
            val text = new Text(tagData.getValue());
            val tagElement = new VerticalLayout()
                    .setColor(Palette.RED)
                    .setInset(8)
                    .addChild(text)
                    .setTooltip(tooltip);
            addChild(tagElement);
        }
    }

}
