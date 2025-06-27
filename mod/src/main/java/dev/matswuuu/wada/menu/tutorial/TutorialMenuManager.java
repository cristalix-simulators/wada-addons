package dev.matswuuu.wada.menu.tutorial;

import dev.matswuuu.wada.AbstractModule;
import dev.matswuuu.wada.AddonsProtocolVersion;
import dev.matswuuu.wada.WadaChannel;
import dev.matswuuu.wada.menu.tutorial.data.TutorialSettings;
import dev.matswuuu.wada.util.GsonUtil;
import dev.matswuuu.wada.util.GzipUtils;
import gg.cristalix.enginex.transfer.ModTransfer;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.ArrayList;
import java.util.stream.Collectors;

@FieldDefaults(level = AccessLevel.PRIVATE )
public class TutorialMenuManager extends AbstractModule {

    TutorialSettings tutorialSettings;
    TutorialMenu tutorialMenu;

    private void setTutorialSettings(TutorialSettings tutorialSettings) {
        this.tutorialSettings = tutorialSettings;
        tutorialMenu = new TutorialMenu(wada.getMenuManager(), tutorialSettings);
    }

    @Override
    public void init() {
        registerChannel(WadaChannel.SETTINGS_TUTORIAL_MENU, data -> {
            val protocolVersion = data.readByte();
            if (protocolVersion == AddonsProtocolVersion.SETTINGS_TUTORIAL_MENU) {
                val json = GzipUtils.readCompressedString(data.getBuffer());
                val settings = GsonUtil.fromJson(json, TutorialSettings.class);
                setTutorialSettings(settings);
            }
        });
        registerChannel(WadaChannel.OPEN_TUTORIAL_MENU, data -> {
            val protocolVersion = data.readByte();
            if (protocolVersion == AddonsProtocolVersion.OPEN_TUTORIAL_MENU) {
                tutorialMenu.openMenu();
            }
        });
        registerChannel(WadaChannel.OPEN_TOPIC_TUTORIAL_MENU, data -> {
            val protocolVersion = data.readByte();
            if (protocolVersion == AddonsProtocolVersion.OPEN_TOPIC_TUTORIAL_MENU) {
                val topicId = data.readString();
                val pageIndex = data.readInt();
                tutorialMenu.openTopic(topicId, pageIndex);
            }
        });
        registerChannel(WadaChannel.SEARCH_RESULTS_TUTORIAL_MENU, data -> {
            val protocolVersion = data.readByte();
            if (protocolVersion == AddonsProtocolVersion.SEARCH_RESULTS_TUTORIAL_MENU) {
                val ids = data.readCollection(ArrayList::new, ModTransfer::readString);
                val topics = ids.stream()
                        .map(tutorialMenu::getTopic)
                        .collect(Collectors.toList());
                tutorialMenu.getElementById("loading-text").setEnabled(false);
                tutorialMenu.setTopics(topics);
            }
        });
    }

    @Override
    public void load() {

    }

    @Override
    public void unload() {
        tutorialMenu = null;
    }

}
