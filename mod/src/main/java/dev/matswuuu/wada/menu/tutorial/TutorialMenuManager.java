package dev.matswuuu.wada.menu.tutorial;

import dev.matswuuu.wada.AbstractModule;
import dev.matswuuu.wada.AddonsProtocolVersion;
import dev.matswuuu.wada.WadaChannel;
import dev.matswuuu.wada.menu.tutorial.data.TutorialPlayerData;
import dev.matswuuu.wada.menu.tutorial.data.TutorialSettings;
import dev.matswuuu.wada.menu.tutorial.data.TutorialTopicData;
import dev.matswuuu.wada.util.GsonUtil;
import dev.matswuuu.wada.util.GzipUtils;
import dev.xdark.clientapi.event.network.PluginMessage;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.element.screen.AbstractGuiScreen;
import gg.cristalix.enginex.transfer.ModTransfer;
import io.netty.buffer.ByteBuf;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;

import java.util.ArrayList;
import java.util.stream.Collectors;

@FieldDefaults(level = AccessLevel.PRIVATE )
public class TutorialMenuManager extends AbstractModule {

    TutorialSettings tutorialSettings;
    TutorialArchiveMenu archiveTutorialMenu;
    TutorialMenu tutorialMenu;

    private void setTutorialSettings(TutorialSettings tutorialSettings) {
        this.tutorialSettings = tutorialSettings;
        archiveTutorialMenu = new TutorialArchiveMenu(wada.getMenuManager(), tutorialSettings);
        tutorialMenu = new TutorialMenu(wada.getMenuManager());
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
        registerChannel(WadaChannel.OPEN_ARCHIVE_TUTORIAL_MENU, data -> {
            val protocolVersion = data.readByte();
            if (protocolVersion == 1) {
                archiveTutorialMenu.open(new TutorialPlayerData());
            } else if (protocolVersion == 2) {
                val json = GzipUtils.readCompressedString(data.getBuffer());
                val playerData = GsonUtil.fromJson(json, TutorialPlayerData.class);
                archiveTutorialMenu.open(playerData);
            }
        });
        registerChannel(WadaChannel.OPEN_ARCHIVE_TOPIC_TUTORIAL_MENU, data -> {
            val protocolVersion = data.readByte();
            if (protocolVersion == AddonsProtocolVersion.OPEN_ARCHIVE_TOPIC_TUTORIAL_MENU) {
                val topicId = data.readString();
                val pageIndex = data.readInt();
                archiveTutorialMenu.openTopic(topicId, pageIndex);
            }
        });
        registerChannel(WadaChannel.SEARCH_RESULTS_TUTORIAL_MENU, data -> {
            val protocolVersion = data.readByte();
            if (protocolVersion == AddonsProtocolVersion.SEARCH_RESULTS_TUTORIAL_MENU) {
                val ids = data.readCollection(ArrayList::new, ModTransfer::readString);
                val topics = ids.stream()
                        .map(tutorialSettings::getTopic)
                        .collect(Collectors.toList());
                archiveTutorialMenu.getElementById("loading-text").setEnabled(false);
                archiveTutorialMenu.setTopics(topics);
            }
        });
        registerChannel(WadaChannel.OPEN_TUTORIAL_MENU, data -> {
            val topicId = data.readString();
            val tutorialData = tutorialSettings.getTopic(topicId);
            if (tutorialData == null) {
                throw new IllegalArgumentException(String.format("No topic for %s", topicId));
            }

            val force = data.readBoolean();
            val openedScreen = Enginex.getScreen();

            if (force || openedScreen == null) {
                tutorialMenu.openTutorial(tutorialData);
            } else {
                PluginMessage.BUS.fire(new PluginMessage() {

                    @Override
                    public String getChannel() {
                        return WadaChannel.PREFIX + WadaChannel.TRY_OPEN_TUTORIAL_MENU;
                    }

                    @Override
                    public ByteBuf getData() {
                        return new ModTransfer()
                                .writeJson(tutorialData)
                                .getBuffer();
                    }

                });
            }
        });
    }

    @Override
    public void load() {

    }

    @Override
    public void unload() {
        archiveTutorialMenu = null;
    }

}
