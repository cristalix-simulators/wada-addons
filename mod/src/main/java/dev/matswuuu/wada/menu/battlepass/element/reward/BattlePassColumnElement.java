package dev.matswuuu.wada.menu.battlepass.element.reward;

import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.animation.easing.EasingFunc;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.Parent;
import gg.cristalix.enginex.element.Text;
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
        val levelText = new Text(level + " ур.")
                .setPos(new V3(14, 0))
                .setOriginAndAlign(Relative.LEFT);
        val levelCarved = new CarvedRectangle()
                .setCarveCorners(true, true, false, false)
                .setSize(new V3(140, 48))
                .setColor(Palette.GRAY_DARK_62)
                .addChild(levelText);
        itemsLayout = new VerticalLayout()
                .setSpacing(28)
                .addChild(items);

        setSpacing(10);
        setColor(Palette.GRAY_DARK_62);
        addChild(levelCarved, itemsLayout);

        registerEvents();
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private void registerEvents() {
        registerEvent(PostRenderEvent.class, event -> {
            if (loadElement) return;
            loadElement = true;

            for (AbstractElement child : itemsLayout.getChildren()) {
                if (child instanceof BattlePassItemElement) {
                    val e = ((BattlePassItemElement) child).getItemRender();
                    Animation.play(e, "scale", 0.26, EasingFunc.EASE_OUT_CIRC, Parent::setScale);
                }
            }
        });
        registerEvent(ScrollViewLayoutElementHiddenEvent.class, event -> {
            if (!loadElement) return;
            loadElement = false;

            for (AbstractElement child : itemsLayout.getChildren()) {
                if (child instanceof BattlePassItemElement) {
                    val e = ((BattlePassItemElement) child).getItemRender();
                    e.setScale(new V3());
                }
            }
        });
    }

}
