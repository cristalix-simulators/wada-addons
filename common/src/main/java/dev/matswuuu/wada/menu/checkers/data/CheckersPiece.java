package dev.matswuuu.wada.menu.checkers.data;

/**
 * Коды шашек в сетке поля. Часть протокола
 */
public final class CheckersPiece {

    public static final int EMPTY = 0;
    public static final int WHITE_MAN = 1;
    public static final int WHITE_KING = 2;
    public static final int BLACK_MAN = -1;
    public static final int BLACK_KING = -2;

    private CheckersPiece() {
    }

}
