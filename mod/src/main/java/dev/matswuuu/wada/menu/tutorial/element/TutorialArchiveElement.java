package dev.matswuuu.wada.menu.tutorial.element;

import dev.matswuuu.wada.menu.tutorial.data.TutorialTopicData;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import lombok.Getter;

@Getter
public class TutorialArchiveElement extends Button {

    private final Text unreadText;

    public TutorialArchiveElement(TutorialTopicData tutorial, boolean read) {
        super(tutorial.getTitle());

        setButtonColor(
                ButtonColor.GRAY_62
                        .withHoverColor(ButtonColor.GRAY_62.getDefaultColor())
                        .withActiveColor(ButtonColor.GRAY_62.getDefaultColor())
                        .withNonActiveColor(ButtonColor.GRAY_62.getDefaultColor())
                        .withActiveOutlineColor(Palette.BLUE)
                        .withHoverOutlineColor(Palette.BLUE_LIGHT)
                        .withNonActiveOutlineColor(Palette.BLUE)
        );
        setId(tutorial.getId());
        setSize(new V3(360, 36));

        getTextElement()
                .setPos(new V3(14, 0))
                .setOriginAndAlign(Relative.LEFT);

        unreadText = new Text("\uE311")
                .setPos(new V3(-8, 0))
                .setOriginAndAlign(Relative.RIGHT)
                .setEnabled(!read);
        addChild(unreadText);
    }

}
