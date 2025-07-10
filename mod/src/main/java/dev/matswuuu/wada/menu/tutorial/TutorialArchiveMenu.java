package dev.matswuuu.wada.menu.tutorial;

import dev.matswuuu.wada.WadaChannel;
import dev.matswuuu.wada.menu.MenuManager;
import dev.matswuuu.wada.menu.data.AbstractMenu;
import dev.matswuuu.wada.menu.tutorial.data.TutorialPlayerData;
import dev.matswuuu.wada.menu.tutorial.data.TutorialSearchMode;
import dev.matswuuu.wada.menu.tutorial.data.TutorialTopicData;
import dev.matswuuu.wada.menu.tutorial.data.TutorialSettings;
import dev.matswuuu.wada.menu.tutorial.element.TutorialArchiveElement;
import dev.matswuuu.wada.menu.tutorial.search.ClientSearchEngine;
import dev.matswuuu.wada.util.ImageUtil;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.Image;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.button.AbstractButton;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.input.Input;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.scrollview.AbstractScrollView;
import gg.cristalix.enginex.element.scrollview.type.VerticalScrollView;
import gg.cristalix.enginex.element.selector.tabs.Tabs;
import gg.cristalix.enginex.element.selector.tabs.TabsElement;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.event.element.InputTextUpdateEvent;
import gg.cristalix.enginex.event.element.TabsUpdateEvent;
import gg.cristalix.enginex.event.input.MouseLeftClickEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.transfer.ModTransfer;
import gg.cristalix.enginex.util.TextUtil;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import lombok.var;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TutorialArchiveMenu extends AbstractMenu<VerticalLayout> {

    TutorialSettings tutorialSettings;
    ClientSearchEngine searchEngine;

    Tabs sectionsTabs;
    AbstractScrollView<VerticalLayout, ?> topicsScroll;
    Input searchInput;

    Image image;
    Text titleText;
    Text subtitleText;
    Text text;
    Container controlContainer;

    @NonFinal
    TutorialPlayerData playerData;
    @NonFinal
    TutorialTopicData selectedTopic;
    @NonFinal
    int selectedPageIndex;

    public TutorialArchiveMenu(MenuManager menuManager,
                               TutorialSettings tutorialSettings) {
        super(new VerticalLayout(), menuManager);
        this.tutorialSettings = tutorialSettings;

        val searchMode = tutorialSettings.getSearchMode();
        if (searchMode != TutorialSearchMode.SERVER) {
            this.searchEngine = new ClientSearchEngine(tutorialSettings.getSections(), searchMode);
        } else {
            this.searchEngine = null;
        }

        sectionsTabs = new Tabs("")
                .setSize(new V3(1136, 22));
        sectionsTabs.registerEvent(TabsUpdateEvent.class, event -> {
            val index = event.getIndex();
            switchSection(index);
        });
        val sectionsTabsContainer = new Container()
                .setSize(new V3(1136, 22))
                .addChild(sectionsTabs);

        val loadingText = new Text("\uF03A")
                .setId("loading-text")
                .setScale(1.24)
                .setPos(new V3(0, 36))
                .setEnabled(false);
        searchInput = new Input()
                .setPlaceholder("\uE0CD Поиск")
                .setFilter(Input.EXTENDED_FILTER)
                .setMaxLength(64)
                .setSize(new V3(372, 38))
                .addChild(loadingText);
        searchInput.registerEvent(InputTextUpdateEvent.class, event -> searchTopics(event.getText()));

        topicsScroll = new VerticalScrollView<>(VerticalLayout.class)
                .setSize(new V3(372 - 14, 562));
        topicsScroll.getHandle()
                .setColor(Palette.GRAY_MIDDLE_62);
        topicsScroll.getBar()
                .setColor(Palette.GREY_DARK_62);
        topicsScroll.getLayout()
                .setSpacing(14);
        val leftBlock = new VerticalLayout()
                .setSpacing(14)
                .addChild(searchInput, topicsScroll);

        image = new Image()
                .setCarveSize(4)
                .setOutlineColor(Palette.GRAY_28)
                .setOutline(2)
                .setSize(new V3(750, 350));
        titleText = new Text()
                .setScale(1.24);
        subtitleText = new Text();
        text = new Text()
                .setAutoSkip(750);
        controlContainer = getControlContainer();

        val rightLayout = new VerticalLayout()
                .setSpacing(18)
                .addChild(image, titleText, subtitleText, text);
        val rightBlock = new Container()
                .setSize(new V3(750, leftBlock.getSize().getY()))
                .addChild(rightLayout, controlContainer);

        val layout = new HorizontalLayout()
                .setSpacing(14)
                .addChild(leftBlock, rightBlock);

        setOpenAnimation(true);
        setCloseAnimation(true);
        getRootElement()
                .setInset(14)
                .setSpacing(14)
                .setColor(Palette.GRAY_DARK_62)
                .addChild(sectionsTabsContainer, layout);
    }

    private Container getControlContainer() {
        val previousButton = new Button("\uE40C Назад")
                .setButtonColor(ButtonColor.BLUE)
                .setId("previous-button")
                .setOriginAndAlign(Relative.LEFT);
        previousButton.registerEvent(ButtonLeftActionEvent.class, event -> switchTopicPage(selectedPageIndex - 1));

        val nextButton = new Button("Далее \uE40D")
                .setButtonColor(ButtonColor.BLUE)
                .setId("next-button")
                .setOriginAndAlign(Relative.RIGHT);
        nextButton.registerEvent(ButtonLeftActionEvent.class, event -> switchTopicPage(selectedPageIndex + 1));

        val pageLayout = new HorizontalLayout()
                .setSpacing(8)
                .setId("page-layout")
                .setOriginAndAlign(Relative.CENTER);

        return new Container()
                .setSize(new V3(750, 38))
                .setOriginAndAlign(Relative.BOTTOM)
                .addChild(previousButton, nextButton, pageLayout);
    }

    private void initSections() {
        val availableTopics = playerData.getAvailableTopics();
        val sections = tutorialSettings.getSections();
        val tabs = sections.stream()
                .map(section -> {
                    val hasAvailableTopics = section.getTopics().stream()
                            .anyMatch(topic -> availableTopics.contains(topic.getId()));

                    val sectionName = section.getSectionName();
                    val element = new TabsElement(sectionName, (int) TextUtil.getLocalizedTextWidth(sectionName));
                    element.setEnabled(hasAvailableTopics);

                    val description = section.getSectionDescription();
                    if (description != null && !description.isEmpty()) {
                        element.getTextElement().setTooltip(description);
                    }

                    return element;
                })
                .collect(Collectors.toList());
        sectionsTabs.clearChildren();
        sectionsTabs.setElements(tabs);
    }

    private void searchTopics(String input) {
        if (input.isEmpty()) {
            val section = tutorialSettings.getSections().get(sectionsTabs.getSelectedIndex());
            val topics = section.getTopics();
            setTopics(topics);
            return;
        }

        if (tutorialSettings.getSearchMode() == TutorialSearchMode.SERVER) {
            topicsScroll.clearChildren();
            searchInput.getElementById("loading-text").setEnabled(true);

            val sendData = new ModTransfer()
                    .writeInt(sectionsTabs.getSelectedIndex())
                    .writeString(input);
            getMenuManager().getWada().getChannelManager()
                    .send(WadaChannel.SEARCH_TOPICS_TUTORIAL_MENU, sendData);
        } else {
            val topics = searchEngine.search(input).stream()
                    .filter(indexedTopic -> indexedTopic.getSectionIndex() == sectionsTabs.getSelectedIndex())
                    .map(indexedTopic -> {
                        val section = tutorialSettings.getSections().get(indexedTopic.getSectionIndex());
                        return section.getTopics().get(indexedTopic.getTopicIndex());
                    })
                    .collect(Collectors.toList());
            setTopics(topics);
        }
    }

    public void setTopics(List<TutorialTopicData> topics) {
        topicsScroll.clearChildren();

        val availableTopics = playerData.getAvailableTopics();
        val readTopics = playerData.getReadTopics();

        for (val tutorial : topics) {
            val id = tutorial.getId();
            if (!availableTopics.contains(id)) continue;

            val read = readTopics.contains(id);
            val element = new TutorialArchiveElement(tutorial, read);
            element.registerEvent(ButtonLeftActionEvent.class, event -> openTopic(tutorial, 0));
            element.registerEvent(ButtonLeftActionEvent.class, event -> {
                if (readTopics.contains(id)) return;

                readTopics.add(id);
                element.getUnreadText().setEnabled(false);

                val channelManager = getMenuManager().getWada().getChannelManager();
                val sendData = new ModTransfer()
                        .writeString(id);
                channelManager.send(WadaChannel.PLAYER_READ_ARCHIVE_TOPIC, sendData);
            });

            topicsScroll.addChild(element);
        }
    }

    public void switchSection(int index) {
        selectedTopic = null;
        sectionsTabs.setSelected(index, false);
        // Вызовется событие с обновлением текста => топики заполнятся
        searchInput.setText("");
        openFirstTutorial();
    }

    private void openTopic(TutorialTopicData tutorial, int pageIndex) {
        if (selectedTopic != null) {
            getElementById(selectedTopic.getId(), AbstractButton.class).setActiveInstant(true);
        }
        this.selectedTopic = tutorial;
        getElementById(tutorial.getId(), AbstractButton.class).setActiveInstant(false);

        val title = tutorial.getTitle();
        titleText.setValue(title);

        switchTopicPage(pageIndex);
    }

    private void openFirstTutorial() {
        val section = tutorialSettings.getSections().get(sectionsTabs.getSelectedIndex());
        val topics = section.getTopics();
        if (topics.isEmpty()) {
            throw new IllegalStateException(String.format("Section '%s' has no topics", section.getSectionName()));
        }

        val topic = topics.get(0);
        openTopic(topic, 0);
    }

    public TutorialTopicData getTopic(String id) {
        val sections = tutorialSettings.getSections();
        for (val section : sections) {
            for (val topic : section.getTopics()) {
                if (topic.getId().equals(id)) {
                    return topic;
                }
            }
        }

        return null;
    }

    public void openTopic(String id, int pageIndex) {
        val sections = tutorialSettings.getSections();
        for (var i = 0; i < sections.size(); i++) {
            val section = sections.get(i);
            for (val topic : section.getTopics()) {
                if (topic.getId().equals(id)) {
                    switchSection(i);
                    openTopic(topic, pageIndex);
                    break;
                }
            }
        }

        throw new IllegalArgumentException(String.format("Tutorial with id %s not found", id));
    }

    private void switchTopicPage(int pageIndex) {
        val pages = selectedTopic.getPages();
        if (pageIndex >= pages.size()) {
            throw new IllegalArgumentException(String.format(
                    "Tutorial '%s' page index ('%s') out of bounds", selectedTopic.getTitle(), pageIndex));
        }

        controlContainer.getElementById("previous-button", AbstractButton.class).setEnabled(pageIndex > 0);
        controlContainer.getElementById("next-button", AbstractButton.class).setEnabled(pageIndex < pages.size() - 1);
        val pageLayout = controlContainer.getElementById("page-layout");
        pageLayout.clearChildren();
        for (var i = 0; i < pages.size(); i++) {
            val page = new CarvedRectangle()
                    .setColor(i == pageIndex ? Palette.BLUE : Palette.GREY_DARK_62)
                    .setSize(new V3(20, 20));
            val index = i;
            page.registerEvent(MouseLeftClickEvent.class, event -> switchTopicPage(index));
            pageLayout.addChild(page);
        }

        this.selectedPageIndex = pageIndex;

        val page = pages.get(pageIndex);
        if (page.getImage() == null) {
            image.setEnabled(false);
        } else {
            image.setEnabled(true);
            ImageUtil.setTexture(image, page.getImage());
        }

        var subtitle = page.getSubtitle();
        if (subtitle == null) subtitle = selectedTopic.getSubtitle();

        subtitleText.setValue(subtitle)
                .setEnabled(subtitle != null && !subtitle.isEmpty());

        text.setValue(page.getText());
    }

    public void open(TutorialPlayerData playerData) {
        super.open();

        this.playerData = playerData;
        initSections();

        if (selectedTopic == null) {
            val sections = tutorialSettings.getSections();
            val firstAvailable = IntStream.range(0, sections.size())
                    .filter(index -> sectionsTabs.getElement(index).isEnabled())
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("No available topics"));

            switchSection(firstAvailable);
            openFirstTutorial();
        }
    }

}
