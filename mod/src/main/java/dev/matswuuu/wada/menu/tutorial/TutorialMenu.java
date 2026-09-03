package dev.matswuuu.wada.menu.tutorial;

import dev.matswuuu.wada.menu.MenuManager;
import dev.matswuuu.wada.menu.data.AbstractMenu;
import dev.matswuuu.wada.menu.tutorial.data.TutorialTopicData;
import dev.matswuuu.wada.tutorial.TutorialElement;
import dev.matswuuu.wada.tutorial.TutorialPage;
import dev.matswuuu.wada.util.ImageUtil;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;

import java.util.List;
import java.util.stream.Collectors;

public class TutorialMenu extends AbstractMenu<VerticalLayout> {

    private final TutorialElement tutorialElement = new TutorialElement();

    public TutorialMenu(MenuManager menuManager) {
        super(new VerticalLayout(), menuManager);

        setOpenAnimation(true);
        setCloseAnimation(true);
        rootAddChild(tutorialElement);
    }

    public TutorialPage toTutorialPage(TutorialTopicData tutorialData,
                                       TutorialTopicData.Page page) {
        String texture = page.getImage();
        if (texture != null && texture.startsWith("http")) {
            Enginex.getTextureManager().loadStaticTextureFromUrl(texture, texture);
        }

        String subtitle = page.getSubtitle();

        return TutorialPage.builder()
                .image(texture)
                .subtitle(subtitle)
                .description(page.getText())
                .build();
    }

    public void openTutorial(TutorialTopicData tutorialData) {
        List<TutorialPage> pages = tutorialData.getPages().stream()
                .map(page -> toTutorialPage(tutorialData, page))
                .collect(Collectors.toList());

        tutorialElement.setTitle(tutorialData.getTitle())
                .setPages(pages)
                .openPage(0);
        open();
    }

}
