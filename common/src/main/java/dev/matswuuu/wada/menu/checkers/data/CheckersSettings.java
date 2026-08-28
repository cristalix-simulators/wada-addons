package dev.matswuuu.wada.menu.checkers.data;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

@Accessors(chain = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CheckersSettings {

    private String title = "Шашки";
    private int botDepth = 3;

    /**
     * Цвет текста в шапке и статусных подписях
     */
    private int textColor = 0x776E65;

    /**
     * Цвета светлых и темных клеток поля
     */
    private int lightSquareColor = 0xE4CFA4;
    private int darkSquareColor = 0xA0764B;

    /**
     * Цвета шашек и точек дамок
     */
    private int whitePieceColor = 0xF3EBDB;
    private int blackPieceColor = 0x3A2E22;
    private int whiteKingDotColor = 0xC9A227;
    private int blackKingDotColor = 0xD8C9A3;

    /**
     * Цвета подсветки выбранной шашки и возможных ходов
     */
    private int selectedSquareColor = 0xFFD54F;
    private int destinationSquareColor = 0x66BB6A;

    public CheckersSettings(String title) {
        this.title = title;
    }

}
