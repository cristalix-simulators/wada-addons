package dev.matswuuu.wada.menu.battlepass.element.reward;

import dev.matswuuu.wada.ChannelManager;
import dev.matswuuu.wada.WadaChannel;
import dev.matswuuu.wada.menu.battlepass.BattlePassMenu;
import dev.matswuuu.wada.menu.battlepass.data.BattlePassData;
import dev.matswuuu.wada.menu.battlepass.data.BattlePassItem;
import dev.matswuuu.wada.menu.battlepass.data.BattlePassLevel;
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

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class BattlePassRewardBlock extends CarvedRectangle {

    private final BattlePassMenu menu;

    private final HorizontalScrollView<HorizontalLayout> columnsScroll;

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

        BattlePassData data = menu.getBattlePassMenuManager().getBattlePassData();
        Set<String> tiers = data.getTiers();
        List<BattlePassLevel> levels = menu.getBattlePassSettings().getLevels();

        double maxY = 0D;
        for (int i = 0; i < levels.size(); i++) {
            BattlePassLevel level = levels.get(i);
            Set<String> collectedItem = data.getClaimedRewards().get(i);
            boolean canCollect = data.getLevel() - 1 >= i;

            ArrayList<AbstractElement<?>> items = new ArrayList<>();
            int index = i;

            ArrayList<Map.Entry<String, BattlePassItem>> entries = new ArrayList<>(level.getItems().entrySet());
            int itemsCount = entries.size();
            for (int j = 0; j < itemsCount; j++) {
                Map.Entry<String, BattlePassItem> e = entries.get(j);
                String tier = e.getKey();
                BattlePassItem item = e.getValue();
                BattlePassItemElement itemElement = new BattlePassItemElement(item, canCollect && tiers.contains(tier),
                        collectedItem != null && collectedItem.contains(tier));

                itemElement.setCarveOutlines(j == itemsCount - 1 ?
                        new Boolean[]{false, false, false, false} : new Boolean[]{false, false, true, false});

                itemElement.registerEvent(MouseLeftReleaseEvent.class, event -> {
                    if (!itemElement.isCanCollect()) return;
                    SoundPlayer.play(Sound.RANDOM_CLICK, 0.6F);

                    itemElement.setCanCollect(false);

                    ChannelManager channelManager = menu.getMenuManager().getWada().getChannelManager();
                    ModTransfer sendData = new ModTransfer()
                            .writeInt(index)
                            .writeString(tier);
                    channelManager.send(WadaChannel.CLAIM_ITEM_BATTLE_PASS, sendData);
                });

                items.add(itemElement);
            }

            BattlePassColumnElement column = new BattlePassColumnElement(i + 1, items);
            maxY = Math.max(maxY, column.getSize().getY());
            columnsScroll.addChild(column);
        }

        columnsScroll.setSizeY(maxY);
        setSize(columnsScroll.getSize().add(new V3(28, 14 + 16 + 4 + 14)));
    }

}
