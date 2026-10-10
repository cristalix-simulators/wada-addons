package dev.matswuuu.wada.menu.tutorial.element;

import dev.matswuuu.wada.menu.tutorial.data.TutorialMenuPalette;
import dev.matswuuu.wada.menu.tutorial.data.TutorialTopicData;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import lombok.Getter;

@Getter
public class TutorialArchiveElement extends Button {

    private final Text unreadText;

    public TutorialArchiveElement(TutorialTopicData tutorial, boolean read, TutorialMenuPalette palette) {
        super(tutorial.getTitle());

        setButtonColor(palette.getTopicButtonColor());
        setId(tutorial.getId());
        setSize(new V3(360, 36));
        setOriginAndAlign(Relative.CENTER);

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
