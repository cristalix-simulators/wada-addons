package dev.matswuuu.wada.menu.stacktower.element;

import dev.matswuuu.wada.menu.stacktower.data.StackTowerSettings;
import dev.matswuuu.wada.menu.stacktower.data.StackTowerStateDto;
import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.math.V3;
import lombok.AccessLevel;
import lombok.Getter;

import java.util.List;

/**
 * Поле стэка: сетка пустых клеток, поставленные ряды башни
 * и движущийся сегмент в текущем ряду
 */
@Getter
public class StackBoardElement extends Container {

    public static final double GAP = 5;
    public static final double MAX_BOARD_SIZE = 480;

    private final int width;
    private final int height;
    private final double cellSize;
    private final double boardHeight;

    @Getter(AccessLevel.NONE)
    private final Container blockLayer;

    public StackBoardElement(StackTowerSettings settings) {
        this.width = settings.getWidth();
        this.height = Math.max(8, Math.min(settings.getHeight(), 20));
        this.cellSize = computeCellSize();

        double boardWidth = width * cellSize + (width + 1) * GAP;
        this.boardHeight = height * cellSize + (height + 1) * GAP;
        setSize(new V3(boardWidth, boardHeight));

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                CarvedRectangle empty = new CarvedRectangle()
                        .setSize(new V3(cellSize, cellSize))
                        .setPos(new V3(cellX(x), cellY(y)))
                        .setColor(new Color(settings.getEmptyCellColor(), 0.35D));
                empty.setCarveCorners(true, true, true, true);
                addChild(empty);
            }
        }

        this.blockLayer = new Container()
                .setSize(new V3(boardWidth, boardHeight));
        addChild(blockLayer);
    }

    /**
     * Обновляет блоки башни и позицию движущегося сегмента
     */
    public void update(StackTowerStateDto state, StackTowerSettings settings) {
        blockLayer.clearChildren();

        List<int[]> rows = state.getRows();
        for (int rowIndex = 0; rowIndex < rows.size(); rowIndex++) {
            int[] blockRow = rows.get(rowIndex);
            addBlock(settings.getBlockColor(), blockRow[0], blockRow[1],
                    rows.size() - 1 - rowIndex);
        }

        if (!state.isGameOver()) {
            addBlock(settings.getActiveBlockColor(), state.getSegmentX(),
                    state.getSegmentLength(), height - 1 - state.getRow());
        }
    }

    /**
     * Ряды стэка рисуются снизу вверх: {x, длина} -> координаты клеток.
     * Блок рисуется одной плиткой на всю длину сегмента
     */
    private void addBlock(int color, int startX, int length, int rowFromBottom) {
        CarvedRectangle block = new CarvedRectangle()
                .setSize(new V3(length * cellSize + (length - 1) * GAP, cellSize))
                .setPos(new V3(cellX(startX), cellY(rowFromBottom)))
                .setColor(new Color(color));
        block.setCarveCorners(true, true, true, true);
        blockLayer.addChild(block);
    }

    private double cellX(int x) {
        return GAP + x * (cellSize + GAP);
    }

    private double cellY(int rowFromBottom) {
        return boardHeight - GAP - (rowFromBottom + 1) * cellSize - rowFromBottom * GAP;
    }

    private double computeCellSize() {
        double byHeight = (MAX_BOARD_SIZE - GAP * (height + 1)) / height;
        double byWidth = (MAX_BOARD_SIZE - GAP * (width + 1)) / width;
        return Math.max(14.0D, Math.min(Math.min(byHeight, byWidth), 48.0D));
    }

}
