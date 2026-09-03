package dev.matswuuu.wada.menu.donate.element.item;

import dev.matswuuu.wada.menu.donate.DonateMenu;
import gg.cristalix.enginex.element.mask.Mask;

public abstract class AbstractDonateElement extends Mask {

    protected final DonateMenu donateMenu;

    protected boolean loadElement;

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
