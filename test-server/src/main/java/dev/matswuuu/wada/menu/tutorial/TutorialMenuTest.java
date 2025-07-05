package dev.matswuuu.wada.menu.tutorial;

import dev.matswuuu.wada.WadaAddons;
import dev.matswuuu.wada.menu.tutorial.data.TutorialSearchMode;
import dev.matswuuu.wada.menu.tutorial.data.TutorialTopicData;
import dev.matswuuu.wada.menu.tutorial.data.TutorialSettings;
import dev.matswuuu.wada.menu.tutorial.data.TutorialSectionData;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Random;

@Component
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
public class TutorialMenuTest {

    final WadaAddons wadaAddons;

    TutorialSettings tutorialSettings;

    @PostConstruct
    public void init() {
        var pages1 = new ArrayList<TutorialTopicData.Page>();
        var pagesCount = new Random().nextInt(5) + 1;
        for (var i = 0; i < pagesCount; i++) {
            var page = new TutorialTopicData.Page()
                    .setImage(new Random().nextBoolean() ? "https://storage.c7x.dev/matswuuu/beeswarm/v2.0.2/resources/textures/world/gate_20-world-preview.png" : null)
                    .setText("Это здание, в котором ты можешь продавать и покупать различные ванильные и особые предметы. Достаточно выгодный способ заработка в начале сезона и на этапе Лагеря.");
            pages1.add(page);
        }

        var tutorial1 = new TutorialTopicData()
                .setId("1")
                .setTitle("title 1")
                .setPages(pages1);
        var tutorial12 = new TutorialTopicData()
                .setId("2")
                .setTitle("title 2")
                .setSubtitle("subtitle")
                .setPages(pages1);
        var tutorials1 = new ArrayList<TutorialTopicData>();
        tutorials1.add(tutorial1);
        tutorials1.add(tutorial12);

        var page2 = new TutorialTopicData.Page()
                .setImage(new Random().nextBoolean() ? "https://storage.c7x.dev/matswuuu/beeswarm/v2.0.2/resources/textures/world/gate_20-world-preview.png" : null)
                .setText("Это здание, в котором ты можешь продавать и покупать различные ванильные и особые предметы. Достаточно выгодный способ заработка в начале сезона и на этапе Лагеря.");
        var pages2 = new ArrayList<TutorialTopicData.Page>();
        pages2.add(page2);
        var tutorial2 = new TutorialTopicData()
                .setId("3")
                .setTitle("title 3")
                .setSubtitle("subtitle")
                .setPages(pages2);
        var tutorials2 = new ArrayList<TutorialTopicData>();
        tutorials2.add(tutorial2);

        var section1 = new TutorialSectionData()
                .setSectionName("section 1")
                .setSectionDescription("section description 1")
                .setTopics(tutorials1);
        var section2 = new TutorialSectionData()
                .setSectionName("section 2")
                .setSectionDescription("section description 2")
                .setTopics(tutorials2);
        var sections = new ArrayList<TutorialSectionData>();
        sections.add(section1);
        sections.add(section2);

        tutorialSettings = new TutorialSettings()
                .setSearchMode(TutorialSearchMode.CLIENT_AGGRESSIVE)
                .setSections(sections);
        var tutorialMenu = wadaAddons.getMenuManager().getTutorialMenu();
        tutorialMenu.setTutorialSettings(tutorialSettings);
    }

}
