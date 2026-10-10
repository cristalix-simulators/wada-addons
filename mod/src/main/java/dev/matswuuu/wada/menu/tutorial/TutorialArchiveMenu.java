package dev.matswuuu.wada.menu.tutorial;

import dev.matswuuu.wada.ChannelManager;
import dev.matswuuu.wada.WadaChannel;
import dev.matswuuu.wada.element.AppearAnimation;
import dev.matswuuu.wada.menu.MenuManager;
import dev.matswuuu.wada.menu.data.AbstractMenu;
import dev.matswuuu.wada.menu.tutorial.data.*;
import dev.matswuuu.wada.menu.tutorial.element.TutorialArchiveElement;
import dev.matswuuu.wada.menu.tutorial.search.ClientSearchEngine;
import dev.matswuuu.wada.util.ImageUtil;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.animation.simple.SimpleAnimation;
import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.element.AbstractElement;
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
import gg.cristalix.enginex.event.tick.PreRenderEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.transfer.ModTransfer;
import gg.cristalix.enginex.util.TextUtil;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class TutorialArchiveMenu extends AbstractMenu<VerticalLayout> {

    private static final double TOPICS_SCISSOR_PADDING = 6;
    private static final double IMAGE_START_SCALE = 0.9;

    private final TutorialSettings tutorialSettings;
    private final TutorialMenuPalette palette;
    private final ClientSearchEngine searchEngine;

    private final Tabs sectionsTabs;
    private final AbstractScrollView<VerticalLayout, ?> topicsScroll;
    private final Input searchInput;

    private final Image image;
    private final Container imageContainer;
    private final Text titleText;
    private final Text subtitleText;
    private final Text text;
    private final Container controlContainer;

    private TutorialPlayerData playerData;
    private TutorialTopicData selectedTopic;
    private int selectedPageIndex;

    public TutorialArchiveMenu(MenuManager menuManager,
                               TutorialSettings tutorialSettings) {
        super(new VerticalLayout(), menuManager);
        this.tutorialSettings = tutorialSettings;
        this.palette = tutorialSettings.getPalette();

        TutorialSearchMode searchMode = tutorialSettings.getSearchMode();
        if (searchMode != TutorialSearchMode.SERVER) {
            this.searchEngine = new ClientSearchEngine(tutorialSettings.getSections(), searchMode);
        } else {
            this.searchEngine = null;
        }

        sectionsTabs = new Tabs("")
                .setSize(new V3(1136, 22));
        sectionsTabs.registerEvent(TabsUpdateEvent.class, event -> {
            int index = event.getIndex();
            switchSection(index);
        });
        Container sectionsTabsContainer = new Container()
                .setSize(new V3(1136, 22))
                .addChild(sectionsTabs);

        Text loadingText = new Text("\uF03A")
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
                .setColor(palette.getTopicsScrollHandleColor());
        topicsScroll.getBar()
                .setColor(palette.getTopicsScrollBarColor());
        topicsScroll.getLayout()
                .setUseScaledSize(false)
                .setSpacing(14);
        topicsScroll.registerEvent(PreRenderEvent.class, event ->
                topicsScroll.setScissorPadding(TOPICS_SCISSOR_PADDING * topicsScroll.getAbsoluteScale().getX())
        );
        VerticalLayout leftBlock = new VerticalLayout()
                .setSpacing(14)
                .addChild(searchInput, topicsScroll);

        image = new Image()
                .setCarveSize(4)
                .setOutlineColor(palette.getImageOutlineColor())
                .setOutline(2)
                .setSize(new V3(750, 350))
                .setOriginAndAlign(Relative.CENTER);
        imageContainer = new Container()
                .setSize(new V3(750, 350))
                .addChild(image);
        titleText = new Text()
                .setScale(1.24);
        subtitleText = new Text();
        text = new Text()
                .setAutoSkip(750);
        controlContainer = getControlContainer();

        VerticalLayout rightLayout = new VerticalLayout()
                .setSpacing(18)
                .addChild(imageContainer, titleText, subtitleText, text);
        Container rightBlock = new Container()
                .setSize(new V3(750, leftBlock.getSize().getY()))
                .addChild(rightLayout, controlContainer);

        HorizontalLayout layout = new HorizontalLayout()
                .setSpacing(14)
                .addChild(leftBlock, rightBlock);

        setOpenAnimation(true);
        setCloseAnimation(true);
        getRootElement()
                .setInset(14)
                .setSpacing(14)
                .setColor(palette.getBackgroundColor())
                .addChild(sectionsTabsContainer, layout);
    }

    private Container getControlContainer() {
        Button previousButton = new Button("\uE40C Назад")
                .setButtonColor(palette.getPageButtonColor())
                .setId("previous-button")
                .setOriginAndAlign(Relative.LEFT);
        previousButton.registerEvent(ButtonLeftActionEvent.class, event -> switchTopicPage(selectedPageIndex - 1));

        Button nextButton = new Button("Далее \uE40D")
                .setButtonColor(palette.getPageButtonColor())
                .setId("next-button")
                .setOriginAndAlign(Relative.RIGHT);
        nextButton.registerEvent(ButtonLeftActionEvent.class, event -> switchTopicPage(selectedPageIndex + 1));

        HorizontalLayout pageLayout = new HorizontalLayout()
                .setSpacing(8)
                .setId("page-layout")
                .setOriginAndAlign(Relative.CENTER);

        return new Container()
                .setSize(new V3(750, 38))
                .setOriginAndAlign(Relative.BOTTOM)
                .addChild(previousButton, nextButton, pageLayout);
    }

    private void initSections() {
        Set<String> availableTopics = playerData.getAvailableTopics();
        List<TutorialSectionData> sections = tutorialSettings.getSections();
        List<TabsElement> tabs = sections.stream()
                .map(section -> {
                    boolean hasAvailableTopics = section.getTopics().stream()
                            .anyMatch(topic -> availableTopics.contains(topic.getId()));

                    String sectionName = section.getSectionName();
                    TabsElement element = new TabsElement(sectionName, (int) TextUtil.getLocalizedTextWidth(sectionName));
                    element.setEnabled(hasAvailableTopics);

                    String description = section.getSectionDescription();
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
            TutorialSectionData section = tutorialSettings.getSections().get(sectionsTabs.getSelectedIndex());
            List<TutorialTopicData> topics = section.getTopics();
            setTopics(topics);
            return;
        }

        if (tutorialSettings.getSearchMode() == TutorialSearchMode.SERVER) {
            topicsScroll.clearChildren();
            searchInput.getElementById("loading-text").setEnabled(true);

            ModTransfer sendData = new ModTransfer()
                    .writeInt(sectionsTabs.getSelectedIndex())
                    .writeString(input);
            getMenuManager().getWada().getChannelManager()
                    .send(WadaChannel.SEARCH_TOPICS_TUTORIAL_MENU, sendData);
        } else {
            List<TutorialTopicData> topics = searchEngine.search(input).stream()
                    .filter(indexedTopic -> indexedTopic.getSectionIndex() == sectionsTabs.getSelectedIndex())
                    .map(indexedTopic -> {
                        TutorialSectionData section = tutorialSettings.getSections().get(indexedTopic.getSectionIndex());
                        return section.getTopics().get(indexedTopic.getTopicIndex());
                    })
                    .collect(Collectors.toList());
            setTopics(topics);
        }
    }

    public void setTopics(List<TutorialTopicData> topics) {
        topicsScroll.clearChildren();

        Set<String> availableTopics = playerData.getAvailableTopics();
        Set<String> readTopics = playerData.getReadTopics();

        for (TutorialTopicData tutorial : topics) {
            String id = tutorial.getId();
            if (!availableTopics.contains(id)) continue;

            boolean read = readTopics.contains(id);
            TutorialArchiveElement element = new TutorialArchiveElement(tutorial, read, palette);
            if (selectedTopic != null && selectedTopic.getId().equals(id)) {
                element.setActiveInstant(false);
            }
            element.registerEvent(ButtonLeftActionEvent.class, event -> openTopic(tutorial, 0));
            element.registerEvent(ButtonLeftActionEvent.class, event -> {
                if (readTopics.contains(id)) return;

                readTopics.add(id);
                element.getUnreadText().setEnabled(false);

                ChannelManager channelManager = getMenuManager().getWada().getChannelManager();
                ModTransfer sendData = new ModTransfer()
                        .writeString(id);
                channelManager.send(WadaChannel.PLAYER_READ_ARCHIVE_TOPIC, sendData);
            });

            topicsScroll.addChild(element);
        }

        AppearAnimation.playStaggered(topicsScroll.getChildren());
    }

    public void switchSection(int index) {
        switchSection(index, null, 0);
    }

    private void switchSection(int index, TutorialTopicData topic, int pageIndex) {
        selectedTopic = null;
        sectionsTabs.setSelected(index, false);
        // Вызовется событие с обновлением текста => топики заполнятся
        searchInput.setText("");

        if (topic == null) {
            openFirstTutorial();
        } else {
            openTopic(topic, pageIndex);
        }
    }

    private void openTopic(TutorialTopicData tutorial, int pageIndex) {
        if (selectedTopic != null && !selectedTopic.getId().equals(tutorial.getId())) {
            AbstractButton<?> element = getElementById(selectedTopic.getId(), AbstractButton.class);
            if (element != null) element.setActive(true);
        }
        this.selectedTopic = tutorial;
        AbstractButton<?> element = getElementById(tutorial.getId(), AbstractButton.class);
        if (element != null) element.setActive(false);

        String title = tutorial.getTitle();
        titleText.setValue(title);
        playFadeIn(titleText);

        switchTopicPage(pageIndex);
    }

    private void openFirstTutorial() {
        TutorialSectionData section = tutorialSettings.getSections().get(sectionsTabs.getSelectedIndex());
        Set<String> availableTopics = playerData.getAvailableTopics();
        TutorialTopicData topic = section.getTopics().stream()
                .filter(it -> availableTopics.contains(it.getId()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        String.format("Section '%s' has no available topics", section.getSectionName())));

        openTopic(topic, 0);
    }

    public void openTopic(String id, int pageIndex) {
        List<TutorialSectionData> sections = tutorialSettings.getSections();
        for (int i = 0; i < sections.size(); i++) {
            TutorialSectionData section = sections.get(i);
            for (TutorialTopicData topic : section.getTopics()) {
                if (topic.getId().equals(id)) {
                    switchSection(i, topic, pageIndex);
                    return;
                }
            }
        }

        throw new IllegalArgumentException(String.format("Tutorial with id %s not found", id));
    }

    private int getSectionIndex(String topicId) {
        List<TutorialSectionData> sections = tutorialSettings.getSections();
        for (int i = 0; i < sections.size(); i++) {
            for (TutorialTopicData topic : sections.get(i).getTopics()) {
                if (topic.getId().equals(topicId)) return i;
            }
        }

        return -1;
    }

    private void switchTopicPage(int pageIndex) {
        List<TutorialTopicData.Page> pages = selectedTopic.getPages();
        if (pageIndex < 0 || pageIndex >= pages.size()) {
            throw new IllegalArgumentException(String.format(
                    "Tutorial '%s' page index ('%s') out of bounds", selectedTopic.getTitle(), pageIndex));
        }

        controlContainer.getElementById("previous-button", AbstractButton.class).setEnabled(pageIndex > 0);
        controlContainer.getElementById("next-button", AbstractButton.class).setEnabled(pageIndex < pages.size() - 1);
        updatePageIndicators(pages.size(), pageIndex);

        this.selectedPageIndex = pageIndex;

        TutorialTopicData.Page page = pages.get(pageIndex);
        if (page.getImage() == null) {
            imageContainer.setEnabled(false);
        } else {
            imageContainer.setEnabled(true);
            ImageUtil.setTexture(image, page.getImage());
        }

        image.setScale(IMAGE_START_SCALE);
        SimpleAnimation.playScale(
                image,
                new V3(1, 1),
                Animation.DEFAULT_ANIMATION_SPEED,
                Animation.DEFAULT_OUT_ANIMATION
        );
        playFadeIn(image);

        String subtitle = page.getSubtitle();

        subtitleText.setValue(subtitle)
                .setEnabled(subtitle != null && !subtitle.isEmpty());

        text.setValue(page.getText());

        playFadeIn(subtitleText);
        playFadeIn(text);
    }

    private void updatePageIndicators(int pageCount, int pageIndex) {
        AbstractElement<?> pageLayout = controlContainer.getElementById("page-layout");
        List<AbstractElement<?>> indicators = pageLayout.getChildren();

        if (indicators.size() != pageCount) {
            pageLayout.clearChildren();
            for (int i = 0; i < pageCount; i++) {
                CarvedRectangle indicator = new CarvedRectangle()
                        .setColor(getPageIndicatorColor(i == pageIndex))
                        .setSize(new V3(20, 20));
                int index = i;
                indicator.registerEvent(MouseLeftClickEvent.class, event -> switchTopicPage(index));
                pageLayout.addChild(indicator);
            }
            return;
        }

        for (int i = 0; i < pageCount; i++) {
            CarvedRectangle indicator = (CarvedRectangle) indicators.get(i);
            SimpleAnimation.playColor(
                    indicator,
                    getPageIndicatorColor(i == pageIndex),
                    Animation.DEFAULT_ANIMATION_SPEED,
                    Animation.DEFAULT_OUT_ANIMATION
            );
        }
    }

    private Color getPageIndicatorColor(boolean selected) {
        return (selected ? palette.getPageIndicatorSelectedColor() : palette.getPageIndicatorColor()).clone();
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private void playFadeIn(AbstractElement<?> element) {
        AbstractElement raw = element;
        raw.setAlpha(0);
        SimpleAnimation.playAlpha(raw, 1.0, Animation.DEFAULT_ANIMATION_SPEED, Animation.DEFAULT_OUT_ANIMATION);
    }

    public void open(TutorialPlayerData playerData) {
        super.open();

        this.playerData = playerData;
        initSections();

        TutorialTopicData topic = selectedTopic;
        if (topic != null && playerData.getAvailableTopics().contains(topic.getId())) {
            switchSection(getSectionIndex(topic.getId()), topic, selectedPageIndex);
            return;
        }

        List<TutorialSectionData> sections = tutorialSettings.getSections();
        int firstAvailable = IntStream.range(0, sections.size())
                .filter(index -> sectionsTabs.getElement(index).isEnabled())
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No available topics"));

        switchSection(firstAvailable);
    }

}
