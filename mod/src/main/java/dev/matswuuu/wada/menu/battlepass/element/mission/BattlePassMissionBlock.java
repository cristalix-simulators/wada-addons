package dev.matswuuu.wada.menu.battlepass.element.mission;

import dev.matswuuu.wada.menu.battlepass.BattlePassMenu;
import dev.matswuuu.wada.menu.battlepass.data.mission.BattlePassMissionPeriod;
import dev.matswuuu.wada.util.TimeFormatter;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.animation.simple.SimpleAnimation;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.layout.type.GridLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.scrollview.type.VerticalScrollView;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.event.tick.PreTickEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;

import java.util.List;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class BattlePassMissionBlock extends Container {

    final BattlePassMenu menu;

    VerticalScrollView<GridLayout> missionsScroll;
    Button selectedButton;

    public BattlePassMissionBlock(BattlePassMenu menu) {
        this.menu = menu;

        setSize(new V3(740 + 506, 508));
        setOriginAndAlign(Relative.TOP);
    }

    private void setupPeriods(List<? extends BattlePassMissionPeriod> periods) {
        val periodsLayout = new VerticalLayout();

        val size = periods.size();
        for (var i = 0; i < size; i++) {
            val periodIndex = i;
            val period = periods.get(i);
            val first = i == 0;
            val last = i == size - 1;
            val periodButton = new Button(period.getText(), ButtonColor.GRAY_62)
                    .setCarveCorners(first, first, last, last)
                    .setCarveOutlines(true, true, last, true)
                    .setColor(Palette.GRAY_DARK_62)
                    .setSize(new V3(224, 68));
            periodButton.registerEvent(ButtonLeftActionEvent.class, event -> {
                selectPeriod(periodIndex);
                selectedButton = periodButton;
                selectedButton.setActive(false);
            });

            val updateTime = period.getUpdateTime();
            if (updateTime != 0) {
                periodButton.registerEvent(PreTickEvent.class, event -> {
                    val time = updateTime - System.currentTimeMillis();
                    if (time <= 1_000) {
                        periodButton.getTextElement().setValue(period.getText());
                    } else {
                        val formatted = TimeFormatter.ofMilliseconds(time)
                                .with(TimeFormatter.TimeField.DAY)
                                .with(TimeFormatter.TimeField.HOUR)
                                .with(TimeFormatter.TimeField.MINUTE)
                                .get("§7");
                        periodButton.getTextElement().setValue(period.getText(), formatted);
                    }
                });
            }

            periodsLayout.addChild(periodButton);
        }

        val root = new CarvedRectangle()
                .setColor(Palette.GRAY_DARK_62)
                .setSize(new V3(224, 508))
                .addChild(periodsLayout);
        addChild(root);
    }

    private void setupScroll() {
        missionsScroll = new VerticalScrollView<>(GridLayout.class)
                .setSize(new V3(992, 508))
                .setPos(new V3(-14, 0))
                .setOriginAndAlign(Relative.TOP_RIGHT);
        missionsScroll.getHandle()
                .setColor(Palette.GREY_62);
        missionsScroll.getBar()
                .setColor(Palette.GREY_DARK_62);
        missionsScroll.getLayout()
                .setColumns(2)
                .setRows(-1)
                .setSpacing(14);

        addChild(missionsScroll);
    }

    private void selectPeriod(int periodIndex) {
        missionsScroll.clearChildren();
        if (selectedButton != null) selectedButton.setActive(true);
        missionsScroll.setScrollProgress(0);

        val data = menu.getBattlePassMenuManager().getBattlePassData();
        val periods = data.getMissionPeriods();
        val period = periods.get(periodIndex);

        val missions = period.getMissions();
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
        clearChildren();

        val data = menu.getBattlePassMenuManager().getBattlePassData();
        val periods = data.getMissionPeriods();
        setupPeriods(periods);
        setupScroll();

        selectPeriod(0);
    }

}
