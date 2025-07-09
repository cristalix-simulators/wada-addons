package dev.matswuuu.wada.menu.tutorial;

import dev.matswuuu.wada.menu.MenuManager;
import dev.matswuuu.wada.menu.data.AbstractMenu;
import dev.matswuuu.wada.menu.tutorial.data.TutorialTopicData;
import dev.matswuuu.wada.tutorial.TutorialElement;
import dev.matswuuu.wada.tutorial.TutorialPage;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;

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

    public TutorialPage toTutorialPage(TutorialTopicData tutorialData,
                                       TutorialTopicData.Page page) {
        val texture = page.getImage();
        if (texture != null && texture.startsWith("http")) {
            Enginex.getTextureManager().loadStaticTextureFromUrl(texture, texture);
        }

        var subtitle = page.getSubtitle();
        if (subtitle == null) subtitle = tutorialData.getSubtitle();

        return TutorialPage.builder()
                .image(texture)
                .subtitle(subtitle)
                .description(page.getText())
                .build();
    }

    public void openTutorial(TutorialTopicData tutorialData) {
        val pages = tutorialData.getPages().stream()
                .map(page -> toTutorialPage(tutorialData, page))
                .collect(Collectors.toList());

        tutorialElement.setTitle(tutorialData.getTitle())
                .setPages(pages)
                .openPage(0);
        openMenu();
    }

}
