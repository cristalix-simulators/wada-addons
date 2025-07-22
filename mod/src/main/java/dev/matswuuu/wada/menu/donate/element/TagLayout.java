package dev.matswuuu.wada.menu.donate.element;

import dev.matswuuu.wada.menu.donate.data.TagData;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import gg.cristalix.enginex.element.layout.type.Flex;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.layout.LayoutPriority;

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
            val textElement = new Text(text)
                    .setColor(tagData.getTextColor());
            val tagElement = new VerticalLayout()
                    .setCarveSize(2)
                    .setColor(tagData.getBackgroundColor())
                    .setInset(8)
                    .addChild(textElement)
                    .setTooltip(tooltip);
            addChild(tagElement);
        }
    }

}
