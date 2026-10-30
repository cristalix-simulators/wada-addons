package dev.matswuuu.wada.menu.donate.element;

import dev.matswuuu.wada.menu.donate.data.DonateMenuPalette;
import dev.matswuuu.wada.menu.donate.data.TagData;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.layout.LayoutPriority;
import gg.cristalix.enginex.element.layout.type.Flex;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.util.TextUtil;

import java.util.List;

public class TagLayout extends Flex {

    private final boolean shortTags;
    private final DonateMenuPalette palette;

    public TagLayout(List<TagData> tags, int maxSize, boolean shortTags, DonateMenuPalette palette) {
        super(LayoutPriority.HORIZONTAL, maxSize, 4);
        this.shortTags = shortTags;
        this.palette = palette;
        setTags(tags);
    }

    public TagLayout(List<TagData> tags, int maxSize, DonateMenuPalette palette) {
        this(tags, maxSize, false, palette);
    }

    public void setTags(List<TagData> tags) {
        for (TagData tagData : tags) {
            String tagEmoji = TextUtil.getLocalizedText(tagData.getEmoji());
            String tagText = TextUtil.getLocalizedText(tagData.getText());

            String text = shortTags ? tagEmoji : tagEmoji + " " + tagText;
            Text textElement = new Text(text)
                    .setColor(tagData.getTextColor() == null ? palette.getTagTextColor() : tagData.getTextColor());
            VerticalLayout tagElement = new VerticalLayout()
                    .setCarveSize(2)
                    .setColor(tagData.getColor() == null ? palette.getTagBackgroundColor() : tagData.getColor())
                    .setInset(8)
                    .addChild(textElement)
                    .setTooltip(tooltip);
            addChild(tagElement);
        }
    }

}
