package dev.matswuuu.wada.menu.stacktower.data;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.util.ArrayList;
import java.util.List;

/**
 * Полный снимок состояния стэка, отправляется сервером на каждом шаге игры
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class StackTowerStateDto {

    /**
     * Поставленные ряды снизу вверх: {x, длина}
     */
    private List<int[]> rows = new ArrayList<>();

    /**
     * Позиция левого края движущегося сегмента в текущем ряду
     */
    private int segmentX;

    /**
     * Длина движущегося сегмента
     */
    private int segmentLength;

    /**
     * Номер текущего ряда (0 - нижний)
     */
    private int row;

    private int score;

    private boolean gameOver;

    private boolean won;

}
