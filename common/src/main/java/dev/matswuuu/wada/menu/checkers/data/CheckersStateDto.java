package dev.matswuuu.wada.menu.checkers.data;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.util.ArrayList;
import java.util.List;

/**
 * Снимок состояния шашек, отправляемый сервером после каждого хопа
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class CheckersStateDto {

    /**
     * Поле 8x8 с кодами {@link CheckersPiece}
     */
    private int[][] grid;

    /**
     * Шашки, которыми сейчас можно ходить: {x, y}
     */
    private List<int[]> movablePieces = new ArrayList<>();

    /**
     * Все доступные назначения: {fromX, fromY, toX, toY}
     */
    private List<int[]> destinations = new ArrayList<>();

    /**
     * Серия взятий продолжается
     */
    private boolean midChain;

    private int chainX = -1;

    private int chainY = -1;

    /**
     * Шашек взято игроком (у черных)
     */
    private int capturedByPlayer;

    /**
     * Шашек потеряно игроком (взято ботом)
     */
    private int lostByPlayer;

    /**
     * Сейчас думает бот, действия игрока игнорируются
     */
    private boolean botThinking;

    private boolean gameOver;

    /**
     * Ordinal {@link CheckersResult} или -1, если партия не окончена
     */
    private int result = -1;

    public CheckersResult getResultEnum() {
        return result < 0 ? null : CheckersResult.values()[result];
    }

}
