package dev.matswuuu.wada.menu.tutorial;

import dev.matswuuu.wada.menu.tutorial.data.TutorialSearchMode;
import dev.matswuuu.wada.menu.tutorial.data.TutorialSettings;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;

/**
 * Поисковой движок.
 * Используется, если {@link TutorialSettings#getSearchMode()} == {@link TutorialSearchMode#SERVER}}
 */
@FunctionalInterface
public interface SearchEngine {

    /**
     * @param player Игрок, который ищет топики
     * @param currentSection Индекс текущей секции
     * @param input Текст, который ввел игрок для поиска
     * @return Список ID найденных топиков
     */
    List<String> search(Player player, int currentSection, String input);

}
