package dev.matswuuu.wada.menu.battlepass.element.reward;

import dev.matswuuu.wada.WadaChannel;
import dev.matswuuu.wada.menu.battlepass.BattlePassMenu;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.animation.simple.SimpleAnimation;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.scrollview.type.HorizontalScrollView;
import gg.cristalix.enginex.event.HoverEvent;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.event.input.MouseLeftReleaseEvent;
import gg.cristalix.enginex.event.input.MouseWheelEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.sound.Sound;
import gg.cristalix.enginex.sound.SoundPlayer;
import gg.cristalix.enginex.transfer.ModTransfer;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;

import java.util.ArrayList;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BattlePassRewardBlock extends Container {

    BattlePassMenu menu;

    HorizontalScrollView<HorizontalLayout> columnsScroll;
    Button lastButton;
    Button nextButton;

    public BattlePassRewardBlock(BattlePassMenu menu) {
        this.menu = menu;

        columnsScroll = new HorizontalScrollView<>(HorizontalLayout.class)
                .setSize(new V3(156 * 10 + 14 * 9, 426))
                .setScrollStep(1700);
        columnsScroll.getLayout()
                .setSpacing(14);
        columnsScroll.getBar()
                .setAlpha(0);

        lastButton = getScrollButton("\uE40C", 120, new V3(-8, 0))
                .setPos(new V3(-14, 0))
                .setOrigin(Relative.TOP_RIGHT)
                .setAlign(Relative.TOP_LEFT);
        nextButton = getScrollButton("\uE40D", -120, new V3(8, 0))
                .setPos(new V3(14, 0))
                .setOrigin(Relative.TOP_LEFT)
                .setAlign(Relative.TOP_RIGHT);

        setSize(columnsScroll.getSize());
        setOriginAndAlign(Relative.TOP);
        addChild(lastButton, columnsScroll, nextButton);
    }

    private Button getScrollButton(String text, int wheel, V3 hoverPos) {
        val transparent = new ButtonColor(Palette.WHITE_0, Palette.WHITE_0, Palette.WHITE_0, Palette.WHITE_0);
        val button = new Button(text, transparent);
        button.getTextElement()
                .setScale(2);
        button.registerEvent(ButtonLeftActionEvent.class, event ->
                columnsScroll.fireEvent(new MouseWheelEvent(columnsScroll, wheel)));
        button.registerEvent(HoverEvent.class, event ->
                SimpleAnimation.playPosition(
                        button.getTextElement(),
                        event.isHover() ? hoverPos : new V3(),
                        Animation.DEFAULT_ANIMATION_SPEED,
                        event.isHover() ? Animation.DEFAULT_OUT_ANIMATION : Animation.DEFAULT_IN_ANIMATION
                )
        );
        return button;
    }

    public void update() {
        columnsScroll.clearChildren();

        val data = menu.getBattlePassMenuManager().getBattlePassData();
        val levels = menu.getBattlePassSettings().getLevels();

        var maxY = 0D;
        for (var i = 0; i < levels.size(); i++) {
            val level = levels.get(i);
            val collectedItem = data.getCollectedItems().get(i);
            val canCollect = data.getLevel() - 1 >= i;

            val items = new ArrayList<AbstractElement<?>>();
            val index = i;

            for (val e : level.getItems().entrySet()) {
                val tier = e.getKey();
                val item = e.getValue();
                val itemElement = new BattlePassItemElement(item, canCollect,
                        collectedItem != null && collectedItem.getOrDefault(tier, false));

                itemElement.registerEvent(MouseLeftReleaseEvent.class, event -> {
                    if (!canCollect || item == null) return;
                    SoundPlayer.play(Sound.RANDOM_CLICK, 0.6F);

                    val channelManager = menu.getMenuManager().getWada().getChannelManager();
                    val sendData = new ModTransfer()
                            .writeInt(index)
                            .writeString(tier);
                    channelManager.send(WadaChannel.CLAIM_ITEM_BATTLE_PASS, sendData);
                });

                items.add(itemElement);
            }

            val column = new BattlePassColumnElement(i + 1, items);
            maxY = Math.max(maxY, column.getSize().getY());
            columnsScroll.addChild(column);
        }

        columnsScroll.setSizeY(maxY);
        lastButton.setSizeY(maxY);
        nextButton.setSizeY(maxY);
    }

}
