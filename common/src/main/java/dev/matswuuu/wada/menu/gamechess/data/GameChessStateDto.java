package dev.matswuuu.wada.menu.gamechess.data;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.util.ArrayList;
import java.util.List;

/**
 * Снимок состояния шахмат, отправляемый сервером после каждого хода
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class GameChessStateDto {

    /**
     * Доска 8x8 с кодами {@link Pieces}
     */
    private byte[] board = new byte[64];

    /**
     * Чей ход: {@link Pieces#WHITE} или {@link Pieces#BLACK}
     */
    private int sideToMove;

    /**
     * Цвет игрока или -1, если еще не выбран
     */
    private int playerColor = -1;

    private boolean started;

    private int lastMoveFrom = -1;

    private int lastMoveTo = -1;

    /**
     * Клетка короля под шахом или -1
     */
    private int checkSquare = -1;

    /**
     * Легальные ходы игрока: {from, to, promotion}
     */
    private List<int[]> legalMoves = new ArrayList<>();

    /**
     * Ordinal {@link GameChessStatus}
     */
    private int status;

    /**
     * Сейчас думает бот, действия игрока игнорируются
     */
    private boolean botThinking;

    public GameChessStatus getStatusEnum() {
        return GameChessStatus.values()[status];
    }

}
