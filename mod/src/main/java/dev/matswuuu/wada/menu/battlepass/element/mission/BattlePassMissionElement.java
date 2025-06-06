package dev.matswuuu.wada.menu.battlepass.element.mission;

import dev.matswuuu.wada.WadaChannel;
import dev.matswuuu.wada.menu.battlepass.BattlePassMenu;
import dev.matswuuu.wada.menu.battlepass.data.mission.BattlePassMission;
import dev.matswuuu.wada.util.WadaUtil;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.color.palette.MinecraftColor;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Rectangle;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.carved.ProgressBar;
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

public class BattlePassMissionElement extends CarvedRectangle {

    public BattlePassMissionElement(BattlePassMenu menu,
                                    BattlePassMission mission,
                                    int period, int index) {
        val progress = mission.getProgress();
        val required = mission.getRequired();

        val missionText = new Text(mission.getText())
                .setAutoSkip(350)
                .setPos(new V3(14, 14));
        val givenText = new Text("\uE0EB")
                .setColor(MinecraftColor.MINECRAFT_7)
                .setPos(new V3(-14, 14))
                .setOriginAndAlign(Relative.TOP_RIGHT)
                .setEnabled(false);

        val progressBar = new ProgressBar()
                .setProgress((double) progress / required)
                .setCarveSize(2)
                .setColor(Palette.GREY_DARK_62)
                .setSize(new V3(334, 12))
                .setPos(new V3(14, -58))
                .setOriginAndAlign(Relative.BOTTOM_LEFT);
        progressBar.getBar()
                .setColor(Palette.ORANGE);
        progressBar.getTextElement()
                .setAutoSkip(330)
                .setValue(String.format("§7Выполнено §f%s§7/§f%s",
                        WadaUtil.format(progress), WadaUtil.format(required)))
                .setPos(new V3(0, -8))
                .setOrigin(Relative.BOTTOM_LEFT)
                .setAlign(Relative.TOP_LEFT);

        val experienceButton = new Button(String.format("Награда: %s \uE1A6", mission.getExperienceReward()))
                .setCarveCorners(false, false, true, true)
                .setButtonColor(ButtonColor.GRAY)
                .setSize(new V3(362, 44))
                .setOriginAndAlign(Relative.BOTTOM_LEFT);
        experienceButton.registerEvent(ButtonLeftActionEvent.class, event -> {
            experienceButton.setActive(false);
            givenText.setEnabled(true);
            experienceButton.setTooltip((TooltipData) null);

            val channelManager = menu.getMenuManager().getWada().getChannelManager();
            val sendData = new ModTransfer()
                    .writeInt(period)
                    .writeInt(index);
            channelManager.send(WadaChannel.CLAIM_MISSION_XP_BATTLE_PASS, sendData);
        });

        val canGet = mission.isCanGetReward();
        if (progress >= required && canGet) {
            experienceButton.setActive(true);
            experienceButton.setTooltip("\uE3FE Забрать награду");
        } else if (!canGet) {
            givenText.setEnabled(true);
            experienceButton.setActive(false);
        } else {
            experienceButton.setActive(false);
        }

        setColor(Palette.GRAY_DARK_62);
        setSize(new V3(362, 216));
        setOriginAndAlign(Relative.CENTER);
        addChild(missionText, givenText, progressBar, experienceButton);
    }

}
