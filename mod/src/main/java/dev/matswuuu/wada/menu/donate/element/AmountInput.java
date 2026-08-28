package dev.matswuuu.wada.menu.donate.element;

import dev.matswuuu.wada.menu.donate.data.DonateMenuPalette;
import gg.cristalix.enginex.sound.Sound;
import gg.cristalix.enginex.sound.SoundPlayer;
import lombok.Getter;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.animation.AnimationClip;
import gg.cristalix.enginex.event.HoverEvent;
import gg.cristalix.enginex.event.input.MouseLeftReleaseEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.carved.AbstractCarvedRectangle;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.input.Input;

public class AmountInput extends Input {

    private final CarvedRectangle leftButton;
    private final CarvedRectangle rightButton;

    private final int min;
    private final int max;
    private final DonateMenuPalette palette;

    @Getter
    private int amount;

    public AmountInput(DonateMenuPalette palette, int min, int max) {
        this.palette = palette;
        this.min = min;
        this.max = max;

        Text leftText = new Text("\uE40C")
                .setRotation(new V3(0, 0, -90))
                .setPos(new V3(2, 0))
                .setOriginAndAlign(Relative.CENTER);
        leftButton = new CarvedRectangle()
                .setCarveCorners(true, false, false, true)
                .setSize(new V3(38, 38))
                .setColor(palette.getAmountButtonDefaultColor())
                .setOrigin(Relative.RIGHT)
                .setAlign(Relative.LEFT)
                .addChild(leftText);
        leftButton.registerEvent(HoverEvent.class, event -> {
            Animation.stop(genericThis, "interactive");
            Color color = event.isHover() ? palette.getAmountButtonHoverColor() : palette.getAmountButtonDefaultColor();
            leftButton.smoothChangeColor(color, 0.13);
        });
        leftButton.registerEvent(MouseLeftReleaseEvent.class, event -> {
            setText(String.valueOf(amount - 1));
            SoundPlayer.play(Sound.RANDOM_CLICK, 0.6f);
        });

        Text rightText = new Text("\uE40C")
                .setRotation(new V3(0, 0, 90))
                .setPos(new V3(-2, 0))
                .setOriginAndAlign(Relative.CENTER);
        rightButton = new CarvedRectangle()
                .setCarveCorners(false, true, true, false)
                .setSize(new V3(38, 38))
                .setColor(palette.getAmountButtonDefaultColor())
                .setOrigin(Relative.LEFT)
                .setAlign(Relative.RIGHT)
                .addChild(rightText);
        rightButton.registerEvent(HoverEvent.class, event -> {
            if (Animation.hasAnimation(this, "fail")) return;
            Animation.stop(this, "interactive");
            Color color = event.isHover() ? palette.getAmountButtonHoverColor() : palette.getAmountButtonDefaultColor();
            rightButton.smoothChangeColor(color, 0.13);
        });
        rightButton.registerEvent(MouseLeftReleaseEvent.class, event -> {
            setText(String.valueOf(amount + 1));
            SoundPlayer.play(Sound.RANDOM_CLICK, 0.6f);
        });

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
        Color originalColor = palette.getAmountFailBaseColor();
        Color originalOutlineColor = Palette.getOutlineColor(originalColor);
        Color failColor = palette.getAmountFailColor().alpha(originalColor.getAlpha());
        Color failOutlineColor = Palette.getOutlineColor(palette.getAmountFailColor()).alpha(originalOutlineColor.getAlpha());
        return new AnimationClip<>(
                element, "fail", 0.26, Animation.DEFAULT_OUT_ANIMATION,
                (e, progress) -> {
                    e.setColor(originalColor.lerpHSB(failColor, progress));
                    e.setOutlineColor(originalOutlineColor.lerpHSB(failOutlineColor, progress));
                }
        );
    }

    private <T extends AbstractCarvedRectangle<T>> AnimationClip<?> fadeBack(T element) {
        Color originalColor = palette.getAmountFailBaseColor();
        Color originalOutlineColor = Palette.getOutlineColor(originalColor);
        Color failColor = palette.getAmountFailColor().alpha(originalColor.getAlpha());
        Color failOutlineColor = Palette.getOutlineColor(palette.getAmountFailColor()).alpha(originalOutlineColor.getAlpha());
        return new AnimationClip<>(
                element, "fail", 0.26, Animation.DEFAULT_OUT_ANIMATION,
                (e, progress) -> {
                    e.setColor(failColor.lerpHSB(originalColor, progress));
                    e.setOutlineColor(failOutlineColor.lerpHSB(originalOutlineColor, progress));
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
