package dev.matswuuu.wada.menu.checkers.logic;

import dev.matswuuu.wada.menu.checkers.data.CheckersPiece;
import dev.matswuuu.wada.menu.checkers.data.CheckersResult;
import lombok.AccessLevel;
import lombok.Getter;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Движок русских шашек: обязательные взятия, дамки ("леталки"),
 * превращение в середине боя и продолжение боя уже дамкой.
 */
@Getter
public class CheckersEngine {

    public static final int SIZE = 8;

    private static final int EMPTY = CheckersPiece.EMPTY;
    private static final int WHITE_MAN = CheckersPiece.WHITE_MAN;
    private static final int WHITE_KING = CheckersPiece.WHITE_KING;
    private static final int BLACK_MAN = CheckersPiece.BLACK_MAN;
    private static final int BLACK_KING = CheckersPiece.BLACK_KING;

    /**
     * Количество полуходов королями без взятий и ходов простых шашек до ничьей
     */
    private static final int IDLE_PLIES_FOR_DRAW = 30;

    private static final int WIN_SCORE = 100_000;
    private static final int INF_SCORE = 1_000_000;

    private int[][] grid;
    private boolean whitesTurn;
    private boolean gameOver;

    @Getter(AccessLevel.NONE)
    private CheckersResult result;

    /**
     * Шашка в середине серии взятий (-1, если серии нет)
     */
    @Getter(AccessLevel.NONE)
    private int chainX = -1;
    @Getter(AccessLevel.NONE)
    private int chainY = -1;

    /**
     * Побитые шашки текущего хода. Снимаются с доски только после его завершения
     */
    @Getter(AccessLevel.NONE)
    final Set<Integer> capturedSquares = new HashSet<>();

    private int idlePlies;

    public CheckersEngine() {
        reset();
    }

