package dev.matswuuu.wada.menu.tutorial;

import dev.matswuuu.wada.AddonsProtocolVersion;
import dev.matswuuu.wada.WadaAddons;
import dev.matswuuu.wada.WadaChannel;
import dev.matswuuu.wada.event.tutorial.PlayerReadTopicEvent;
import dev.matswuuu.wada.menu.IAddonsMenuManager;
import dev.matswuuu.wada.menu.tutorial.data.TutorialPlayerData;
import dev.matswuuu.wada.menu.tutorial.data.TutorialSettings;
import dev.matswuuu.wada.menu.tutorial.data.TutorialTopicData;
import dev.matswuuu.wada.util.GzipUtils;
import gg.cristalix.wada.transfer.ModTransfer;
import io.netty.buffer.Unpooled;
import lombok.AccessLevel;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerPostJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class TutorialMenuModule implements ITutorialMenuModule, Listener {

    final Map<UUID, Boolean> playerTutorialMap = new HashMap<>();

    TutorialSettings tutorialSettings;
    TutorialPlayerDataProvider playerDataProvider;
    SearchEngine searchEngine;

    public TutorialMenuModule() {
        this.playerDataProvider = player -> {
            val readTopics = tutorialSettings.getSections().stream()
                    .flatMap(v -> v.getTopics().stream())
                    .map(TutorialTopicData::getId)
                    .collect(Collectors.toSet());
            return new TutorialPlayerData()
                    .setAvailableTopics(readTopics)
                    .setReadTopics(readTopics);
        };

        WadaAddons.registerBukkitEvents(this);
        WadaAddons.registerWadaChannel(WadaChannel.PLAYER_READ_ARCHIVE_TOPIC, (player, data) -> {
            val topicId = data.readString();
            new PlayerReadTopicEvent(player, topicId).callEvent();
        });
        WadaAddons.registerWadaChannel(WadaChannel.SEARCH_TOPICS_TUTORIAL_MENU, (player, data) -> {
            val currentSection = data.readInt();
            val input = data.readString();
            Objects.requireNonNull(searchEngine, "Search engine is not set");

            val ids = searchEngine.search(player, currentSection, input);
            new ModTransfer()
                    .writeByte(AddonsProtocolVersion.SEARCH_RESULTS_TUTORIAL_MENU)
                    .writeCollection(ids, ModTransfer::writeString)
                    .send(WadaChannel.SEARCH_RESULTS_TUTORIAL_MENU, player);
        });
    }

    @Override
    public void setTutorialSettings(@Nullable TutorialSettings tutorialSettings) {
        this.tutorialSettings = tutorialSettings;
    }

    @Override
    public @Nullable TutorialSettings getTutorialSettings() {
        return tutorialSettings;
    }

    @SneakyThrows
    @Override
    public void sendSettings(@NotNull TutorialSettings tutorialSettings,
                             @NotNull Player... players) {
        for (val player : players) {
            val playerId = player.getUniqueId();
            playerTutorialMap.put(playerId, true);
        }

        val bytes = GzipUtils.jsonCompress(tutorialSettings);
        new ModTransfer()
                .writeByte(AddonsProtocolVersion.SETTINGS_TUTORIAL_MENU)
                .writeBuffer(Unpooled.wrappedBuffer(bytes))
                .send(WadaChannel.PREFIX + WadaChannel.SETTINGS_TUTORIAL_MENU, players);
    }

    @Override
    public void setPlayerDataProvider(@NotNull TutorialPlayerDataProvider playerDataProvider) {
        this.playerDataProvider = playerDataProvider;
    }

    @SneakyThrows
    @Override
    public void openArchive(@NotNull Player... players) {
        for (val player : players) {
            val playerId = player.getUniqueId();
            if (!playerTutorialMap.containsKey(playerId) && tutorialSettings != null) {
                sendSettings(tutorialSettings, player);
            }
        }

        for (val player : players) {
            val playerData = playerDataProvider.getPlayerData(player);
            val bytes = GzipUtils.jsonCompress(playerData);

            new ModTransfer()
                    .writeByte(AddonsProtocolVersion.OPEN_ARCHIVE_TUTORIAL_MENU)
                    .writeBuffer(Unpooled.wrappedBuffer(bytes))
                    .send(WadaChannel.PREFIX + WadaChannel.OPEN_ARCHIVE_TUTORIAL_MENU, player);
        }
    }

    @Override
    public void openTopic(@NotNull Player player, @NotNull String topicId, int pageIndex) {
        new ModTransfer()
                .writeByte(AddonsProtocolVersion.OPEN_ARCHIVE_TOPIC_TUTORIAL_MENU)
                .writeString(topicId)
                .writeInt(pageIndex)
                .send(WadaChannel.PREFIX + WadaChannel.OPEN_ARCHIVE_TOPIC_TUTORIAL_MENU, player);
    }

    @Override
    public void setSearchEngine(@Nullable SearchEngine searchEngine) {
        this.searchEngine = searchEngine;
    }

    @SneakyThrows
    @Override
    public void openTutorial(@NotNull String topicId, boolean force, @NotNull Player... players) {
        for (val player : players) {
            val playerId = player.getUniqueId();
            if (!playerTutorialMap.containsKey(playerId) && tutorialSettings != null) {
                sendSettings(tutorialSettings, player);
            }
        }

        new ModTransfer()
                .writeString(topicId)
                .writeBoolean(force)
                .send(WadaChannel.PREFIX + WadaChannel.OPEN_TUTORIAL_MENU, players);
    }

    @EventHandler
    public void onPlayerPostJoin(PlayerPostJoinEvent event) {
        if (tutorialSettings != null) {
            val player = event.getPlayer();
            sendSettings(tutorialSettings, player);
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        val playerId = event.getPlayer().getUniqueId();
        playerTutorialMap.remove(playerId);
    }

}
