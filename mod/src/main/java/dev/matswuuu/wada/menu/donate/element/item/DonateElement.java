package dev.matswuuu.wada.menu.donate.element.item;

import dev.matswuuu.wada.WadaAddonsTexture;
import dev.matswuuu.wada.element.CompoundDisplay;
import dev.matswuuu.wada.element.RarityHighlight;
import dev.matswuuu.wada.menu.donate.data.DonateMenuPalette;
import dev.matswuuu.wada.menu.donate.data.item.DonateItemData;
import dev.matswuuu.wada.menu.donate.DonateMenu;
import dev.matswuuu.wada.menu.donate.element.ItemPriceText;
import dev.matswuuu.wada.menu.donate.element.TagLayout;
import dev.matswuuu.wada.util.ImageUtil;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.element.Image;
import gg.cristalix.enginex.element.mask.Mask;
import lombok.Getter;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.event.HoverEvent;
import gg.cristalix.enginex.event.input.MouseLeftReleaseEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.layout.type.Flex;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;

public class DonateElement extends AbstractDonateElement {

    private final DonateItemData itemData;
    @Getter
    private final ItemPriceText itemPriceText;

    public DonateElement(DonateMenu donateMenu, DonateItemData itemData) {
        super(donateMenu);
        this.itemData = itemData;
        DonateMenuPalette palette = donateMenu.getPalette();

        Flex tagsLayout = new TagLayout(itemData.getTags(), 250, true, palette)
                .setPos(new V3(14, 14));

        CompoundDisplay display = itemData.getImage() == null ?
                new CompoundDisplay(itemData.getItemStack()) : new CompoundDisplay(itemData.getImage());
        display.getElement()
                .setSize(new V3(96, 96))
                .setPos(new V3(0, -28))
                .setOriginAndAlign(Relative.CENTER);

        Text itemNameText = new Text(itemData.getName())
                .setAutoSkip(190);
        itemPriceText = new ItemPriceText(donateMenu, itemData);

        VerticalLayout textLayout = new VerticalLayout()
                .setSpacing(8)
                .setPos(new V3(14, -14))
                .setOriginAndAlign(Relative.BOTTOM_LEFT)
                .addChild(itemNameText, itemPriceText);

        setSize(new V3(222, 242));
        if (itemData.getRarityColor() != null) {
            setOutlineGradientColor(itemData.getRarityColor());
            setOutlineGradientHeight(0.2);

            RarityHighlight rarityHighlight = new RarityHighlight();
            rarityHighlight.setTexture(WadaAddonsTexture.RARITY, new V3(250, 100), 1)
                    .setRarityColor(itemData.getRarityColor())
                    .setTextureOriginAndAlign(Relative.BOTTOM)
                    .setSize(getSize());
            addChild(rarityHighlight);
        }
        setColor(palette.getItemBackgroundColor());
        setOutlineColor(palette.getItemOutlineColor());
        setOriginAndAlign(Relative.CENTER);
        addChild(tagsLayout, display.getElement(), textLayout);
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
                    this,
                    "scale-hover",
                    Animation.DEFAULT_ANIMATION_SPEED,
                    hover ? Animation.DEFAULT_OUT_ANIMATION : Animation.DEFAULT_IN_ANIMATION,
                    (element, progress) -> {
                        if (!hover) progress = 1 - progress;

                        DonateMenuPalette palette = donateMenu.getPalette();
                        Color targetColor = isHover ? palette.getItemHoverBackgroundColor() : palette.getItemBackgroundColor();
                        Color targetOutlineColor = isHover ? palette.getItemHoverOutlineColor() : palette.getItemOutlineColor();
                        setColor(getColor().lerpRGB(targetColor, progress));
                        setOutlineColor(getOutlineColor().lerpRGB(targetOutlineColor, progress));
                        setOutlineGradientHeight(0.2 + 0.3 * progress);
                    }
            );
        });
    }

}
