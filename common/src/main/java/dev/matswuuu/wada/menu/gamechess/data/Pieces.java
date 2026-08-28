package dev.matswuuu.wada.menu.gamechess.data;

/**
 * Кодировка фигур на доске. Часть протокола
 */
public final class Pieces {

    public static final int EMPTY = 0;

    public static final int PAWN = 1;
    public static final int KNIGHT = 2;
    public static final int BISHOP = 3;
    public static final int ROOK = 4;
    public static final int QUEEN = 5;
    public static final int KING = 6;

    public static final int WHITE = 0;
    public static final int BLACK = 1;

    private Pieces() {
    }

    public static int of(int color, int type) {
        return (color << 3) | type;
    }

    public static int colorOf(int piece) {
        return piece >> 3;
    }

    public static int typeOf(int piece) {
        return piece & 7;
    }

}
