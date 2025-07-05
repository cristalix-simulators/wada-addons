package dev.matswuuu.wada.menu.tutorial;

import dev.matswuuu.wada.menu.MenuManager;
import dev.matswuuu.wada.menu.data.AbstractMenu;
import dev.matswuuu.wada.menu.tutorial.data.TutorialTopicData;
import dev.matswuuu.wada.tutorial.TutorialElement;
import dev.matswuuu.wada.tutorial.TutorialPage;
import dev.matswuuu.wada.util.ImageUtil;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.ArrayList;
import java.util.stream.Collectors;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TutorialMenu extends AbstractMenu<VerticalLayout> {

    TutorialElement tutorialElement = new TutorialElement();

    public TutorialMenu(MenuManager menuManager) {
        super(new VerticalLayout(), menuManager);

        setOpenAnimation(true);
        setCloseAnimation(true);
        rootAddChild(tutorialElement);
    }

    public TutorialPage getTutorialPage(String texture, String description) {
        if (texture != null && texture.startsWith("http")) {
            Enginex.getTextureManager().loadStaticTextureFromUrl(texture, texture);
        }
         return new TutorialPage(texture, description);
    }

    public void openTutorial(TutorialTopicData tutorialData) {
        val pages = tutorialData.getPages().stream()
                .map(page -> getTutorialPage(page.getImage(), page.getText()))
                .collect(Collectors.toList());

        tutorialElement.setTitle(tutorialData.getTitle())
                .setSubtitle(tutorialData.getSubtitle())
                .setPages(pages)
                .openPage(0);
        openMenu();
    }

}
