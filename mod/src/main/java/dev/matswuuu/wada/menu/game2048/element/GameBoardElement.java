package dev.matswuuu.wada.menu.game2048.element;

import dev.matswuuu.wada.menu.game2048.data.Game2048Settings;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.layout.LayoutPriority;
import gg.cristalix.enginex.element.layout.type.GridLayout;
import gg.cristalix.enginex.math.V3;
import lombok.AccessLevel;
import lombok.Getter;

@Getter
public class GameBoardElement extends Container {

    public static final double CELL_SIZE = 90;
    public static final double GAP = 10;

    private final int gridSize;
    @Getter(AccessLevel.NONE)
    private final Game2048Settings settings;

    @Getter(AccessLevel.NONE)
    private final GridLayout tileGrid;

    public GameBoardElement(Game2048Settings settings) {
        this.gridSize = settings.getGridSize();
        this.settings = settings;

        double boardSize = gridSize * CELL_SIZE + (gridSize + 1) * GAP;
        setSize(new V3(boardSize, boardSize));

        // Слой пустых клеток
        GridLayout backgroundGrid = createTileGrid();
        for (int y = 0; y < gridSize; y++) {
            for (int x = 0; x < gridSize; x++) {
                backgroundGrid.addChild(new TileElement(0, CELL_SIZE, settings));
            }
        }

        tileGrid = createTileGrid();
        addChild(backgroundGrid, tileGrid);
    }

    /**
     * Обновляет плитки на поле в соответствии с состоянием игры.
     */
    public void update(int[][] grid) {
        tileGrid.clearChildren();
        for (int y = 0; y < grid.length; y++) {
            for (int x = 0; x < grid.length; x++) {
                int value = grid[y][x];
                AbstractElement<?> cell = value == 0
                        ? new Container().setSize(new V3(CELL_SIZE, CELL_SIZE))
                        : new TileElement(value, CELL_SIZE, settings);
                tileGrid.addChild(cell);
            }
        }
    }

    private GridLayout createTileGrid() {
        return new GridLayout(LayoutPriority.VERTICAL)
                .setColumns(gridSize)
                .setRows(gridSize)
                .setSpacing(GAP)
                .setInset(GAP);
    }

}
