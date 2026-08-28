package dev.matswuuu.wada.menu.minesweeper.logic;

import lombok.Getter;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Getter
public class MinesweeperEngine {

    private static final Random RANDOM = new Random();

    private final int width;
    private final int height;
    private final int minesCount;

    private boolean[][] mines;
    private boolean[][] revealed;
    private boolean[][] flagged;
    private int[][] adjacentMines;

    private boolean minesPlaced;
    private int openedCells;
    private int flagsUsed;

    private long startTimestamp;
    private long endTimestamp;
    private boolean won;
    private boolean gameOver;

    public MinesweeperEngine(int width, int height, int minesCount) {
        this.width = Math.max(1, width);
        this.height = Math.max(1, height);
        this.minesCount = Math.max(1, Math.min(minesCount, this.width * this.height - 1));
        reset();
    }

    public void reset() {
        this.mines = new boolean[height][width];
        this.revealed = new boolean[height][width];
        this.flagged = new boolean[height][width];
        this.adjacentMines = new int[height][width];
        this.minesPlaced = false;
        this.openedCells = 0;
        this.flagsUsed = 0;
        this.startTimestamp = 0L;
        this.endTimestamp = 0L;
        this.won = false;
        this.gameOver = false;
    }

    /**
     * Открывает ячейку.
     *
     * @return результат открытия
     */
    public RevealResult reveal(int x, int y) {
        if (gameOver || !inBounds(x, y) || flagged[y][x] || revealed[y][x]) {
            return RevealResult.NONE;
        }

        if (!minesPlaced) {
            placeMines(x, y);
            startTimestamp = System.currentTimeMillis();
        }

        if (mines[y][x]) {
            revealed[y][x] = true;
            endTimestamp = System.currentTimeMillis();
            gameOver = true;
            return RevealResult.LOST;
        }

        floodFill(x, y);

        if (openedCells == width * height - minesCount) {
            endTimestamp = System.currentTimeMillis();
            won = true;
            gameOver = true;
            return RevealResult.WON;
        }

        return RevealResult.CONTINUED;
    }

    /**
     * Ставит или снимает флажок.
     *
     * @return true, если состояние изменилось
     */
    public boolean toggleFlag(int x, int y) {
        if (gameOver || !inBounds(x, y) || revealed[y][x]) {
            return false;
        }

        boolean newValue = !flagged[y][x];
        if (newValue && flagsUsed >= minesCount) {
            return false;
        }

        flagged[y][x] = newValue;
        flagsUsed += newValue ? 1 : -1;
        return true;
    }

    /**
     * @return количество секунд с начала игры (после первого открытия)
     */
    public int getElapsedSeconds() {
        if (startTimestamp == 0L) {
            return 0;
        }
        long end = endTimestamp == 0L ? System.currentTimeMillis() : endTimestamp;
        return (int) ((end - startTimestamp) / 1000L);
    }

    private void placeMines(int safeX, int safeY) {
        ArrayList<int[]> candidates = new ArrayList<>();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (Math.abs(x - safeX) <= 1 && Math.abs(y - safeY) <= 1) {
                    continue;
                }
                candidates.add(new int[]{x, y});
            }
        }

        // Если мин больше, чем безопасных ячеек, разрешаем мины рядом с первым кликом
        if (candidates.size() < minesCount) {
            candidates.clear();
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    if (x != safeX || y != safeY) {
                        candidates.add(new int[]{x, y});
                    }
                }
            }
        }

        for (int i = candidates.size() - 1; i > 0; i--) {
            int j = RANDOM.nextInt(i + 1);
            int[] temp = candidates.get(i);
            candidates.set(i, candidates.get(j));
            candidates.set(j, temp);
        }

        for (int i = 0; i < minesCount && i < candidates.size(); i++) {
            int[] cell = candidates.get(i);
            mines[cell[1]][cell[0]] = true;
        }

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                adjacentMines[y][x] = countAdjacentMines(x, y);
            }
        }

        minesPlaced = true;
    }

    private int countAdjacentMines(int x, int y) {
        int count = 0;
        for (int[] offset : NEIGHBOR_OFFSETS) {
            int nx = x + offset[0];
            int ny = y + offset[1];
            if (inBounds(nx, ny) && mines[ny][nx]) {
                count++;
            }
        }
        return count;
    }

    private void floodFill(int startX, int startY) {
        ArrayList<int[]> stack = new ArrayList<>();
        stack.add(new int[]{startX, startY});

        while (!stack.isEmpty()) {
            int[] cell = stack.remove(stack.size() - 1);
            int x = cell[0];
            int y = cell[1];

            if (!inBounds(x, y) || revealed[y][x] || flagged[y][x] || mines[y][x]) {
                continue;
            }

            revealed[y][x] = true;
            openedCells++;

            if (adjacentMines[y][x] != 0) {
                continue;
            }

            for (int[] offset : NEIGHBOR_OFFSETS) {
                int nx = x + offset[0];
                int ny = y + offset[1];
                if (inBounds(nx, ny) && !revealed[ny][nx]) {
                    stack.add(new int[]{nx, ny});
                }
            }
        }
    }

    private boolean inBounds(int x, int y) {
        return x >= 0 && x < width && y >= 0 && y < height;
    }

    private static final int[][] NEIGHBOR_OFFSETS = {
            {-1, -1}, {0, -1}, {1, -1},
            {-1, 0}, {1, 0},
            {-1, 1}, {0, 1}, {1, 1}
    };

    public enum RevealResult {
        NONE,
        CONTINUED,
        WON,
        LOST
    }

}
