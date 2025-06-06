package dev.matswuuu.wada.menu.donate.element.item;

import dev.matswuuu.wada.menu.donate.data.item.DonateItemData;
import dev.matswuuu.wada.menu.donate.DonateMenu;
import dev.matswuuu.wada.menu.donate.element.ItemPriceText;
import dev.matswuuu.wada.menu.donate.element.TagLayout;
import dev.matswuuu.wada.util.ImageUtil;
import dev.matswuuu.wada.util.WadaUtil;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.element.*;
import gg.cristalix.enginex.event.HoverEvent;
import gg.cristalix.enginex.event.input.MouseLeftReleaseEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.Image;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DonateElement extends AbstractDonateElement {

    DonateItemData itemData;
    @Getter
    ItemPriceText itemPriceText;

    public DonateElement(DonateMenu donateMenu, DonateItemData itemData) {
        super(donateMenu);
        this.itemData = itemData;

        val tagsLayout = new TagLayout(itemData.getTags(), 250, true)
                .setPos(new V3(14, 14));
        val itemImage = new Image()
                .setSize(new V3(96, 96))
                .setPos(new V3(0, -28))
                .setOriginAndAlign(Relative.CENTER);
        ImageUtil.setTexture(itemImage, itemData.getImage());
        val itemNameText = new Text(itemData.getName())
                .setAutoSkip(190);
        itemPriceText = new ItemPriceText(donateMenu, itemData);

        val textLayout = new VerticalLayout()
                .setSpacing(8)
                .setPos(new V3(14, -14))
                .setOriginAndAlign(Relative.BOTTOM_LEFT)
                .addChild(itemNameText, itemPriceText);

        setSize(new V3(222, 242));
        setOutlineGradientColor(itemData.getRarityColor());
        setOutlineGradientHeight(0.25);
        setColor(WadaUtil.BACKGROUND_COLOR);
        setOutlineColor(WadaUtil.BACKGROUND_COLOR_OUTLINE);
        setOriginAndAlign(Relative.CENTER);
        addChild(tagsLayout, itemImage, textLayout);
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
                    this,
                    "scale-hover",
                    Animation.DEFAULT_ANIMATION_SPEED,
                    hover ? Animation.DEFAULT_OUT_ANIMATION : Animation.DEFAULT_IN_ANIMATION,
                    (element, progress) -> {
                        if (!hover) progress = 1 - progress;

                        val targetColor = isHover ? WadaUtil.BACKGROUND_COLOR_HOVERED : WadaUtil.BACKGROUND_COLOR;
                        val targetOutlineColor = isHover ? WadaUtil.BACKGROUND_COLOR_OUTLINE_HOVERED : WadaUtil.BACKGROUND_COLOR_OUTLINE;
                        setColor(getColor().progressTo(targetColor, progress));
                        setOutlineColor(getOutlineColor().progressTo(targetOutlineColor, progress));
                        setOutlineGradientHeight(0.25 + 0.35 * progress);
                    }
            );
        });
    }

}
