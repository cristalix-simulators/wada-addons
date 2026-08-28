package dev.matswuuu.wada.menu.minesweeper.element;

import dev.matswuuu.wada.menu.minesweeper.data.MinesweeperSettings;
import dev.matswuuu.wada.menu.minesweeper.data.MinesweeperStateDto;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.math.V3;
import lombok.AccessLevel;
import lombok.Getter;

@Getter
public class MineBoardElement extends Container {

    public static final double GAP = 5;
    public static final double MAX_BOARD_SIZE = 640;

    private final int width;
    private final int height;
    private final double cellSize;

    @Getter(AccessLevel.NONE)
    private final CellElement[][] cells;

    public MineBoardElement(MinesweeperSettings settings, CellElement.CellCallback callback) {
        this.width = settings.getWidth();
        this.height = settings.getHeight();
        this.cellSize = computeCellSize(width);

        double boardWidth = width * cellSize + (width + 1) * GAP;
        double boardHeight = height * cellSize + (height + 1) * GAP;
        setSize(new V3(boardWidth, boardHeight));

        this.cells = new CellElement[height][width];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                CellElement cell = new CellElement(x, y,
                        GAP + x * (cellSize + GAP),
                        GAP + y * (cellSize + GAP),
                        cellSize, settings.getFlagImage(), settings.getMineImage(),
                        settings, callback);
                cells[y][x] = cell;
                addChild(cell);
            }
        }
    }

    /**
     * Обновляет ячейки поля в соответствии с состоянием, полученным с сервера.
     * Коды ячеек описаны в {@link MinesweeperStateDto}
     */
    public void update(MinesweeperStateDto state) {
        int[][] values = state.getCells();
        for (int y = 0; y < height && y < state.getHeight(); y++) {
            for (int x = 0; x < width && x < state.getWidth(); x++) {
                CellElement cell = cells[y][x];
                int value = values[y][x];

                if (value == MinesweeperStateDto.HIDDEN) {
                    cell.showHidden();
                } else if (value == MinesweeperStateDto.FLAGGED) {
                    cell.showFlagged();
                } else if (value == MinesweeperStateDto.WRONG_FLAG) {
                    cell.showWrongFlag();
                } else if (value == MinesweeperStateDto.MINE) {
                    cell.showMine();
                } else {
                    cell.showRevealed(value);
                }
            }
        }
    }

    private static double computeCellSize(int columns) {
        double size = (MAX_BOARD_SIZE - GAP * (columns + 1)) / columns;
        return Math.max(26.0D, Math.min(size, 58.0D));
    }

}
