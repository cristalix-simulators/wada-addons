package dev.matswuuu.wada.menu.checkers.element;

import dev.matswuuu.wada.menu.checkers.data.CheckersSettings;
import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.Rectangle;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.event.input.MouseLeftClickEvent;
import gg.cristalix.enginex.math.V3;
import lombok.AccessLevel;
import lombok.Getter;

import java.util.List;

@Getter
public class BoardElement extends Container {

    /**
     * Размер поля в клетках (часть протокола)
     */
    public static final int GRID_SIZE = 8;

    public static final double CELL_SIZE = 50;
    public static final double GAP = 4;
    public static final double BOARD_SIZE = CELL_SIZE * GRID_SIZE + GAP * (GRID_SIZE + 1);

    private static final float SELECTED_ALPHA = 0.5F;
    private static final float DESTINATION_ALPHA = 0.85F;

    private final CheckersSettings settings;

    final ClickHandler clickHandler;

    @Getter(AccessLevel.NONE)
    final Container highlightLayer;
    @Getter(AccessLevel.NONE)
    final Container pieceLayer;

    public interface ClickHandler {

        void onCellClick(int x, int y);

    }

    public BoardElement(ClickHandler clickHandler, CheckersSettings settings) {
        this.clickHandler = clickHandler;
        this.settings = settings;

        setSize(new V3(BOARD_SIZE, BOARD_SIZE));

        for (int y = 0; y < GRID_SIZE; y++) {
            for (int x = 0; x < GRID_SIZE; x++) {
                CarvedRectangle square = new SquareElement((x + y) % 2 == 1, settings)
                        .setSize(new V3(CELL_SIZE, CELL_SIZE))
                        .setPos(new V3(cellX(x), cellY(y)));
                square.setInteractive(true);

                int cellX = x;
                int cellY = y;
                square.registerEvent(MouseLeftClickEvent.class,
                        event -> clickHandler.onCellClick(cellX, cellY));
                addChild(square);
            }
        }

        highlightLayer = new Container()
                .setSize(new V3(BOARD_SIZE, BOARD_SIZE));
        pieceLayer = new Container()
                .setSize(new V3(BOARD_SIZE, BOARD_SIZE));
        addChild(highlightLayer, pieceLayer);
    }

    /**
     * Обновляет шашки на поле в соответствии с состоянием игры
     */
    public void update(int[][] grid) {
        pieceLayer.clearChildren();
        for (int y = 0; y < GRID_SIZE; y++) {
            for (int x = 0; x < GRID_SIZE; x++) {
                int piece = grid[y][x];
                if (piece == 0) {
                    continue;
                }
                double pieceSize = CELL_SIZE - 12;
                pieceLayer.addChild(new PieceElement(piece,
                        cellX(x) + 6, cellY(y) + 6, pieceSize, settings));
            }
        }
    }

    public void clearHighlights() {
        highlightLayer.clearChildren();
    }

    public void showSelected(int x, int y) {
        highlightLayer.addChild(new Rectangle()
                .setSize(new V3(CELL_SIZE, CELL_SIZE))
                .setPos(new V3(cellX(x), cellY(y)))
                .setColor(new Color(settings.getSelectedSquareColor(), SELECTED_ALPHA)));
    }

    public void showDestinations(List<int[]> destinations) {
        int dotSize = 16;
        double offset = (CELL_SIZE - dotSize) / 2D;
        for (int[] destination : destinations) {
            highlightLayer.addChild(new CarvedRectangle()
                    .setSize(new V3(dotSize, dotSize))
                    .setPos(new V3(cellX(destination[0]) + offset, cellY(destination[1]) + offset))
                    .setCarveCorners(true, true, true, true)
                    .setCarveSize(dotSize / 2D)
                    .setOutline(0)
                    .setColor(new Color(settings.getDestinationSquareColor(), DESTINATION_ALPHA)));
        }
    }

    private static double cellX(int x) {
        return GAP + x * (CELL_SIZE + GAP);
    }

    private static double cellY(int y) {
        return GAP + y * (CELL_SIZE + GAP);
    }

}
