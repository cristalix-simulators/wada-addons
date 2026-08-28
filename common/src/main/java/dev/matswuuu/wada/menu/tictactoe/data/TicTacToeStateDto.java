package dev.matswuuu.wada.menu.tictactoe.data;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * Снимок состояния крестиков-ноликов
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class TicTacToeStateDto {

    /**
     * Поле gridSize x gridSize с кодами {@link TicTacToeMark}
     */
    private int[][] grid;

    /**
     * Ход игрока
     */
    private boolean yourTurn;

    /**
     * Сейчас думает бот, действия игрока игнорируются
     */
    private boolean botThinking;

    /**
     * Ordinal {@link TicTacToeResult} или -1, если партия не окончена
     */
    private int result = -1;

    public TicTacToeResult getResultEnum() {
        return result < 0 ? null : TicTacToeResult.values()[result];
    }

}
