package dev.matswuuu.wada.menu.battlepass.element.mission;

import dev.matswuuu.wada.menu.battlepass.data.mission.BattlePassMission;
import dev.matswuuu.wada.util.WadaUtil;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Rectangle;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import lombok.val;

public class BattlePassMissionElement extends CarvedRectangle {

    public BattlePassMissionElement(BattlePassMission mission) {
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

        setColor(Palette.GRAY_DARK_62);
        setSize(new V3(482, 160));
        setOriginAndAlign(Relative.CENTER);
        addChild(missionText, experienceLayout, bottomLayout);
    }

}
