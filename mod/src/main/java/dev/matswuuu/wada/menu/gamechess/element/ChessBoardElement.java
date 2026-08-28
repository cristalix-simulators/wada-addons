package dev.matswuuu.wada.menu.gamechess.element;

import dev.matswuuu.wada.menu.gamechess.data.GameChessSettings;
import dev.matswuuu.wada.menu.gamechess.data.Move;
import dev.matswuuu.wada.menu.gamechess.data.Pieces;
import dev.xdark.clientapi.resource.ResourceLocation;
import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.Image;
import gg.cristalix.enginex.element.Rectangle;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.event.input.MouseLeftClickEvent;
import gg.cristalix.enginex.math.V3;

import java.util.List;

public class ChessBoardElement extends Container {

    public static final double CELL_SIZE = 72;
    public static final double GAP = 2;
    public static final double BOARD_SIZE = 8 * CELL_SIZE + 9 * GAP;

    private static final float SELECTED_ALPHA = 0.55F;
    private static final float LAST_MOVE_ALPHA = 0.4F;
    private static final float CHECK_ALPHA = 0.65F;
    private static final float MOVE_DOT_ALPHA = 0.22F;
    private static final float CAPTURE_DOT_ALPHA = 0.35F;

    private final GameChessSettings settings;

    final SquareCell[] cells = new SquareCell[64];
    final Container piecesContainer;

    private ResourceLocation texture;
    private boolean flipped;

    public ChessBoardElement(SquareClickListener clickListener, GameChessSettings settings) {
        this.settings = settings;
        setSize(new V3(BOARD_SIZE, BOARD_SIZE));

        CarvedRectangle background = new CarvedRectangle()
                .setSize(new V3(BOARD_SIZE, BOARD_SIZE))
                .setColor(new Color(settings.getFrameColor()));
        background.setCarveCorners(true, true, true, true);
        addChild(background);

        for (int s = 0; s < 64; s++) {
            SquareCell cell = new SquareCell(s, clickListener, settings);
            cells[s] = cell;
            addChild(cell);
        }

        piecesContainer = new Container()
                .setSize(new V3(BOARD_SIZE, BOARD_SIZE));
        addChild(piecesContainer);
    }

    public void setViewFlipped(boolean flipped) {
        this.flipped = flipped;
        for (SquareCell cell : cells) {
            repositionCell(cell);
        }
    }

    private void repositionCell(SquareCell cell) {
        int dx = flipped ? 7 - (cell.square & 7) : cell.square & 7;
        int dy = flipped ? 7 - (cell.square >> 3) : cell.square >> 3;
        cell.setPos(new V3(GAP + dx * (CELL_SIZE + GAP), GAP + dy * (CELL_SIZE + GAP)));
    }

    public void setTexture(ResourceLocation texture) {
        this.texture = texture;
    }

    /**
     * Обновляет доску в соответствии с состоянием игры.
     */
    public void render(int[] board,
                       int selected,
                       Move lastMove,
                       int checkSquare,
                       List<Move> legalTargets) {
        refreshPieces(board);
        for (SquareCell cell : cells) {
            boolean isLastMove = lastMove != null && (cell.square == lastMove.getFrom() || cell.square == lastMove.getTo());
            boolean isSelected = cell.square == selected;
            boolean isCheck = cell.square == checkSquare;
            Move target = null;
            if (legalTargets != null) {
                for (Move move : legalTargets) {
                    if (move.getTo() == cell.square) {
                        target = move;
                        break;
                    }
                }
            }
            cell.refresh(isLastMove, isSelected && !isCheck, isCheck, target, board, settings);
        }
    }

    private void refreshPieces(int[] board) {
        piecesContainer.clearChildren();
        double inner = CELL_SIZE - 8;
        for (int s = 0; s < 64; s++) {
            int piece = board[s];
            if (piece == Pieces.EMPTY) continue;

            int dx = flipped ? 7 - (s & 7) : s & 7;
            int dy = flipped ? 7 - (s >> 3) : s >> 3;

            int type = Pieces.typeOf(piece);
            int color = Pieces.colorOf(piece);

            Image image = new Image();
            image.setPos(new V3(GAP + dx * (CELL_SIZE + GAP) + 5, GAP + dy * (CELL_SIZE + GAP) + 5));
            image.setSize(new V3(inner, inner));
            image.setMinUV(new V3((type - 1) / 6D, color / 2D, 0));
            image.setMaxUV(new V3(type / 6D, color / 2D + 0.5D, 0));
            if (texture != null) {
                image.setTexture(texture);
            }
            piecesContainer.addChild(image);
        }
    }

    @FunctionalInterface
    public interface SquareClickListener {

        void onSquareClick(int square);

    }

    static class SquareCell extends CarvedRectangle {

        final int square;
        final Rectangle selectedHighlight;
        final Rectangle lastMoveHighlight;
        final Rectangle checkHighlight;
        final CarvedRectangle moveDot;

        SquareCell(int square, SquareClickListener listener, GameChessSettings settings) {
            this.square = square;
            setSize(new V3(CELL_SIZE, CELL_SIZE));
            setColor(new Color(((square & 7) + (square >> 3)) % 2 == 0
                    ? settings.getDarkSquareColor() : settings.getLightSquareColor()));

            lastMoveHighlight = new Rectangle()
                    .setSize(new V3(CELL_SIZE, CELL_SIZE))
                    .setColor(new Color(settings.getLastMoveColor(), LAST_MOVE_ALPHA))
                    .setEnabled(false);
            selectedHighlight = new Rectangle()
                    .setSize(new V3(CELL_SIZE, CELL_SIZE))
                    .setColor(new Color(settings.getSelectedSquareColor(), SELECTED_ALPHA))
                    .setEnabled(false);
            checkHighlight = new Rectangle()
                    .setSize(new V3(CELL_SIZE, CELL_SIZE))
                    .setColor(new Color(settings.getCheckColor(), CHECK_ALPHA))
                    .setEnabled(false);

            double dotSize = 16D;
            moveDot = new CarvedRectangle(dotSize / 2D)
                    .setPos(new V3((CELL_SIZE - dotSize) / 2D, (CELL_SIZE - dotSize) / 2D))
                    .setSize(new V3(dotSize, dotSize))
                    .setEnabled(false);
            moveDot.setCarveCorners(true, true, true, true);

            addChild(lastMoveHighlight);
            addChild(selectedHighlight);
            addChild(checkHighlight);
            addChild(moveDot);

            setInteractive(true);
            registerEvent(MouseLeftClickEvent.class, event -> listener.onSquareClick(square));
        }

        void refresh(boolean lastMove, boolean selected, boolean check, Move target,
                     int[] board, GameChessSettings settings) {
            lastMoveHighlight.setEnabled(lastMove && !check);
            selectedHighlight.setEnabled(selected);
            checkHighlight.setEnabled(check);
            moveDot.setEnabled(target != null && !check);
            if (target != null && !check) {
                boolean captured = board[target.getTo()] != Pieces.EMPTY || target.isEnPassant();
                moveDot.setColor(new Color(captured
                        ? settings.getCaptureDotColor() : settings.getMoveDotColor(), CAPTURE_DOT_ALPHA));
            }
        }

    }

}
