package dev.matswuuu.wada.menu.game2048.data;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * Снимок состояния 2048, отправляемый сервером после каждого действия игрока
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class Game2048StateDto {

    /**
     * Поле размером gridSize x gridSize (0 - пустая клетка)
     */
    private int[][] grid;

    private int score;

    /**
     * Была ли достигнута выигрышная плитка за партию
     */
    private boolean won;

    private boolean gameOver;

    /**
     * true только в том состоянии, в котором плитка была собрана впервые
     */
    private boolean justWon;

}
