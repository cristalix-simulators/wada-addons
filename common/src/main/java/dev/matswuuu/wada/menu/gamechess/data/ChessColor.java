package dev.matswuuu.wada.menu.gamechess.data;

/**
 * Цвет фигур в шахматах. Порядок значений часть протокола
 */
public enum ChessColor {

    WHITE,
    BLACK;

    public ChessColor opposite() {
        return this == WHITE ? BLACK : WHITE;
    }

}
