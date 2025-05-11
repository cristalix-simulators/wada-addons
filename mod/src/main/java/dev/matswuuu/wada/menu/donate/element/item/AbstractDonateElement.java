package dev.matswuuu.wada.menu.donate.element.item;

import dev.matswuuu.wada.menu.donate.DonateMenu;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.animation.EasingFunc;
import ru.cristalix.enginex.element.Mask;
import ru.cristalix.enginex.event.element.ScrollViewLayoutElementHiddenEvent;
import ru.cristalix.enginex.event.tick.PostRenderEvent;
import ru.cristalix.enginex.util.Parent;
import ru.cristalix.enginex.util.math.V3;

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
    }

}
