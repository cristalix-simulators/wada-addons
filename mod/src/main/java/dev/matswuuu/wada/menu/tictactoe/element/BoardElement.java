package dev.matswuuu.wada.menu.tictactoe.element;

import dev.matswuuu.wada.menu.tictactoe.data.TicTacToeSettings;
import gg.cristalix.enginex.element.layout.LayoutPriority;
import gg.cristalix.enginex.element.layout.type.GridLayout;
import lombok.Getter;

@Getter
public class BoardElement extends GridLayout {

    public static final double GAP = 8;
    public static final double MAX_CELL_SIZE = 84;
    public static final double MIN_CELL_SIZE = 44;
    public static final double MAX_BOARD_SIZE = 400;

    private final int gridSize;
    private final double cellSize;

    private final CellElement[][] cells;

    public BoardElement(TicTacToeSettings settings) {
        super(LayoutPriority.VERTICAL);
        this.gridSize = settings.getGridSize();
        this.cellSize = calculateCellSize(gridSize);

        setColumns(gridSize)
                .setRows(gridSize)
                .setSpacing(GAP)
                .setInset(GAP);

        this.cells = new CellElement[gridSize][gridSize];
        for (int y = 0; y < gridSize; y++) {
            for (int x = 0; x < gridSize; x++) {
                CellElement cell = new CellElement(x, y, cellSize, calculateMarkScale(cellSize), settings);
                cells[y][x] = cell;
                addChild(cell);
            }
        }
    }

    /**
     * Обновляет метки на поле в соответствии с состоянием игры
     */
    public void update(int[][] grid) {
        for (int y = 0; y < grid.length; y++) {
            for (int x = 0; x < grid.length; x++) {
                cells[y][x].setMark(grid[y][x]);
            }
        }
    }

    /**
     * Аналитический размер поля: клетки, промежутки и внешний отступ
     */
    public double getBoardSize() {
        return gridSize * cellSize + (gridSize + 1) * GAP;
    }

    private static double calculateCellSize(int gridSize) {
        double size = (MAX_BOARD_SIZE - GAP * (gridSize + 1)) / gridSize;
        return Math.max(MIN_CELL_SIZE, Math.min(size, MAX_CELL_SIZE));
    }

    private static double calculateMarkScale(double cellSize) {
        return Math.max(1.0D, cellSize / 42D);
    }

}
