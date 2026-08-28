package dev.matswuuu.wada.menu.gamechess.data;

import lombok.EqualsAndHashCode;
import lombok.Getter;

/**
 * Ход в шахматах: индексы клеток от 0 (a8) до 63 (h1)
 */
@Getter
@EqualsAndHashCode
public class Move {

    private final int from;
    private final int to;
    private final int promotion;
    private final boolean castling;
    private final boolean enPassant;
    private final boolean doublePush;

    public Move(int from, int to) {
        this(from, to, 0, false, false, false);
    }

    public Move(int from, int to, int promotion) {
        this(from, to, promotion, false, false, false);
    }

    public Move(int from, int to, int promotion, boolean castling, boolean enPassant, boolean doublePush) {
        this.from = from;
        this.to = to;
        this.promotion = promotion;
        this.castling = castling;
        this.enPassant = enPassant;
        this.doublePush = doublePush;
    }

}
