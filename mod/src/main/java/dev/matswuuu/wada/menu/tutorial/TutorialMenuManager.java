package dev.matswuuu.wada.menu.tutorial;

import dev.matswuuu.wada.AbstractModule;
import dev.matswuuu.wada.AddonsProtocolVersion;
import dev.matswuuu.wada.WadaChannel;
import dev.matswuuu.wada.menu.tutorial.data.TutorialPlayerData;
import dev.matswuuu.wada.menu.tutorial.data.TutorialSettings;
import dev.matswuuu.wada.menu.tutorial.data.TutorialTopicData;
import dev.matswuuu.wada.util.GsonUtil;
import dev.xdark.clientapi.event.network.PluginMessage;
import dev.xdark.clientapi.gui.Screen;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.transfer.ModTransfer;
import io.netty.buffer.ByteBuf;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class TutorialMenuManager extends AbstractModule {

    private TutorialSettings tutorialSettings;
    private TutorialArchiveMenu archiveTutorialMenu;
    private TutorialMenu tutorialMenu;

    private void setTutorialSettings(TutorialSettings tutorialSettings) {
        this.tutorialSettings = tutorialSettings;
        archiveTutorialMenu = new TutorialArchiveMenu(wada.getMenuManager(), tutorialSettings);
        tutorialMenu = new TutorialMenu(wada.getMenuManager());
    }

    @Override
    public void init() {
        registerChannel(WadaChannel.SETTINGS_TUTORIAL_MENU, data -> {
            byte protocolVersion = data.readByte();
            if (protocolVersion == AddonsProtocolVersion.SETTINGS_TUTORIAL_MENU) {
                String json = data.readString();
                TutorialSettings settings = GsonUtil.fromJson(json, TutorialSettings.class);
                setTutorialSettings(settings);
            }
        });
        registerChannel(WadaChannel.OPEN_ARCHIVE_TUTORIAL_MENU, data -> {
            byte protocolVersion = data.readByte();
            if (protocolVersion == 1) {
                archiveTutorialMenu.open(new TutorialPlayerData());
            } else if (protocolVersion == 2) {
                String json = data.readString();
                TutorialPlayerData playerData = GsonUtil.fromJson(json, TutorialPlayerData.class);
                archiveTutorialMenu.open(playerData);
            }
        });
        registerChannel(WadaChannel.OPEN_ARCHIVE_TOPIC_TUTORIAL_MENU, data -> {
            byte protocolVersion = data.readByte();
            if (protocolVersion == AddonsProtocolVersion.OPEN_ARCHIVE_TOPIC_TUTORIAL_MENU) {
                String topicId = data.readString();
                int pageIndex = data.readInt();
                archiveTutorialMenu.openTopic(topicId, pageIndex);
            }
        });
        registerChannel(WadaChannel.SEARCH_RESULTS_TUTORIAL_MENU, data -> {
            byte protocolVersion = data.readByte();
            if (protocolVersion == AddonsProtocolVersion.SEARCH_RESULTS_TUTORIAL_MENU) {
                ArrayList<String> ids = data.readCollection(ArrayList::new, ModTransfer::readString);
                List<TutorialTopicData> topics = ids.stream()
                        .map(tutorialSettings::getTopic)
                        .collect(Collectors.toList());
                archiveTutorialMenu.getElementById("loading-text").setEnabled(false);
                archiveTutorialMenu.setTopics(topics);
            }
        });
        registerChannel(WadaChannel.OPEN_TUTORIAL_MENU, data -> {
            String topicId = data.readString();
            TutorialTopicData tutorialData = tutorialSettings.getTopic(topicId);
            boolean force = data.readBoolean();
            Screen openedScreen = Enginex.getScreen();

            if (tutorialData != null && (force || openedScreen == null)) {
                tutorialMenu.openTutorial(tutorialData);
            } else {
                PluginMessage.BUS.fire(new PluginMessage() {

                    @Override
                    public String getChannel() {
                        return WadaChannel.PREFIX + WadaChannel.TRY_OPEN_TUTORIAL_MENU;
                    }

                    @Override
                    public ByteBuf getData() {
                        if (tutorialData == null) {
                            return new ModTransfer()
                                    .writeBoolean(false)
                                    .getBuffer();
                        } else {
                            return new ModTransfer()
                                    .writeBoolean(true)
                                    .writeJson(tutorialData)
                                    .getBuffer();
                        }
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