    public void reset() {
        this.grid = new int[SIZE][SIZE];
        this.whitesTurn = true;
        this.gameOver = false;
        this.result = null;
        this.chainX = -1;
        this.chainY = -1;
        this.capturedSquares.clear();
        this.idlePlies = 0;

        for (int y = 0; y < 3; y++) {
            for (int x = 0; x < SIZE; x++) {
                if (isDarkSquare(x, y)) {
                    grid[y][x] = BLACK_MAN;
                }
            }
        }
        for (int y = 5; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                if (isDarkSquare(x, y)) {
                    grid[y][x] = WHITE_MAN;
                }
            }
        }
    }

    public static boolean isDarkSquare(int x, int y) {
        return (x + y) % 2 == 1;
    }

    public static boolean belongsTo(int piece, boolean white) {
        return white ? piece > 0 : piece < 0;
    }

    public int getPiece(int x, int y) {
        return grid[y][x];
    }

    public CheckersResult getResult() {
        return result;
    }

    public boolean isMidChain() {
        return chainX >= 0;
    }

    /**
     * Колонка шашки в середине серии взятий (-1, если серии нет)
     */
    public int getChainX() {
        return chainX;
    }

    /**
     * Строка шашки в середине серии взятий (-1, если серии нет)
     */
    public int getChainY() {
        return chainY;
    }

    public boolean isDraw() {
        return result == CheckersResult.DRAW;
    }

    /**
     * @return true, если шашка игрока (белые) на указанной клетке
     */
    public boolean isPlayersTurn() {
        return whitesTurn;
    }

    /**
     * Шашки, которыми можно ходить в текущей позиции
     */
    public List<int[]> getMovablePieces() {
        ArrayList<int[]> pieces = new ArrayList<>();
        if (gameOver) {
            return pieces;
        }
        if (isMidChain()) {
            pieces.add(new int[]{chainX, chainY});
            return pieces;
        }
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                if (!belongsTo(grid[y][x], whitesTurn)) {
                    continue;
                }
                if (!getDestinations(x, y).isEmpty()) {
                    pieces.add(new int[]{x, y});
                }
            }
        }
        return pieces;
    }

    /**
     * Клетки, куда можно походить шашкой (или продолжить бой серией)
     */
    public List<int[]> getDestinations(int x, int y) {
        ArrayList<int[]> destinations = new ArrayList<>();
        if (gameOver) {
            return destinations;
        }

        if (isMidChain()) {
            if (x != chainX || y != chainY) {
                return destinations;
            }
            addCaptureDestinations(destinations, x, y);
            return destinations;
        }

        int piece = grid[y][x];
        if (!belongsTo(piece, whitesTurn)) {
            return destinations;
        }

        if (hasAnyCapture()) {
            addCaptureDestinations(destinations, x, y);
        } else {
            addSimpleDestinations(destinations, x, y, piece);
        }
        return destinations;
    }

    /**
     * Совершает один прыжок (полуход). Для серий взятий вызывается повторно,
     * пока {@link #isMidChain()} не станет false
     *
     * @return true, если прыжок был совершен
     */
    public boolean applyHop(int fromX, int fromY, int toX, int toY) {
        if (gameOver) {
            return false;
        }

        boolean valid = false;
        for (int[] destination : getDestinations(fromX, fromY)) {
            if (destination[0] == toX && destination[1] == toY) {
                valid = true;
                break;
            }
        }
        if (!valid) {
            return false;
        }

        int piece = grid[fromY][fromX];
        int dx = Integer.signum(toX - fromX);
        int dy = Integer.signum(toY - fromY);
        boolean wasCapture = isCaptureHop(fromX, fromY, toX, toY);

        if (wasCapture) {
            int jumped = findJumpedSquare(fromX, fromY, dx, dy);
            if (jumped < 0) {
                return false;
            }
            int victim = grid[jumped >> 3][jumped & 7];
            if (belongsTo(victim, whitesTurn)) {
                return false;
            }
            capturedSquares.add(jumped);
        }

        grid[toY][toX] = piece;
        grid[fromY][fromX] = EMPTY;

        // Превращение в дамку происходит сразу, даже в середине серии взятий,
        // после чего бой продолжается уже дамкой
        boolean promoted = piece == WHITE_MAN && toY == 0 || piece == BLACK_MAN && toY == SIZE - 1;
        if (promoted) {
            grid[toY][toX] = piece > 0 ? WHITE_KING : BLACK_KING;
        }

        if (wasCapture && hasCapturesFrom(toX, toY)) {
            chainX = toX;
            chainY = toY;
            return true;
        }

        finishMove(wasCapture, promoted || Math.abs(piece) == 1);
        return true;
    }

    private void finishMove(boolean wasCapture, boolean manMovedOrPromoted) {
        for (Integer key : capturedSquares) {
            grid[key >> 3][key & 7] = EMPTY;
        }
        capturedSquares.clear();
        chainX = -1;
        chainY = -1;

        if (wasCapture || manMovedOrPromoted) {
            idlePlies = 0;
        } else {
            idlePlies++;
        }

        whitesTurn = !whitesTurn;

        if (idlePlies >= IDLE_PLIES_FOR_DRAW) {
            gameOver = true;
            result = CheckersResult.DRAW;
            return;
        }

        if (getMovablePieces().isEmpty()) {
            gameOver = true;
            result = whitesTurn ? CheckersResult.BLACK_WIN : CheckersResult.WHITE_WIN;
        }
    }

    /**
     * Количество шашек указанного цвета, взятых противником
     */
    public int getCapturedCount(boolean white) {
        int remaining = 0;
        for (int[] row : grid) {
            for (int piece : row) {
                if (belongsTo(piece, white)) {
                    remaining++;
                }
            }
        }
        return 12 - remaining;
    }

    /**
     * Хоп является взятием, если между началом и концом стоит небитая шашка
     * (для простых шашек это эквивалентно прыжку через одну клетку)
     */
    private boolean isCaptureHop(int fromX, int fromY, int toX, int toY) {
        if (Math.abs(toX - fromX) <= 1) {
            return false;
        }
        int dx = Integer.signum(toX - fromX);
        int dy = Integer.signum(toY - fromY);
        int x = fromX + dx;
        int y = fromY + dy;
        while (x != toX || y != toY) {
            int squareKey = key(x, y);
            if (grid[y][x] != EMPTY && !capturedSquares.contains(squareKey)) {
                return true;
            }
            x += dx;
            y += dy;
        }
        return false;
    }

    private int findJumpedSquare(int fromX, int fromY, int dx, int dy) {
        int x = fromX + dx;
        int y = fromY + dy;
        while (inBounds(x, y)) {
            // Побитые ранее шашки блокируют проход, перепрыгнуть их второй раз нельзя
            if (capturedSquares.contains(key(x, y))) {
                return -1;
            }
            if (grid[y][x] != EMPTY) {
                return key(x, y);
            }
            x += dx;
            y += dy;
        }
        return -1;
    }

    private void addSimpleDestinations(List<int[]> destinations, int x, int y, int piece) {
        if (piece == WHITE_MAN || piece == BLACK_MAN) {
            int dy = piece == WHITE_MAN ? -1 : 1;
            for (int dx : new int[]{-1, 1}) {
                int nx = x + dx;
                int ny = y + dy;
                if (inBounds(nx, ny) && grid[ny][nx] == EMPTY) {
                    destinations.add(new int[]{nx, ny});
                }
            }
            return;
        }

        for (int[] dir : DIAGONALS) {
            int nx = x + dir[0];
            int ny = y + dir[1];
            while (inBounds(nx, ny) && grid[ny][nx] == EMPTY) {
                destinations.add(new int[]{nx, ny});
                nx += dir[0];
                ny += dir[1];
            }
        }
    }

    private void addCaptureDestinations(List<int[]> destinations, int x, int y) {
        int piece = grid[y][x];

        if (Math.abs(piece) == 1) {
            for (int[] dir : DIAGONALS) {
                int mx = x + dir[0];
                int my = y + dir[1];
                int tx = x + dir[0] * 2;
                int ty = y + dir[1] * 2;
                if (!inBounds(tx, ty)) {
                    continue;
                }
                int middle = key(mx, my);
                if (capturedSquares.contains(middle)) {
                    continue;
                }
                int victim = grid[my][mx];
                if (victim == EMPTY || belongsTo(victim, whitesTurn) || grid[ty][tx] != EMPTY) {
                    continue;
                }
                destinations.add(new int[]{tx, ty});
            }
            return;
        }

        for (int[] dir : DIAGONALS) {
            int nx = x + dir[0];
            int ny = y + dir[1];
            boolean victimFound = false;
            while (inBounds(nx, ny)) {
                int squareKey = key(nx, ny);
                if (capturedSquares.contains(squareKey)) {
                    break;
                }
                int cell = grid[ny][nx];
                if (cell == EMPTY) {
                    if (victimFound) {
                        destinations.add(new int[]{nx, ny});
                    }
                } else if (!victimFound && !belongsTo(cell, whitesTurn)) {
                    victimFound = true;
                } else {
                    break;
                }
                nx += dir[0];
                ny += dir[1];
            }
        }
    }

    private boolean hasAnyCapture() {
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                if (belongsTo(grid[y][x], whitesTurn) && hasCapturesFrom(x, y)) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean hasCapturesFrom(int x, int y) {
        ArrayList<int[]> probe = new ArrayList<>();
        addCaptureDestinations(probe, x, y);
        return !probe.isEmpty();
    }

    /**
     * Ищет лучшую серию ходов для стороны, чей сейчас ход (минимакс с альфа-бета отсечением)
     *
     * @param depth глубина просчета (1-5)
     * @return очередь прыжков [{fromX, fromY, toX, toY}, ...]
     */
    public List<int[]> findBestChain(int depth) {
        List<List<int[]>> chains = enumerateChains(this);
        if (chains.isEmpty()) {
            return new ArrayList<>();
        }

        int safeDepth = Math.max(1, Math.min(5, depth));
        int bestScore = -INF_SCORE;
        List<int[]> bestChain = chains.get(0);

        for (List<int[]> chain : chains) {
            CheckersEngine child = copy();
            for (int[] hop : chain) {
                child.applyHop(hop[0], hop[1], hop[2], hop[3]);
            }
            int score = negamax(child, safeDepth - 1, -INF_SCORE, INF_SCORE);
            if (score > bestScore) {
                bestScore = score;
                bestChain = chain;
            } else if (score == bestScore && ThreadLocalRandom.current().nextBoolean()) {
                bestChain = chain;
            }
        }
        return bestChain;
    }

    private int negamax(CheckersEngine state, int depth, int alpha, int beta) {
        if (state.gameOver) {
            if (state.result == CheckersResult.DRAW) {
                return 0;
            }
            int sign = state.result == CheckersResult.WHITE_WIN ? 1 : -1;
            return sign * (WIN_SCORE + depth);
        }
        if (depth <= 0) {
            return state.evaluate();
        }

        int best = -INF_SCORE;
        int currentAlpha = alpha;
        for (List<int[]> chain : enumerateChains(state)) {
            CheckersEngine child = state.copy();
            for (int[] hop : chain) {
                child.applyHop(hop[0], hop[1], hop[2], hop[3]);
            }
            int score = -negamax(child, depth - 1, -beta, -currentAlpha);
            if (score > best) {
                best = score;
            }
            if (best > currentAlpha) {
                currentAlpha = best;
            }
            if (currentAlpha >= beta) {
                break;
            }
        }
        return best;
    }

    /**
     * Оценка позиции с точки зрения стороны, чей сейчас ход
     */
    private int evaluate() {
        int score = 0;
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                int piece = grid[y][x];
                if (piece == WHITE_MAN) {
                    score += 100 + (SIZE - 1 - y) * 4;
                } else if (piece == BLACK_MAN) {
                    score -= 100 + y * 4;
                } else if (piece == WHITE_KING) {
                    score += 300;
                } else if (piece == BLACK_KING) {
                    score -= 300;
                }
            }
        }
        return whitesTurn ? score : -score;
    }

    private static List<List<int[]>> enumerateChains(CheckersEngine state) {
        ArrayList<List<int[]>> chains = new ArrayList<>();
        for (int[] piece : state.getMovablePieces()) {
            int fromX = piece[0];
            int fromY = piece[1];
            for (int[] destination : state.getDestinations(fromX, fromY)) {
                CheckersEngine child = state.copy();
                child.applyHop(fromX, fromY, destination[0], destination[1]);
                ArrayList<int[]> head = new ArrayList<>();
                head.add(new int[]{fromX, fromY, destination[0], destination[1]});
                if (child.isMidChain()) {
                    for (List<int[]> tail : enumerateChains(child)) {
                        ArrayList<int[]> full = new ArrayList<>(head);
                        full.addAll(tail);
                        chains.add(full);
                    }
                } else {
                    chains.add(head);
                }
            }
        }
        return chains;
    }

    private CheckersEngine copy() {
        CheckersEngine copy = new CheckersEngine();
        copy.grid = new int[SIZE][SIZE];
        for (int y = 0; y < SIZE; y++) {
            System.arraycopy(grid[y], 0, copy.grid[y], 0, SIZE);
        }
        copy.whitesTurn = whitesTurn;
        copy.gameOver = gameOver;
        copy.result = result;
        copy.chainX = chainX;
        copy.chainY = chainY;
        copy.capturedSquares.addAll(capturedSquares);
        copy.idlePlies = idlePlies;
        return copy;
    }

    private static boolean inBounds(int x, int y) {
        return x >= 0 && x < SIZE && y >= 0 && y < SIZE;
    }

    private static int key(int x, int y) {
        return (y << 3) | x;
    }

    private static final int[][] DIAGONALS = {{-1, -1}, {1, -1}, {-1, 1}, {1, 1}};

}
