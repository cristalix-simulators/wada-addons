package dev.matswuuu.wada.menu.tutorial.element;

import dev.matswuuu.wada.menu.tutorial.data.TutorialTopicData;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.color.palette.C7xColor;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import lombok.val;

public class TutorialArchiveElement extends Button {

    public TutorialArchiveElement(TutorialTopicData tutorial) {
        super(tutorial.getTitle());

        val buttonColor = new ButtonColor(C7xColor.GRAY_DARK_62, C7xColor.GRAY_DARK_86, C7xColor.GRAY_MIDDLE_62, C7xColor.BLUE);
        setButtonColor(buttonColor);
        setId(tutorial.getId());
        setSize(new V3(360, 36));

        getTextElement()
                .setPos(new V3(14, 0))
                .setOriginAndAlign(Relative.LEFT);
    }

}
