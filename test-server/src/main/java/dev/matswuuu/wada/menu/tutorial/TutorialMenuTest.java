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
        var sections = new ArrayList<TutorialSectionData>();

// Section: default
        {
            var tutorials = new ArrayList<TutorialTopicData>();

            // Topic: default-topic
            {
                var pages = new ArrayList<TutorialTopicData.Page>();
                pages.add(new TutorialTopicData.Page()
                        .setImage(null)
                        .setText("Привет привет"));
                pages.add(new TutorialTopicData.Page()
                        .setImage("https://storage.c7x.dev/kasdo/i18n.sims/wiki/wiki_3_1_cleaner.png")
                        .setText("Страница 2 2!"));

                var topic = new TutorialTopicData()
                        .setId("default-topic")
                        .setTitle("Стартуем")
                        .setSubtitle("Сабтайтл ")
                        .setPages(pages);

                tutorials.add(topic);
            }

            var section = new TutorialSectionData()
                    .setSectionName("Введение")
                    .setSectionDescription("Сгенерировалось автоматом")
                    .setTopics(tutorials);

            sections.add(section);
        }

// Section: jobs
        {
            var tutorials = new ArrayList<TutorialTopicData>();

            // Topic: cleaner
            {
                var pages = new ArrayList<TutorialTopicData.Page>();
                pages.add(new TutorialTopicData.Page()
                        .setImage("https://storage.c7x.dev/kasdo/i18n.sims/wiki/wiki_3_1_cleaner.png")
                        .setSubtitle("subtitle 1")
                        .setText("i18n.sims.wiki.cleaner.page1"));
                pages.add(new TutorialTopicData.Page()
                        .setImage("https://storage.c7x.dev/kasdo/i18n.sims/wiki/wiki_3_1_cleaner.png")
                        .setSubtitle("subtitle 2")
                        .setText("i18n.sims.wiki.cleaner.page2"));

                var topic = new TutorialTopicData()
                        .setId("cleaner")
                        .setTitle("i18n.sims.wiki.cleaner.title")
                        .setPages(pages);

                tutorials.add(topic);
            }

            // Topic: delivery
            {
                var pages = new ArrayList<TutorialTopicData.Page>();
                pages.add(new TutorialTopicData.Page()
                        .setImage(null)
                        .setText("i18n.sims.wiki.delivery.page1"));
                pages.add(new TutorialTopicData.Page()
                        .setImage(null)
                        .setText("i18n.sims.wiki.delivery.page2"));

                var topic = new TutorialTopicData()
                        .setId("delivery")
                        .setTitle("i18n.sims.wiki.delivery.title")
                        .setSubtitle("")
                        .setPages(pages);

                tutorials.add(topic);
            }

            // Topic: newspaper
            {
                var pages = new ArrayList<TutorialTopicData.Page>();
                pages.add(new TutorialTopicData.Page()
                        .setImage(null)
                        .setText("i18n.sims.wiki.newspaper.page1"));
                pages.add(new TutorialTopicData.Page()
                        .setImage(null)
                        .setText("i18n.sims.wiki.newspaper.page2"));

                var topic = new TutorialTopicData()
                        .setId("newspaper")
                        .setTitle("i18n.sims.wiki.newspaper.title")
                        .setSubtitle("")
                        .setPages(pages);

                tutorials.add(topic);
            }

            // Topic: loader
            {
                var pages = new ArrayList<TutorialTopicData.Page>();
                pages.add(new TutorialTopicData.Page()
                        .setImage(null)
                        .setText("i18n.sims.wiki.loader.page1"));
                pages.add(new TutorialTopicData.Page()
                        .setImage(null)
                        .setText("i18n.sims.wiki.loader.page2"));

                var topic = new TutorialTopicData()
                        .setId("loader")
                        .setTitle("i18n.sims.wiki.loader.title")
                        .setSubtitle("")
                        .setPages(pages);

                tutorials.add(topic);
            }

            var section = new TutorialSectionData()
                    .setSectionName("i18n.sims.wiki.jobs.name")
                    .setSectionDescription("i18n.sims.wiki.jobs.description")
                    .setTopics(tutorials);

            sections.add(section);
        }

        tutorialSettings = new TutorialSettings()
                .setSearchMode(TutorialSearchMode.CLIENT)
                .setSections(sections);

        var tutorialMenu = wadaAddons.getMenuManager().getTutorialMenu();
        tutorialMenu.setTutorialSettings(tutorialSettings);
    }

}
