package dev.matswuuu.wada.menu.donate.element.item;

import dev.matswuuu.wada.menu.donate.DonateMenu;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.animation.easing.EasingFunc;
import gg.cristalix.enginex.element.mask.Mask;
import gg.cristalix.enginex.event.element.ScrollViewLayoutElementHiddenEvent;
import gg.cristalix.enginex.event.tick.PostRenderEvent;
import gg.cristalix.enginex.element.Parent;
import gg.cristalix.enginex.math.V3;

@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class AbstractDonateElement extends Mask {

    DonateMenu donateMenu;

    @NonFinal
    boolean loadElement;

    public AbstractDonateElement(DonateMenu donateMenu) {
        this.donateMenu = donateMenu;
        registerEvents();
    }

    protected void registerEvents() {
//        registerEvent(PostRenderEvent.class, event -> {
//            if (!loadElement) {
//                loadElement = true;
//                Animation.play(this, "scale", 0.26, EasingFunc.EASE_OUT_CIRC, Parent::setScale);
//            }
//        });
//        registerEvent(ScrollViewLayoutElementHiddenEvent.class, event -> {
//            if (loadElement) {
//                loadElement = false;
//                scale = new V3();
//            }
//        });
    }

}
