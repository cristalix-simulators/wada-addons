package dev.matswuuu.wada.menu.battlepass.element;

import dev.matswuuu.wada.menu.battlepass.data.BattlePassItem;
import dev.matswuuu.wada.util.ImageUtil;
import dev.matswuuu.wada.util.WadaUtil;
import dev.xdark.clientapi.resource.ResourceLocation;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Image;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.button.AbstractButton;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.event.HoverEvent;
import gg.cristalix.enginex.event.input.MouseLeftReleaseEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.sound.Sound;
import gg.cristalix.enginex.sound.SoundPlayer;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;

import javax.swing.*;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BattlePassItemElement extends CarvedRectangle {

    boolean canCollect;

    public BattlePassItemElement(BattlePassItem item, boolean canCollect, boolean collected) {
        this.canCollect = canCollect && item != null;

        val image = new Image()
                .setSize(new V3(100, 100))
                .setPos(new V3(14, 14));

        val amountText = new Text()
                .setOriginAndAlign(Relative.CENTER);
        val amountCarved = new CarvedRectangle()
                .setCarveCorners(false, false, true, true)
                .setCarveOutlines(true, false, false, false)
                .setSize(new V3(124, 32))
                .setColor(Palette.BACKGROUND_COLOR.alpha(0.86))
                .setOutlineColor(Palette.GRAY_28)
                .setPos(new V3(2, -2))
                .setOriginAndAlign(Relative.BOTTOM_LEFT)
                .addChild(amountText);

        if (item == null) {
            image.setTexture(ResourceLocation.of("minecraft", "mcpatcher/cit/others/hub/tochka.png"));
            amountText.setValue("\uE0EC");
        } else {
            ImageUtil.setTexture(image, item.getImage());
            amountText.setValue(WadaUtil.format(item.getAmount()));

            setOutlineGradientHeight(0.5);
            setOutlineGradientColor(item.getGradeintColor());
            setTooltip(item.getTooltip());
        }

        setColor(Palette.BACKGROUND_COLOR.alpha(0.86));
        setOutlineColor(Palette.GRAY_28);
        setSize(new V3(14 + 100 + 14, 14 + 100 + 10 + 32));
        setOriginAndAlign(Relative.CENTER);
        addChild(image, amountCarved);

        if (this.canCollect) {
            setOutlineColor(Palette.GREEN_LIGHT_28);
        } else if (!canCollect) {
            val emojiText = new Text(collected ? "\uE0EB" : "\uE0F4")
                    .setScale(1.2)
                    .setPos(new V3(8, -8))
                    .setOriginAndAlign(Relative.TOP_RIGHT);
            addChild(emojiText);
        }

        registerEvents();
    }

    private void registerEvents() {
        registerEvent(HoverEvent.class, event -> {
            if (!canCollect) return;
            val target = event.isHover() ?
                    Palette.getHoverColor(Palette.BACKGROUND_COLOR) : Palette.BACKGROUND_COLOR;
            smoothChangeColor(target, Animation.DEFAULT_ANIMATION_SPEED);
        });
        registerEvent(MouseLeftReleaseEvent.class, event -> {
            if (!canCollect) return;
            SoundPlayer.play(Sound.RANDOM_CLICK, 0.6f);
            // todo: open loading modal and send message to server
        });
    }

}
