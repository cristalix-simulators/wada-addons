package dev.matswuuu.wada.menu.battlepass.element.reward;

import dev.matswuuu.wada.element.text.DungeonText;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.animation.easing.EasingFunc;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.Parent;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.event.element.ScrollViewLayoutElementHiddenEvent;
import gg.cristalix.enginex.event.tick.PostRenderEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;

import java.util.Collection;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BattlePassColumnElement extends VerticalLayout {

    VerticalLayout itemsLayout;

    @NonFinal
    boolean loadElement;

    public BattlePassColumnElement(int level, Collection<AbstractElement<?>> items) {
        val levelText = new DungeonText(String.valueOf(level))
                .setPos(new V3(0, 2))
                .setOriginAndAlign(Relative.TOP);
        val levelCarved = new CarvedRectangle()
                .setCarveCorners(true, true, false, false)
                .setSize(new V3(128 + 28, 48))
                .setColor(Palette.GRAY_DARK_62)
                .addChild(levelText);
        itemsLayout = new VerticalLayout()
                .setSpacing(28)
                .setInset(14)
                .addChild(items);

        setSpacing(10);
        setColor(Palette.GRAY_DARK_62);
        addChild(levelCarved, itemsLayout);

        registerEvents();
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private void registerEvents() {
        registerEvent(PostRenderEvent.class, event -> {
            if (!loadElement) {
                loadElement = true;
                for (AbstractElement child : itemsLayout.getChildren()) {
                    Animation.play(child, "scale", 0.26, EasingFunc.EASE_OUT_CIRC, Parent::setScale);
                }
            }
        });
        registerEvent(ScrollViewLayoutElementHiddenEvent.class, event -> {
            if (loadElement) {
                loadElement = false;
                for (AbstractElement child : itemsLayout.getChildren()) {
                    child.setScale(new V3());
                }
            }
        });
    }

}
