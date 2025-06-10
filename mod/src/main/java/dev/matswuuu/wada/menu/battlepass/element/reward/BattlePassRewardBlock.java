package dev.matswuuu.wada.menu.battlepass.element.reward;

import dev.matswuuu.wada.WadaChannel;
import dev.matswuuu.wada.menu.battlepass.BattlePassMenu;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.scrollview.type.HorizontalScrollView;
import gg.cristalix.enginex.event.input.MouseLeftReleaseEvent;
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
public class BattlePassRewardBlock extends CarvedRectangle {

    BattlePassMenu menu;

    HorizontalScrollView<HorizontalLayout> columnsScroll;

    public BattlePassRewardBlock(BattlePassMenu menu) {
        this.menu = menu;

        columnsScroll = new HorizontalScrollView<>(HorizontalLayout.class)
                .setScrollStep(1500)
                .setSize(new V3(140 * 10 + 10 * 9, 0))
                .setPos(new V3(14, 14));
        columnsScroll.getLayout()
                .setSpacing(10);
        columnsScroll.getHandle()
                .setColor(Palette.GREY_62);
        columnsScroll.getBar()
                .setPos(new V3(0, 16))
                .setColor(Palette.GREY_DARK_62);

        setColor(Palette.GREY_DARK_62);
        setOriginAndAlign(Relative.TOP);
        addChild(columnsScroll);
    }

    public void update() {
        columnsScroll.clearChildren();

        val data = menu.getBattlePassMenuManager().getBattlePassData();
        val tiers = data.getTiers();
        val levels = menu.getBattlePassSettings().getLevels();

        var maxY = 0D;
        for (var i = 0; i < levels.size(); i++) {
            val level = levels.get(i);
            val collectedItem = data.getClaimedRewards().get(i);
            val canCollect = data.getLevel() - 1 >= i;

            val items = new ArrayList<AbstractElement<?>>();
            val index = i;

            val entries = new ArrayList<>(level.getItems().entrySet());
            val itemsCount = entries.size();
            for (int j = 0; j < itemsCount; j++) {
                val e = entries.get(j);
                val tier = e.getKey();
                val item = e.getValue();
                val itemElement = new BattlePassItemElement(item, canCollect && tiers.contains(tier),
                        collectedItem != null && collectedItem.contains(tier));

                itemElement.setCarveOutlines(j == itemsCount - 1 ?
                        new Boolean[]{false, false, false, false} : new Boolean[]{false, false, true, false});

                itemElement.registerEvent(MouseLeftReleaseEvent.class, event -> {
                    if (!itemElement.isCanCollect()) return;
                    SoundPlayer.play(Sound.RANDOM_CLICK, 0.6F);

                    itemElement.setCanCollect(false);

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
        setSize(columnsScroll.getSize().add(new V3(28, 14 + 16 + 4 + 14)));
    }

}
