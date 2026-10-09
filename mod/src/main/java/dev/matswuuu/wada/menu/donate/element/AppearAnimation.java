package dev.matswuuu.wada.menu.donate.element;

import gg.cristalix.enginex.animation.easing.EasingFunc;
import gg.cristalix.enginex.animation.simple.SimpleAnimation;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.math.V3;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public final class AppearAnimation {

    public static final double SECONDS = 0.15;
    public static final double STEP_SECONDS = 0.05;

    private static final double START_SCALE = 0.8;
    private static final double ROW_START_SCALE_X = 0.9;

    private static final int MAX_STAGGERED_INDEX = 10;

    private AppearAnimation() {}

    public static void play(AbstractElement<?> element) {
        play(element, 0.0, 1.0);
    }

    public static void play(AbstractElement<?> element, double delay, double targetScale) {
        animate(element, delay, START_SCALE, START_SCALE, targetScale);
    }

    public static void playRow(AbstractElement<?> element, double delay) {
        animate(element, delay, ROW_START_SCALE_X, 0.0, 1.0);
    }

    public static void playStaggered(Collection<? extends AbstractElement<?>> elements) {
        stagger(elements, STEP_SECONDS, false);
    }

    public static void playStaggered(Collection<? extends AbstractElement<?>> elements, double stepSeconds) {
        stagger(elements, stepSeconds, false);
    }

    public static void playStaggeredRows(Collection<? extends AbstractElement<?>> elements) {
        stagger(elements, STEP_SECONDS, true);
    }

    private static void stagger(Collection<? extends AbstractElement<?>> elements, double stepSeconds, boolean rows) {
        List<AbstractElement<?>> snapshot = new ArrayList<AbstractElement<?>>(elements);

        int index = 0;

        for(AbstractElement<?> element : snapshot) {
            if(!element.isEnabled())
                continue;

            double delay = Math.min(index++, MAX_STAGGERED_INDEX) * stepSeconds;

            if(rows)
                playRow(element, delay);
            else
                play(element, delay, 1.0);
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void animate(AbstractElement<?> element, double delay, double startX, double startY, double targetScale) {
        AbstractElement raw = element;

        raw.setScale(new V3(startX * targetScale, startY * targetScale, 1.0));
        raw.setAlpha(0.0);

        SimpleAnimation.playScale(raw, new V3(targetScale, targetScale, 1.0),
                SECONDS, delay, EasingFunc.EASE_OUT_BACK);
        SimpleAnimation.playAlpha(raw, 1.0, SECONDS, delay, EasingFunc.EASE_OUT_CIRC);
    }
}
