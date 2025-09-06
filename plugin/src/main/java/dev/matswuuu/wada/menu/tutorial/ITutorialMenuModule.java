package dev.matswuuu.wada.menu.tutorial;

import dev.matswuuu.wada.menu.tutorial.data.TutorialSearchMode;
import dev.matswuuu.wada.menu.tutorial.data.TutorialSettings;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Range;

import java.util.Collection;

public interface ITutorialMenuModule {

    void setTutorialSettings(@Nullable TutorialSettings tutorialSettings);

    @Nullable
    TutorialSettings getTutorialSettings();

    void sendSettings(@NotNull TutorialSettings tutorialSettings,
                      @NotNull Player... players);

    default void sendSettings(@NotNull TutorialSettings tutorialSettings,
                              @NotNull Collection<Player> players) {
        sendSettings(tutorialSettings, players.toArray(new Player[0]));
    }

    void setPlayerDataProvider(@NotNull TutorialPlayerDataProvider playerDataProvider);

    /**
     * @deprecated Use {@link ITutorialMenuModule#open(Player...)}
     */
    @Deprecated
    default void open(@NotNull Player... players) {
        openArchive(players);
    }

    /**
     * @deprecated Use {@link ITutorialMenuModule#open(Collection)}
     */
    @Deprecated
    default void open(@NotNull Collection<Player> players) {
        openArchive(players.toArray(new Player[0]));
    }

    /**
     * Открывает меню со всеми туториалами
     * @param players Игроки, у которых откроется меню
     */
    void openArchive(@NotNull Player... players);

    default void openArchive(@NotNull Collection<Player> players) {
        open(players.toArray(new Player[0]));
    }

    /**
     * @param player Игрок, у которого откроется меню со всеми туториалами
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

    /**
     * Открывает туториал
     * @param topicId ID туториала, берется из {@link TutorialSettings}
     * @param force Если true - откроется скрин, если force - будет отправлен
     *              пакет дургим модам на открытие модалки
     * @param players Игроки, у которых откроется туториал
     */
    void openTutorial(@NotNull String topicId, boolean force, @NotNull Player... players);

    /**
     * Открывает туториал
     * @param topicId ID туториала, берется из {@link TutorialSettings}
     * @param players Игроки, у которых откроется туториал
     */
    default void openTutorial(@NotNull String topicId, @NotNull Player... players) {
        openTutorial(topicId, true, players);
    }

    default void openTutorial(@NotNull String topicId, @NotNull Collection<Player> players) {
        openTutorial(topicId, players.toArray(new Player[0]));
    }

}
