package dev.matswuuu.wada.menu.donate.element.item;

import dev.matswuuu.wada.WadaAddonsTexture;
import dev.matswuuu.wada.element.RarityHighlight;
import dev.matswuuu.wada.menu.donate.DonateMenu;
import dev.matswuuu.wada.menu.donate.data.DonateMenuPalette;
import dev.matswuuu.wada.menu.donate.data.item.SpecialItemData;
import dev.matswuuu.wada.menu.donate.element.ItemPriceText;
import dev.matswuuu.wada.menu.donate.element.TagLayout;
import dev.matswuuu.wada.util.ImageUtil;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.element.Image;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.layout.type.Flex;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.event.HoverEvent;
import gg.cristalix.enginex.event.input.MouseLeftReleaseEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;

public class SpecialDonateElement extends AbstractDonateElement {

    private final SpecialItemData itemData;
    private final CarvedRectangle tileCarved;

    public SpecialDonateElement(DonateMenu donateMenu, SpecialItemData itemData) {
        super(donateMenu);
        this.itemData = itemData;
        DonateMenuPalette palette = donateMenu.getPalette();

        Flex tagsLayout = new TagLayout(itemData.getTags(), 270, palette)
                .setPos(new V3(8, -8))
                .setOriginAndAlign(Relative.BOTTOM_LEFT);
        Image bannerImage = new Image()
                .setCarveSize(4)
                .setCarveCorners(true, true, false, false)
                .setOutline(2)
                .setOutlineColor(palette.getBannerOutlineColor())
                .setSize(new V3(350, 118))
                .addChild(tagsLayout);
        ImageUtil.setTexture(bannerImage, itemData.getBannerImage());

        Text itemNameText = new Text(itemData.getName());
        ItemPriceText itemPriceText = new ItemPriceText(donateMenu, itemData);
        VerticalLayout textLayout = new VerticalLayout()
                .setSpacing(8)
                .setPos(new V3(14, 10))
                .addChild(itemNameText, itemPriceText);

        tileCarved = new CarvedRectangle()
                .setCarveCorners(false, false, true, true)
                .setColor(palette.getItemBackgroundColor())
                .setOutlineColor(palette.getItemOutlineColor())
                .setSize(new V3(350, 60))
                .setOriginAndAlign(Relative.BOTTOM_LEFT)
                .addChild(textLayout);

        if (itemData.getRarityColor() != null) {
            tileCarved.setOutlineGradientColor(itemData.getRarityColor());
            tileCarved.setOutlineGradientHeight(0.2);

            RarityHighlight rarityHighlight = new RarityHighlight();
            rarityHighlight.setTexture(WadaAddonsTexture.RARITY, new V3(250, 100), 1)
                    .setRarityColor(itemData.getRarityColor())
                    .setTextureOriginAndAlign(Relative.BOTTOM)
                    .setSize(getSize());
            tileCarved.addChild(rarityHighlight);
        }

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
            boolean hover = event.isHover();
            Animation.play(
                    tileCarved,
                    "scale-hover",
                    Animation.DEFAULT_ANIMATION_SPEED,
                    hover ? Animation.DEFAULT_OUT_ANIMATION : Animation.DEFAULT_IN_ANIMATION,
                    (element, progress) -> {
                        if (!hover) progress = 1 - progress;

                        DonateMenuPalette palette = donateMenu.getPalette();
                        Color targetColor = isHover ? palette.getItemHoverBackgroundColor() : palette.getItemBackgroundColor();
                        Color targetOutlineColor = isHover ? palette.getItemHoverOutlineColor() : palette.getItemOutlineColor();
                        element.setColor(element.getColor().lerpRGB(targetColor, progress))
                                .setOutlineColor(element.getOutlineColor().lerpRGB(targetOutlineColor, progress))
                                .setOutlineGradientHeight(0.25 + 0.35 * progress);
                    }
            );
        });
    }

}
