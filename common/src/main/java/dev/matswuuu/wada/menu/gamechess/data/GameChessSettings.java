package dev.matswuuu.wada.menu.gamechess.data;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

@Accessors(chain = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GameChessSettings {

    private String title = "Шахматы";
    private int botDepth = 3;
    private long moveDelayMs = 400L;
    private String pieceTextureUrl = "https://storage.c7x.dev/matswuuu/chess/v1/pieces.png";

    /**
     * Цвет текста в шапке и статусных подписях
     */
    private int textColor = 0x776E65;

    /**
     * Цвета светлых и темных клеток и рамки доски
     */
    private int lightSquareColor = 0xEBECD0;
    private int darkSquareColor = 0x86A666;
    private int frameColor = 0x55664F;

    /**
     * Цвета подсветки: выбранная фигура, последний ход, шах,
     * точки возможных ходов и взятий
     */
    private int selectedSquareColor = 0xFFEB3B;
    private int lastMoveColor = 0xFFF176;
    private int checkColor = 0xE53935;
    private int moveDotColor = 0x222222;
    private int captureDotColor = 0x222222;

    public GameChessSettings(int botDepth) {
        this.botDepth = botDepth;
    }

}
