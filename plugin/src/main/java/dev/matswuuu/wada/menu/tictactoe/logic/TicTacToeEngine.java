package dev.matswuuu.wada.menu.tictactoe.logic;

import dev.matswuuu.wada.menu.tictactoe.data.TicTacToeMark;
import dev.matswuuu.wada.menu.tictactoe.data.TicTacToeResult;
import lombok.Getter;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

@Getter
public class TicTacToeEngine {

    public static final int EMPTY = TicTacToeMark.EMPTY;
    public static final int PLAYER_MARK = TicTacToeMark.PLAYER;
    public static final int BOT_MARK = TicTacToeMark.BOT;

    private final int size;
    private final int winLength;

    /**
     * Максимум меток одного игрока на поле. 0 или меньше - режим отключен.
     * При превышении лимита самая старая метка игрока исчезает
     */
    private final int maxMarks;

    private int[][] grid;
    private int playerMoves;
    private int botMoves;
    private boolean gameOver;
    private TicTacToeResult result;

    /**
     * Метки игрока в порядке установки (от старых к новым)
     */
    private final ArrayDeque<int[]> playerMarkQueue;

    /**
     * Метки бота в порядке установки (от старых к новым)
     */
    private final ArrayDeque<int[]> botMarkQueue;

    public TicTacToeEngine(int size, int winLength, int maxMarks) {
        this.size = Math.max(3, size);
        this.winLength = Math.max(3, Math.min(winLength, this.size));
        this.maxMarks = Math.max(0, maxMarks);
        this.playerMarkQueue = new ArrayDeque<>();
        this.botMarkQueue = new ArrayDeque<>();
        reset();
    }

    public void reset() {
        this.grid = new int[size][size];
        this.playerMarkQueue.clear();
        this.botMarkQueue.clear();
        this.playerMoves = 0;
        this.botMoves = 0;
        this.gameOver = false;
        this.result = null;
    }

    /**
     * Ходит ли сейчас игрок (игрок всегда ходит первым)
     */
    public boolean isPlayerTurn() {
        return !gameOver && playerMoves == botMoves;
    }

    /**
     * Ставит X в указанную клетку
     *
     * @return true, если ход был совершен
     */
    public boolean placePlayerMark(int x, int y) {
        if (gameOver || !place(x, y, PLAYER_MARK)) {
            return false;
        }
        playerMoves++;
        afterMove(x, y, PLAYER_MARK);
        return true;
    }

    /**
     * Ставит O в указанную клетку
     *
     * @return true, если ход был совершен
     */
    public boolean placeBotMark(int x, int y) {
        if (gameOver || !place(x, y, BOT_MARK)) {
            return false;
        }
        botMoves++;
        afterMove(x, y, BOT_MARK);
        return true;
    }

    public List<int[]> getEmptyCells() {
        ArrayList<int[]> cells = new ArrayList<>();
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                if (grid[y][x] == EMPTY) {
                    cells.add(new int[]{x, y});
                }
            }
        }
        return cells;
    }

    private boolean place(int x, int y, int mark) {
        if (x < 0 || y < 0 || x >= size || y >= size || grid[y][x] != EMPTY) {
            return false;
        }

        ArrayDeque<int[]> ownQueue = mark == PLAYER_MARK ? playerMarkQueue : botMarkQueue;
        if (maxMarks > 0 && ownQueue.size() >= maxMarks) {
            // Бесконечный режим: снимаем самую старую метку игрока
            int[] oldest = ownQueue.pollFirst();
            grid[oldest[1]][oldest[0]] = EMPTY;
        }

        grid[y][x] = mark;
        ownQueue.addLast(new int[]{x, y});
        return true;
    }

    private void afterMove(int x, int y, int mark) {
        if (isWinAt(grid, x, y, mark, winLength)) {
            gameOver = true;
            result = mark == PLAYER_MARK ? TicTacToeResult.PLAYER_WIN : TicTacToeResult.BOT_WIN;
        } else if (maxMarks <= 0 && playerMoves + botMoves == size * size) {
            gameOver = true;
            result = TicTacToeResult.DRAW;
        }
    }

    /**
     * Проверяет, собрала ли метка {@code mark} победную линию через клетку ({@code x}, {@code y})
     */
    public static boolean isWinAt(int[][] grid, int x, int y, int mark, int winLength) {
        return checkDirection(grid, x, y, mark, winLength, 1, 0)
                || checkDirection(grid, x, y, mark, winLength, 0, 1)
                || checkDirection(grid, x, y, mark, winLength, 1, 1)
                || checkDirection(grid, x, y, mark, winLength, 1, -1);
    }

    private static boolean checkDirection(int[][] grid, int x, int y, int mark, int winLength, int dx, int dy) {
        int count = 1 + countMark(grid, x, y, dx, dy, mark) + countMark(grid, x, y, -dx, -dy, mark);
        return count >= winLength;
    }

    private static int countMark(int[][] grid, int x, int y, int dx, int dy, int mark) {
        int count = 0;
        int cx = x + dx;
        int cy = y + dy;
        while (cx >= 0 && cy >= 0 && cx < grid.length && cy < grid.length && grid[cy][cx] == mark) {
            count++;
            cx += dx;
            cy += dy;
        }
        return count;
    }


}
