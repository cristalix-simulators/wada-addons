package dev.matswuuu.wada.menu.tutorial;

import dev.matswuuu.wada.menu.tutorial.data.TutorialSearchMode;
import dev.matswuuu.wada.menu.tutorial.data.TutorialSettings;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Range;
import ru.cristalix.wada.module.IModule;

import java.util.Collection;

public interface ITutorialMenuModule extends IModule {

    void setTutorialMenuSettings(@Nullable TutorialSettings tutorialSettings);

    void sendSettings(@NotNull TutorialSettings tutorialSettings,
                      @NotNull Player... players);

    default void sendSettings(@NotNull TutorialSettings tutorialSettings,
                              @NotNull Collection<Player> players) {
        sendSettings(tutorialSettings, players.toArray(new Player[0]));
    }

    void open(@NotNull Player... players);

    default void open(@NotNull Collection<Player> players) {
        open(players.toArray(new Player[0]));
    }

    /**
     * @param player Игрок, у которого откроется меню
     * @param topicId ID топика, который будет открыт
     * @param pageIndex Индекс страницы, которая будет открыта
     */
    void openTopic(@NotNull Player player,
                   @NotNull String topicId,
                   @Range(from = 0, to = Integer.MAX_VALUE) int pageIndex);

    /**
     * @param searchEngine Поисковой движок, который будет использован,
     *                     если {@link TutorialSettings#getSearchMode()} == {@link TutorialSearchMode#SERVER}}
     */
    void setSearchEngine(@Nullable SearchEngine searchEngine);

}
