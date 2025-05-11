package dev.matswuuu.wada.menu.donate.element;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import lombok.var;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.animation.AnimationClip;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.event.HoverEvent;
import ru.cristalix.enginex.event.element.ButtonLeftActionEvent;
import ru.cristalix.enginex.event.element.InputTextUpdateEvent;
import ru.cristalix.enginex.event.input.MouseLeftReleaseEvent;
import ru.cristalix.enginex.util.ButtonColor;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AmountInput extends Input {

    CarvedRectangle leftButton;
    CarvedRectangle rightButton;

    int min;
    int max;

    @Getter
    @NonFinal
    int amount;

    public AmountInput(int min, int max) {
        this.min = min;
        this.max = max;

        val leftText = new Text("\uE40C")
                .setRotation(new V3(0, 0, -90))
                .setPos(new V3(2, 0))
                .setOriginAndAlign(Relative.CENTER);
        leftButton = new CarvedRectangle()
                .setCarveCorners(true, false, false, true)
                .setSize(new V3(38, 38))
                .setColor(ButtonColor.GRAY.getDefaultColor())
                .setOrigin(Relative.RIGHT)
                .setAlign(Relative.LEFT)
                .addChild(leftText);
        leftButton.registerEvent(HoverEvent.class, event -> {
            Animation.stop(genericThis, "interactive");
            val color = event.isHover() ? ButtonColor.GRAY.getHoverColor() : ButtonColor.GRAY.getDefaultColor();
            leftButton.smoothChangeColor(color, 0.13);
        });
        leftButton.registerEvent(MouseLeftReleaseEvent.class,
                event -> setText(String.valueOf(amount - 1)));

        val rightText = new Text("\uE40C")
                .setRotation(new V3(0, 0, 90))
                .setPos(new V3(-2, 0))
                .setOriginAndAlign(Relative.CENTER);
        rightButton = new CarvedRectangle()
                .setCarveCorners(false, true, true, false)
                .setSize(new V3(38, 38))
                .setColor(ButtonColor.GRAY.getDefaultColor())
                .setOrigin(Relative.LEFT)
                .setAlign(Relative.RIGHT)
                .addChild(rightText);
        rightButton.registerEvent(HoverEvent.class, event -> {
            if (Animation.hasAnimation(this, "fail")) return;
            Animation.stop(this, "interactive");
            val color = event.isHover() ? ButtonColor.GRAY.getHoverColor() : ButtonColor.GRAY.getDefaultColor();
            rightButton.smoothChangeColor(color, 0.13);
        });
        rightButton.registerEvent(MouseLeftReleaseEvent.class,
                event -> setText(String.valueOf(amount + 1)));

        setTextAlignment(Relative.CENTER);
        setFilter(Input.NUMBERS_FILTER);
        setText(String.valueOf(min));
        setSize(new V3(234 - 38 * 2, 38));
        setCarveOutlines(true, false, true, false);
        setCarveSize(0);
        addChild(leftButton, rightButton);
    }

    @Override
    public Input setText(String text) {
        try {
            amount = Integer.parseInt(text);
            if (amount < min) {
                playFailAnimation();
                amount = min;
            } else if (amount > max) {
                playFailAnimation();
                amount = max;
            }
        } catch (NumberFormatException e) {
            playFailAnimation();
            amount = min;
        }
        return super.setText(String.valueOf(amount));
    }

    private <T extends AbstractCarvedRectangle<T>> AnimationClip<?> fadeToFail(T element) {
        val originalColor = ButtonColor.GREY.getDefaultColor();
        val originalOutlineColor = Palette.getOutlineColor(originalColor);
        val failColor = Palette.RED.alpha(originalColor.getAlpha());
        val failOutlineColor = Palette.getOutlineColor(Palette.RED).alpha(originalOutlineColor.getAlpha());
        return new AnimationClip<>(
                element, "fail", 0.26, Animation.DEFAULT_OUT_ANIMATION,
                (e, progress) -> {
                    e.setColor(originalColor.interpolateProgressColor(failColor, progress));
                    e.setOutlineColor(originalOutlineColor.interpolateProgressColor(failOutlineColor, progress));
                }
        );
    }

    private <T extends AbstractCarvedRectangle<T>> AnimationClip<?> fadeBack(T element) {
        val originalColor = ButtonColor.GREY.getDefaultColor();
        val originalOutlineColor = Palette.getOutlineColor(originalColor);
        val failColor = Palette.RED.alpha(originalColor.getAlpha());
        val failOutlineColor = Palette.getOutlineColor(Palette.RED).alpha(originalOutlineColor.getAlpha());
        return new AnimationClip<>(
                element, "fail", 0.26, Animation.DEFAULT_OUT_ANIMATION,
                (e, progress) -> {
                    e.setColor(failColor.interpolateProgressColor(originalColor, progress));
                    e.setOutlineColor(failOutlineColor.interpolateProgressColor(originalOutlineColor, progress));
                }
        );
    }

    @Override
    public void playFailAnimation() {
        super.playFailAnimation();
        if (!Animation.hasAnimation(leftButton, "fail")) {
            Animation.play(fadeToFail(leftButton)).playAfter(fadeBack(leftButton));
            Animation.play(fadeToFail(rightButton)).playAfter(fadeBack(rightButton));
        }
    }

}
