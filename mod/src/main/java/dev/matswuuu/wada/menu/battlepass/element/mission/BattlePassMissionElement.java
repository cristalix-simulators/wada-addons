package dev.matswuuu.wada.menu.battlepass.element.mission;

import dev.matswuuu.wada.WadaChannel;
import dev.matswuuu.wada.menu.battlepass.BattlePassMenu;
import dev.matswuuu.wada.menu.battlepass.data.mission.BattlePassMission;
import dev.matswuuu.wada.util.WadaUtil;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Rectangle;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.render.tooltip.custom.data.TooltipData;
import gg.cristalix.enginex.transfer.ModTransfer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BattlePassMissionElement extends Button {

    BattlePassMenu menu;
    int period;
    int index;

    public BattlePassMissionElement(BattlePassMenu menu,
                                    BattlePassMission mission,
                                    int period, int index) {
        this.menu = menu;
        this.period = period;
        this.index = index;

        val missionText = new Text(mission.getText())
                .setAutoSkip(370)
                .setPos(new V3(14, 14));

        val experienceText = new Text("\uE1A6 " + mission.getExperienceReward());
        val experienceLayout = new VerticalLayout()
                .setInset(8)
                .setPos(new V3(-14, 14))
                .setOriginAndAlign(Relative.TOP_RIGHT)
                .addChild(experienceText);

        val line = new Rectangle()
                .setColor(Palette.GRAY_62)
                .setSize(new V3(482 - 14 * 2, 2));

        val progress = mission.getProgress();
        val required = mission.getRequired();
        val progressText = new Text();

        if (progress >= required) {
            progressText.setValue("§7\uE3F2 Выполнено");
        } else {
            progressText.setValue(String.format(
                    "§7Прогресс %s/%s",
                    WadaUtil.format(mission.getProgress()), WadaUtil.format(mission.getRequired()))
            );
        }

        val bottomLayout = new VerticalLayout()
                .setSpacing(8)
                .setPos(new V3(14, -14))
                .setOriginAndAlign(Relative.BOTTOM_LEFT)
                .addChild(line, progressText);

        if (mission.getProgress() >= mission.getRequired() && mission.isCanGetReward()) {
            setActive(true);
            setTooltip("\uE3FE Забрать награду");
        } else {
            setActive(false);
        }

        setButtonColor(ButtonColor.GRAY_62);
        setSize(new V3(482, 160));
        setOriginAndAlign(Relative.CENTER);
        addChild(missionText, experienceLayout, bottomLayout);

        registerEvents();
    }

    private void registerEvents() {
        registerEvent(ButtonLeftActionEvent.class, event -> {
            setActive(false);
            setTooltip((TooltipData) null);

            val channelManager = menu.getMenuManager().getWada().getChannelManager();
            val sendData = new ModTransfer()
                    .writeInt(period)
                    .writeInt(index);
            channelManager.send(WadaChannel.CLAIM_MISSION_XP_BATTLE_PASS, sendData);
        });
    }

}
