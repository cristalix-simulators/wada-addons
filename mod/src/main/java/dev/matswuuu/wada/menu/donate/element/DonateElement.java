package dev.matswuuu.wada.menu.donate.element;

import dev.matswuuu.wada.menu.donate.DonateItemData;
import dev.matswuuu.wada.menu.donate.DonateMenu;
import dev.matswuuu.wada.util.ImageUtil;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import org.checkerframework.checker.units.qual.A;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.animation.EasingFunc;
import ru.cristalix.enginex.animation.simple.SimpleAnimation;
import ru.cristalix.enginex.animation.simple.SimpleAnimationBuilder;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.event.HoverEvent;
import ru.cristalix.enginex.event.element.ScrollViewLayoutElementHiddenEvent;
import ru.cristalix.enginex.event.input.MouseLeftReleaseEvent;
import ru.cristalix.enginex.event.tick.PostRenderEvent;
import ru.cristalix.enginex.util.Parent;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.MathUtil;
import ru.cristalix.enginex.util.math.V3;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DonateElement extends Mask {

    DonateMenu donateMenu;
    DonateItemData itemData;
    Text itemText;

    @NonFinal
    boolean loadElement;

    public DonateElement(DonateMenu donateMenu, DonateItemData itemData) {
        this.donateMenu = donateMenu;
        this.itemData = itemData;

        val tagsLayout = new TagLayout(itemData.getTags())
                .setPos(new V3(14, 14));
        val itemImage = new Image()
                .setSize(new V3(96, 96))
                .setOriginAndAlign(Relative.CENTER);
        ImageUtil.setTexture(itemImage, itemData.getImage());
        itemText = new Text(itemData.getName(), "\uE0FB " + itemData.getPrice())
                .setPos(new V3(14, -14))
                .setOriginAndAlign(Relative.BOTTOM_LEFT);

        setSize(new V3(222, 242));
        setOutlineGradientColor(Palette.RED);
        setOutlineGradientHeight(0.25);
        setColor(Palette.BLACK.alpha(0.74));
        setOutlineColor(Palette.GRAY_28);
        setOriginAndAlign(Relative.CENTER);
        addChild(tagsLayout, itemImage, itemText);

        registerEvents();
    }

    private void registerEvents() {
        registerEvent(MouseLeftReleaseEvent.class, event -> {
            donateMenu.getBuyItemModal().open(
                    itemData, donateMenu.getDonateMenuManager().getBalanceData());
        });
        registerEvent(PostRenderEvent.class, event -> {
            if (!loadElement) {
                loadElement = true;
                Animation.play(this, "scale", 0.26, EasingFunc.EASE_OUT_CIRC, Parent::setScale);
            }
        });
        registerEvent(ScrollViewLayoutElementHiddenEvent.class, event -> {
            if (loadElement) {
                loadElement = false;
                scale = new V3();
            }
        });
        registerEvent(HoverEvent.class, event -> {
            val hover = event.isHover();
            Animation.play(
                    this,
                    "scale-hover",
                    0.16,
                    hover ? Animation.DEFAULT_IN_ANIMATION : Animation.DEFAULT_OUT_ANIMATION,
                    (element, progress) -> {
                        if (!hover) progress = 1 - progress;

//                        e.setOutlineColor(Palette.GRAY_28.progressTo(Palette.GRAY_LIGHT_28, progress));
                        setOutlineGradientHeight(0.25 + 1 * progress);
                    }
            );
        });
    }

}
