package dev.matswuuu.wada.menu.minesweeper.data;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * Снимок состояния сапёра.
 * <p>
 * Коды ячеек в {@link #cells}:
 * <ul>
 *     <li>-1 - закрыта</li>
 *     <li>-2 - флажок</li>
 *     <li>-3 - ошибочный флажок (только в статусе LOST)</li>
 *     <li>0..8 - открыта, количество мин рядом</li>
 *     <li>9 - мина (только в статусе LOST)</li>
 * </ul>
 * Мины передаются только после конца партии
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class MinesweeperStateDto {

    public static final int HIDDEN = -1;
    public static final int FLAGGED = -2;
    public static final int WRONG_FLAG = -3;
    public static final int MINE = 9;

    private int width;

    private int height;

    private int minesCount;

    private int[][] cells;

    /**
     * Сколько секунд прошло с первого открытия
     */
    private int elapsedSeconds;

    /**
     * Ordinal {@link MinesweeperStatus}
     */
    private int status;

    public MinesweeperStatus getStatusEnum() {
        return MinesweeperStatus.values()[status];
    }

}
