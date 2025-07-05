package dev.matswuuu.wada.menu.tutorial;

import dev.matswuuu.wada.AddonsProtocolVersion;
import dev.matswuuu.wada.WadaAddons;
import dev.matswuuu.wada.WadaChannel;
import dev.matswuuu.wada.menu.IAddonsMenuManager;
import dev.matswuuu.wada.menu.tutorial.data.TutorialSettings;
import dev.matswuuu.wada.menu.tutorial.data.TutorialTopicData;
import dev.matswuuu.wada.util.GzipUtils;
import io.netty.buffer.Unpooled;
import lombok.AccessLevel;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.util.ModTransfer;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class TutorialMenuModule implements ITutorialMenuModule, Listener {

    final Map<UUID, Boolean> playerTutorialMap = new HashMap<>();
    final IAddonsMenuManager menuManager;

    TutorialSettings tutorialSettings;
    SearchEngine searchEngine;

    public TutorialMenuModule(IAddonsMenuManager menuManager) {
        this.menuManager = menuManager;
        getWada().registerBukkitEvents(this);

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
    public Wada getWada() {
        return menuManager.getWada();
    }

    @Override
    public void setTutorialSettings(@Nullable TutorialSettings tutorialSettings) {
        this.tutorialSettings = tutorialSettings;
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
    public void openArchive(@NotNull Player... players) {
        for (val player : players) {
            val playerId = player.getUniqueId();
            if (!playerTutorialMap.containsKey(playerId) && tutorialSettings != null) {
                sendSettings(tutorialSettings, player);
            }
        }

        new ModTransfer()
                .writeByte(AddonsProtocolVersion.OPEN_ARCHIVE_TUTORIAL_MENU)
                .send(WadaChannel.PREFIX + WadaChannel.OPEN_ARCHIVE_TUTORIAL_MENU, players);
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
    public void openTutorial(@NotNull String topicId, @NotNull Player... players) {
        for (val player : players) {
            val playerId = player.getUniqueId();
            if (!playerTutorialMap.containsKey(playerId) && tutorialSettings != null) {
                sendSettings(tutorialSettings, player);
            }
        }

        new ModTransfer()
                .writeByte(AddonsProtocolVersion.OPEN_TUTORIAL_MENU)
                .writeString(topicId)
                .send(WadaChannel.PREFIX + WadaChannel.OPEN_TUTORIAL_MENU, players);
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        val playerId = event.getPlayer().getUniqueId();
        playerTutorialMap.remove(playerId);
    }

}
