package dev.matswuuu.wada.menu.minesweeper.data;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

@Accessors(chain = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MinesweeperSettings {

    private int width = 9;
    private int height = 9;
    private int minesCount = 10;
    private String title = "Сапёр";
    private String flagImage;
    private String mineImage;

    /**
     * Цвет заголовка в шапке
     */
    private int titleColor = 0x3C4650;

    /**
     * Цвета клеток: закрытая, открытая и клетка с миной
     */
    private int hiddenCellColor = 0xAEBDC9;
    private int revealedCellColor = 0xE9EEF2;
    private int mineCellColor = 0xE06C5A;

    /**
     * Цвета текста на клетках: цифры, флажок и неправильный флажок
     */
    private int cellTextColor = 0x3B4750;
    private int flagTextColor = 0xD84315;
    private int wrongFlagTextColor = 0x9E9E9E;

    /**
     * Цвета цифр соседних мин (1-8)
     */
    private int[] numberColors = {
            0x1976D2,
            0x388E3C,
            0xD32F2F,
            0x7B1FA2,
            0xBF360C,
            0x00838F,
            0x455A64,
            0x616161
    };

    public MinesweeperSettings(int width, int height, int minesCount) {
        this.width = width;
        this.height = height;
        this.minesCount = minesCount;
    }

}
