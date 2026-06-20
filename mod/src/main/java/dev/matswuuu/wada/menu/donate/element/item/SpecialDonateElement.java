package dev.matswuuu.wada.menu.donate.element.item;

import dev.matswuuu.wada.menu.donate.DonateMenu;
import dev.matswuuu.wada.menu.donate.data.item.SpecialItemData;
import dev.matswuuu.wada.menu.donate.element.ItemPriceText;
import dev.matswuuu.wada.menu.donate.element.TagLayout;
import dev.matswuuu.wada.util.ImageUtil;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.Image;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.event.HoverEvent;
import gg.cristalix.enginex.event.input.MouseLeftReleaseEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SpecialDonateElement extends AbstractDonateElement {

    SpecialItemData itemData;
    CarvedRectangle tileCarved;

    public SpecialDonateElement(DonateMenu donateMenu, SpecialItemData itemData) {
        super(donateMenu);
        this.itemData = itemData;
        val palette = donateMenu.getPalette();

        val tagsLayout = new TagLayout(itemData.getTags(), 270, palette)
                .setPos(new V3(8, -8))
                .setOriginAndAlign(Relative.BOTTOM_LEFT);
        val bannerImage = new Image()
                .setCarveSize(4)
                .setCarveCorners(true, true, false, false)
                .setOutline(2)
                .setOutlineColor(palette.getBannerOutlineColor())
                .setSize(new V3(350, 118))
                .addChild(tagsLayout);
        ImageUtil.setTexture(bannerImage, itemData.getBannerImage());

        val itemNameText = new Text(itemData.getName());
        val itemPriceText = new ItemPriceText(donateMenu, itemData);
        val textLayout = new VerticalLayout()
                .setSpacing(8)
                .setPos(new V3(14, 10))
                .addChild(itemNameText, itemPriceText);

        tileCarved = new CarvedRectangle()
                .setCarveCorners(false, false, true, true)
                .setOutlineGradientColor(itemData.getRarityColor())
                .setOutlineGradientHeight(0.6)
                .setColor(palette.getItemBackgroundColor())
                .setOutlineColor(palette.getItemOutlineColor())
                .setSize(new V3(350, 60))
                .setOriginAndAlign(Relative.BOTTOM_LEFT)
                .addChild(textLayout);

        setSize(new V3(350, 178));
        setOriginAndAlign(Relative.CENTER);
        addChild(bannerImage, tileCarved);
    }

    @Override
    protected void registerEvents() {
        super.registerEvents();
        registerEvent(MouseLeftReleaseEvent.class, event ->
                donateMenu.openItem(itemData)
        );
        registerEvent(HoverEvent.class, event -> {
            val hover = event.isHover();
            Animation.play(
                    tileCarved,
                    "scale-hover",
                    Animation.DEFAULT_ANIMATION_SPEED,
                    hover ? Animation.DEFAULT_OUT_ANIMATION : Animation.DEFAULT_IN_ANIMATION,
                    (element, progress) -> {
                        if (!hover) progress = 1 - progress;

                        val palette = donateMenu.getPalette();
                        val targetColor = isHover ? palette.getItemHoverBackgroundColor() : palette.getItemBackgroundColor();
                        val targetOutlineColor = isHover ? palette.getItemHoverOutlineColor() : palette.getItemOutlineColor();
                        element.setColor(element.getColor().lerpRGB(targetColor, progress))
                                .setOutlineColor(element.getOutlineColor().lerpRGB(targetOutlineColor, progress))
                                .setOutlineGradientHeight(0.25 + 0.35 * progress);
                    }
            );
        });
    }

}
