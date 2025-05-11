package dev.matswuuu.wada.menu.donate.element;

import dev.matswuuu.wada.menu.donate.data.TagData;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.element.Flex;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.element.VerticalLayout;
import ru.cristalix.enginex.util.LayoutPriority;
import ru.cristalix.enginex.util.color.Palette;

import java.util.List;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TagLayout extends Flex {

    boolean shortTags;

    public TagLayout(List<TagData> tags, int maxSize, boolean shortTags) {
        super(LayoutPriority.HORIZONTAL, maxSize, 4);
        this.shortTags = shortTags;
        setTags(tags);
    }

    public TagLayout(List<TagData> tags, int maxSize) {
        this(tags, maxSize, false);
    }

    public void setTags(List<TagData> tags) {
        for (val tagData : tags) {
            val tagEmoji = tagData.getEmoji();
            val tagText = tagData.getText();

            val text = shortTags ? tagEmoji : tagEmoji + " " + tagText;
            val textElement = new Text(text);
            val tagElement = new VerticalLayout()
                    .setCarveSize(2)
                    .setColor(Palette.RED)
                    .setInset(8)
                    .addChild(textElement)
                    .setTooltip(tooltip);
            addChild(tagElement);
        }
    }

}
