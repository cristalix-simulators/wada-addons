package dev.matswuuu.wada.menu.battlepass.element.mission;

import com.sun.scenario.effect.Merge;
import dev.matswuuu.wada.WadaChannel;
import dev.matswuuu.wada.menu.battlepass.BattlePassMenu;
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
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import lombok.var;

import java.util.List;
import java.util.stream.Collectors;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BattlePassMissionBlock extends CarvedRectangle {

    BattlePassMenu menu;
    DropDownList periodsDropDown;
    Text updateTimeText;
    VerticalScrollView<GridLayout> missionsScroll;

    @NonFinal
    List<? extends BattlePassMissionPeriod> periods;
    @NonFinal
    BattlePassMissionPeriod selectedPeriod;

    public BattlePassMissionBlock(BattlePassMenu menu) {
        this.menu = menu;

        periodsDropDown = new DropDownList("")
                .setColor(Palette.GREY_DARK)
                .setSize(new V3(292, 38));
//        val claimAllButton = new Button("Забрать все")
//                .setButtonColor(ButtonColor.GRAY);
//        claimAllButton.registerEvent(ButtonLeftActionEvent.class, event -> {
//            val channelManager = menu.getMenuManager().getWada().getChannelManager();
//            val sendData = new ModTransfer();
//            channelManager.send(WadaChannel.CLAIM_ALL_MISSION_XP_BATTLE_PASS, sendData);
//        });

        val controlLayout = new HorizontalLayout()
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

            val updateTime = selectedPeriod.getUpdateTime();
            val time = updateTime - System.currentTimeMillis();
            if (updateTime > 0 && time > 1_000) {
                val formatted = TimeFormatter.ofMilliseconds(time)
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
        val data = menu.getBattlePassMenuManager().getBattlePassData();
        val periods = data.getMissionPeriods();
        this.selectedPeriod = periods.get(periodIndex);

        missionsScroll.clearChildren();

        val missions = selectedPeriod.getMissions();
        for (var i = 0; i < missions.size(); i++) {
            val mission = missions.get(i);

            val element = new BattlePassMissionElement(menu, mission, periodIndex, i)
                    .setScale(0);
            missionsScroll.addChild(element);

            SimpleAnimation.playScale(element, new V3(1, 1),
                    Animation.DEFAULT_ANIMATION_SPEED, Animation.DEFAULT_OUT_ANIMATION);
        }
    }

    public void update() {
        val data = menu.getBattlePassMenuManager().getBattlePassData();
        periods = data.getMissionPeriods();

        val names = periods.stream()
                .map(BattlePassMissionPeriod::getText)
                .toArray(String[]::new);
        periodsDropDown.setElements(names);
        selectPeriod(0);
    }

}
