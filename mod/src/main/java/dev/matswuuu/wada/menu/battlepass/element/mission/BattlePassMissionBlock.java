package dev.matswuuu.wada.menu.battlepass.element.mission;

import dev.matswuuu.wada.WadaChannel;
import dev.matswuuu.wada.menu.battlepass.BattlePassMenu;
import dev.matswuuu.wada.menu.battlepass.data.BattlePassData;
import dev.matswuuu.wada.menu.battlepass.data.mission.BattlePassMission;
import dev.matswuuu.wada.menu.battlepass.data.mission.BattlePassMissionPeriod;
import dev.matswuuu.wada.util.TimeFormatter;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.animation.simple.SimpleAnimation;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.layout.type.GridLayout;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.scrollview.type.VerticalScrollView;
import gg.cristalix.enginex.element.selector.DropDownList;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.event.element.DropDownListSelectEvent;
import gg.cristalix.enginex.event.tick.PreTickEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.transfer.ModTransfer;
import java.util.List;
import java.util.stream.Collectors;

public class BattlePassMissionBlock extends CarvedRectangle {

    private final BattlePassMenu menu;
    private final DropDownList periodsDropDown;
    private final Text updateTimeText;
    private final VerticalScrollView<GridLayout> missionsScroll;

    private List<? extends BattlePassMissionPeriod> periods;
    private BattlePassMissionPeriod selectedPeriod;

    public BattlePassMissionBlock(BattlePassMenu menu) {
        this.menu = menu;

        periodsDropDown = new DropDownList("")
                .setColor(Palette.GREY_DARK)
                .setSize(new V3(292, 38));
//        Button claimAllButton = new Button("Забрать все")
//                .setButtonColor(ButtonColor.GRAY);
//        claimAllButton.registerEvent(ButtonLeftActionEvent.class, event -> {
//            ChannelManager channelManager = menu.getMenuManager().getWada().getChannelManager();
//            ModTransfer sendData = new ModTransfer();
//            channelManager.send(WadaChannel.CLAIM_ALL_MISSION_XP_BATTLE_PASS, sendData);
//        });

        HorizontalLayout controlLayout = new HorizontalLayout()
                .setSpacing(14)
                .setPos(new V3(14, 14))
                .addChild(periodsDropDown);

        updateTimeText = new Text()
                .setPos(new V3(-14, 14))
                .setOriginAndAlign(Relative.TOP_RIGHT);

        missionsScroll = new VerticalScrollView<>(GridLayout.class)
                .setSize(new V3(1490, 442))
                .setPos(new V3(-14, 14 + 38 + 14))
                .setOriginAndAlign(Relative.TOP_RIGHT);
        missionsScroll.getHandle()
                .setColor(Palette.GREY_62);
        missionsScroll.getBar()
                .setColor(Palette.GREY_DARK_62)
                .setPos(new V3(-4, 0));
        missionsScroll.getLayout()
                .setColumns(4)
                .setRows(-1)
                .setSpacing(10);

        setColor(Palette.GREY_DARK_62);
        setSize(new V3(1518, 522));
        setOriginAndAlign(Relative.TOP);
        addChild(controlLayout, updateTimeText, missionsScroll);

        registerEvents();
    }

    private void registerEvents() {
        periodsDropDown.registerEvent(DropDownListSelectEvent.class, event -> selectPeriod(event.getIndex()));
        updateTimeText.registerEvent(PreTickEvent.class, event -> {
            if (selectedPeriod == null) return;

            long updateTime = selectedPeriod.getUpdateTime();
            long time = updateTime - System.currentTimeMillis();
            if (updateTime > 0 && time > 1_000) {
                String formatted = TimeFormatter.ofMilliseconds(time)
                        .with(TimeFormatter.TimeField.DAY)
                        .with(TimeFormatter.TimeField.HOUR)
                        .with(TimeFormatter.TimeField.MINUTE)
                        .get("§7Обновление через: §f");
                updateTimeText.setValue(formatted);
            } else {
                updateTimeText.setValue("");
            }
        });
    }

    private void selectPeriod(int periodIndex) {
        BattlePassData data = menu.getBattlePassMenuManager().getBattlePassData();
        List<? extends BattlePassMissionPeriod> periods = data.getMissionPeriods();
        this.selectedPeriod = periods.get(periodIndex);

        missionsScroll.clearChildren();

        List<BattlePassMission> missions = selectedPeriod.getMissions();
        for (int i = 0; i < missions.size(); i++) {
            BattlePassMission mission = missions.get(i);

            BattlePassMissionElement element = new BattlePassMissionElement(menu, mission, periodIndex, i);
            missionsScroll.addChild(element);
        }
    }

    public void update() {
        BattlePassData data = menu.getBattlePassMenuManager().getBattlePassData();
        periods = data.getMissionPeriods();

        String[] names = periods.stream()
                .map(BattlePassMissionPeriod::getText)
                .toArray(String[]::new);
        periodsDropDown.setElements(names);
        selectPeriod(0);
    }

}
