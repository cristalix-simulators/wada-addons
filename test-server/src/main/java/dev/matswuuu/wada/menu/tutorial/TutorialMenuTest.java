package dev.matswuuu.wada.menu.tutorial;

import dev.matswuuu.wada.WadaAddons;
import dev.matswuuu.wada.menu.tutorial.ITutorialMenuModule;
import dev.matswuuu.wada.menu.tutorial.data.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;

public class TutorialMenuTest {

    private static final String IMAGE = "https://storage.c7x.dev/kasdo/i18n.sims/wiki/wiki_3_1_cleaner.png";
    private static final Set<String> LOCKED_TOPICS = Set.of("delivery", "newspaper", "clans");
    private static final Set<String> READ_TOPICS = Set.of("default-topic", "cleaner", "movement", "inventory", "crafting");

    public void init() {
        ArrayList<TutorialSectionData> sections = new ArrayList<TutorialSectionData>();

// Section: default
        {
            ArrayList<TutorialTopicData> tutorials = new ArrayList<TutorialTopicData>();

            // Topic: default-topic
            {
                ArrayList<TutorialTopicData.Page> pages = new ArrayList<TutorialTopicData.Page>();
                pages.add(new TutorialTopicData.Page()
                        .setImage(null)
                        .setText("Привет привет"));
                pages.add(new TutorialTopicData.Page()
                        .setImage("https://storage.c7x.dev/kasdo/i18n.sims/wiki/wiki_3_1_cleaner.png")
                        .setText("Страница 2 2!"));

                TutorialTopicData topic = new TutorialTopicData()
                        .setId("default-topic")
                        .setTitle("Стартуем")
                        .setPages(pages);

                tutorials.add(topic);
            }

            TutorialSectionData section = new TutorialSectionData()
                    .setSectionName("Введение")
                    .setSectionDescription("Сгенерировалось автоматом")
                    .setTopics(tutorials);

            sections.add(section);
        }

// Section: jobs
        {
            ArrayList<TutorialTopicData> tutorials = new ArrayList<TutorialTopicData>();

            // Topic: cleaner
            {
                ArrayList<TutorialTopicData.Page> pages = new ArrayList<TutorialTopicData.Page>();
                pages.add(new TutorialTopicData.Page()
                        .setImage("https://storage.c7x.dev/kasdo/i18n.sims/wiki/wiki_3_1_cleaner.png")
                        .setSubtitle("subtitle 1")
                        .setText("i18n.sims.wiki.cleaner.page1"));
                pages.add(new TutorialTopicData.Page()
                        .setImage("https://storage.c7x.dev/kasdo/i18n.sims/wiki/wiki_3_1_cleaner.png")
                        .setSubtitle("subtitle 2")
                        .setText("i18n.sims.wiki.cleaner.page2"));

                TutorialTopicData topic = new TutorialTopicData()
                        .setId("cleaner")
                        .setTitle("i18n.sims.wiki.cleaner.title")
                        .setPages(pages);

                tutorials.add(topic);
            }

            // Topic: delivery
            {
                ArrayList<TutorialTopicData.Page> pages = new ArrayList<TutorialTopicData.Page>();
                pages.add(new TutorialTopicData.Page()
                        .setImage(null)
                        .setText("i18n.sims.wiki.delivery.page1"));
                pages.add(new TutorialTopicData.Page()
                        .setImage(null)
                        .setText("i18n.sims.wiki.delivery.page2"));

                TutorialTopicData topic = new TutorialTopicData()
                        .setId("delivery")
                        .setTitle("i18n.sims.wiki.delivery.title")
                        .setPages(pages);

                tutorials.add(topic);
            }

            // Topic: newspaper
            {
                ArrayList<TutorialTopicData.Page> pages = new ArrayList<TutorialTopicData.Page>();
                pages.add(new TutorialTopicData.Page()
                        .setImage(null)
                        .setText("i18n.sims.wiki.newspaper.page1"));
                pages.add(new TutorialTopicData.Page()
                        .setImage(null)
                        .setText("i18n.sims.wiki.newspaper.page2"));

                TutorialTopicData topic = new TutorialTopicData()
                        .setId("newspaper")
                        .setTitle("i18n.sims.wiki.newspaper.title")
                        .setPages(pages);

                tutorials.add(topic);
            }

            // Topic: loader
            {
                ArrayList<TutorialTopicData.Page> pages = new ArrayList<TutorialTopicData.Page>();
                pages.add(new TutorialTopicData.Page()
                        .setImage(null)
                        .setText("i18n.sims.wiki.loader.page1"));
                pages.add(new TutorialTopicData.Page()
                        .setImage(null)
                        .setText("i18n.sims.wiki.loader.page2"));

                TutorialTopicData topic = new TutorialTopicData()
                        .setId("loader")
                        .setTitle("i18n.sims.wiki.loader.title")
                        .setPages(pages);

                tutorials.add(topic);
            }

            tutorials.add(createTopic("fisher", "Рыбак", 3, true));
            tutorials.add(createTopic("miner", "Шахтёр", 4, true));
            tutorials.add(createTopic("farmer", "Фермер", 2, false));
            tutorials.add(createTopic("builder", "Строитель", 1, true));
            tutorials.add(createTopic("courier", "Курьер", 5, false));

            TutorialSectionData section = new TutorialSectionData()
                    .setSectionName("i18n.sims.wiki.jobs.name")
                    .setSectionDescription("i18n.sims.wiki.jobs.description")
                    .setTopics(tutorials);

            sections.add(section);
        }

        {
            String[][] mechanics = {
                    {"movement", "Передвижение"},
                    {"inventory", "Инвентарь"},
                    {"crafting", "Крафт"},
                    {"trading", "Торговля"},
                    {"auction", "Аукцион"},
                    {"clans", "Кланы"},
                    {"pets", "Питомцы"},
                    {"achievements", "Достижения"},
                    {"daily-quests", "Ежедневные задания"},
                    {"battle-pass", "Боевой пропуск"},
                    {"donate-shop", "Донат-магазин"},
                    {"promo-codes", "Промокоды"},
                    {"friends", "Друзья"},
                    {"settings", "Настройки"}
            };

            ArrayList<TutorialTopicData> tutorials = new ArrayList<TutorialTopicData>();
            for (int i = 0; i < mechanics.length; i++) {
                tutorials.add(createTopic(mechanics[i][0], mechanics[i][1], i % 5 + 1, i % 3 != 2));
            }

            TutorialSectionData section = new TutorialSectionData()
                    .setSectionName("Механики")
                    .setSectionDescription("Основные механики сервера")
                    .setTopics(tutorials);

            sections.add(section);
        }

        TutorialSettings tutorialSettings = new TutorialSettings()
                .setSearchMode(TutorialSearchMode.CLIENT)
                .setSections(sections);

        ITutorialMenuModule tutorialMenu = WadaAddons.get().getMenuManager().getTutorialMenu();

        tutorialMenu.setPlayerDataProvider(player -> {
            Set<String> availableTopics = sections.stream()
                    .flatMap(section -> section.getTopics().stream())
                    .map(TutorialTopicData::getId)
                    .filter(id -> !LOCKED_TOPICS.contains(id))
                    .collect(Collectors.toSet());
            return new TutorialPlayerData()
                    .setAvailableTopics(availableTopics)
                    .setReadTopics(new HashSet<>(READ_TOPICS));
        });

        tutorialMenu.setTutorialSettings(tutorialSettings);
    }

    private static TutorialTopicData createTopic(String id, String title, int pageCount, boolean withImages) {
        List<TutorialTopicData.Page> pages = new ArrayList<>();
        for (int i = 1; i <= pageCount; i++) {
            pages.add(new TutorialTopicData.Page()
                    .setImage(withImages && i % 2 == 1 ? IMAGE : null)
                    .setSubtitle(i == 1 ? null : "Шаг " + i)
                    .setText(title + ": страница " + i + " из " + pageCount
                            + ". Здесь описано, как устроена эта часть игры и с чего лучше начать."));
        }

        return new TutorialTopicData()
                .setId(id)
                .setTitle(title)
                .setPages(pages);
    }

}
