package dev.matswuuu.wada.menu.donate.element.item;

import dev.matswuuu.wada.element.CompoundDisplay;
import dev.matswuuu.wada.menu.donate.data.item.DonateItemData;
import dev.matswuuu.wada.menu.donate.DonateMenu;
import dev.matswuuu.wada.menu.donate.element.ItemPriceText;
import dev.matswuuu.wada.menu.donate.element.TagLayout;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.event.HoverEvent;
import gg.cristalix.enginex.event.input.MouseLeftReleaseEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DonateElement extends AbstractDonateElement {

    DonateItemData itemData;
    @Getter
    ItemPriceText itemPriceText;

    public DonateElement(DonateMenu donateMenu, DonateItemData itemData) {
        super(donateMenu);
        this.itemData = itemData;
        val palette = donateMenu.getPalette();

        val tagsLayout = new TagLayout(itemData.getTags(), 250, true, palette)
                .setPos(new V3(14, 14));

        val display = itemData.getImage() == null ?
                new CompoundDisplay(itemData.getItemStack()) : new CompoundDisplay(itemData.getImage());
        display.getElement()
                .setSize(new V3(96, 96))
                .setPos(new V3(0, -28))
                .setOriginAndAlign(Relative.CENTER);

        val itemNameText = new Text(itemData.getName())
                .setAutoSkip(190);
        itemPriceText = new ItemPriceText(donateMenu, itemData);

        val textLayout = new VerticalLayout()
                .setSpacing(8)
                .setPos(new V3(14, -14))
                .setOriginAndAlign(Relative.BOTTOM_LEFT)
                .addChild(itemNameText, itemPriceText);

        setSize(new V3(222, 242));
        if (itemData.getRarityColor() != null) {
            setOutlineGradientColor(itemData.getRarityColor());
            setOutlineGradientHeight(0.25);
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
            val hover = event.isHover();
            Animation.play(
                    this,
                    "scale-hover",
                    Animation.DEFAULT_ANIMATION_SPEED,
                    hover ? Animation.DEFAULT_OUT_ANIMATION : Animation.DEFAULT_IN_ANIMATION,
                    (element, progress) -> {
                        if (!hover) progress = 1 - progress;

                        val palette = donateMenu.getPalette();
                        val targetColor = isHover ? palette.getItemHoverBackgroundColor() : palette.getItemBackgroundColor();
                        val targetOutlineColor = isHover ? palette.getItemHoverOutlineColor() : palette.getItemOutlineColor();
                        setColor(getColor().lerpRGB(targetColor, progress));
                        setOutlineColor(getOutlineColor().lerpRGB(targetOutlineColor, progress));
                        setOutlineGradientHeight(0.25 + 0.35 * progress);
                    }
            );
        });
    }

}
