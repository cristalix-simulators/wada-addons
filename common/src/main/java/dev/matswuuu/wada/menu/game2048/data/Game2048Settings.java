package dev.matswuuu.wada.menu.game2048.data;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.util.LinkedHashMap;
import java.util.Map;

@Accessors(chain = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Game2048Settings {

    private int gridSize = 4;
    private int winValue = 2048;
    private String title = "2048";

    /**
     * Цвет текста в шапке и статусных подписях
     */
    private int titleColor = 0x776E65;

    /**
     * Цвет пустой клетки (полупрозрачный, прозрачность задается в моде)
     */
    private int emptyTileColor = 0xEEE4DA;

    /**
     * Цвета текста на плитках: темный для плиток 2 и 4, светлый для остальных
     */
    private int darkTextColor = 0x776E65;
    private int lightTextColor = 0xF9F6F2;

    /**
     * Палитра плиток: значение плитки -> цвет
     */
    private Map<Integer, Integer> tileColors = createDefaultTileColors();

    /**
     * Цвет плиток со значением больше максимального из палитры
     */
    private int overMaxTileColor = 0x3C3A32;

    public Game2048Settings(int gridSize) {
        this.gridSize = gridSize;
    }

    private static Map<Integer, Integer> createDefaultTileColors() {
        Map<Integer, Integer> colors = new LinkedHashMap<>();
        colors.put(2, 0xEEE4DA);
        colors.put(4, 0xEDE0C8);
        colors.put(8, 0xF2B179);
        colors.put(16, 0xF59563);
        colors.put(32, 0xF67C5F);
        colors.put(64, 0xF65E3B);
        colors.put(128, 0xEDCF72);
        colors.put(256, 0xEDCC61);
        colors.put(512, 0xEDC850);
        colors.put(1024, 0xEDC53F);
        colors.put(2048, 0xEDC22E);
        return colors;
    }

}
