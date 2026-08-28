package dev.matswuuu.wada.menu.game2048.logic;

import lombok.Getter;

import dev.matswuuu.wada.menu.game2048.data.GridDirection;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Getter
public class Game2048Engine {

    private static final Random RANDOM = new Random();

    private final int size;
    private final int winValue;

    private int[][] grid;
    private int score;
    private boolean won;
    private boolean gameOver;

    public Game2048Engine(int size, int winValue) {
        this.size = size;
        this.winValue = winValue;
        reset();
    }

    public void reset() {
        this.grid = new int[size][size];
        this.score = 0;
        this.won = false;
        this.gameOver = false;
        spawnRandomTile();
        spawnRandomTile();
    }

    /**
     * Делает ход в указанном направлении.
     *
     * @return true, если ход был совершен
     */
    public boolean move(GridDirection direction) {
        if (gameOver) {
            return false;
        }

        boolean moved = moveGrid(direction);
        if (!moved) {
            if (!canMove()) {
                gameOver = true;
            }
            return false;
        }

        spawnRandomTile();

        if (!won && hasValue(winValue)) {
            won = true;
        }

        if (!canMove()) {
            gameOver = true;
        }
        return true;
    }

    public int getMaxTileValue() {
        int max = 0;
        for (int[] row : grid) {
            for (int value : row) {
                max = Math.max(max, value);
            }
        }
        return max;
    }

    public void spawnRandomTile() {
        ArrayList<int[]> emptyCells = new ArrayList<>();
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                if (grid[y][x] == 0) {
                    emptyCells.add(new int[]{x, y});
                }
            }
        }

        if (emptyCells.isEmpty()) {
            return;
        }

        int[] cell = emptyCells.get(RANDOM.nextInt(emptyCells.size()));
        grid[cell[1]][cell[0]] = RANDOM.nextInt(10) == 0 ? 4 : 2;
    }

    private boolean moveGrid(GridDirection direction) {
        boolean moved = false;

        for (int i = 0; i < size; i++) {
            List<Integer> line = new ArrayList<>();
            for (int j = 0; j < size; j++) {
                int value = getValue(direction, i, j);
                if (value != 0) {
                    line.add(value);
                }
            }

            ArrayList<Integer> merged = new ArrayList<>(line.size());
            int gainedScore = 0;
            int index = 0;
            while (index < line.size()) {
                if (index + 1 < line.size() && line.get(index).equals(line.get(index + 1))) {
                    int newValue = line.get(index) * 2;
                    merged.add(newValue);
                    gainedScore += newValue;
                    index += 2;
                } else {
                    merged.add(line.get(index));
                    index += 1;
                }
            }

            while (merged.size() < size) {
                merged.add(0);
            }

            for (int j = 0; j < size; j++) {
                int oldValue = getValue(direction, i, j);
                int newValue = merged.get(j);
                if (oldValue != newValue) {
                    moved = true;
                }
                setValue(direction, i, j, newValue);
            }

            score += gainedScore;
        }

        return moved;
    }

    private int getValue(GridDirection direction, int i, int j) {
        switch (direction) {
            case UP:
                return grid[j][i];
            case DOWN:
                return grid[size - 1 - j][i];
            case LEFT:
                return grid[i][j];
            case RIGHT:
                return grid[i][size - 1 - j];
            default:
                throw new IllegalArgumentException("Unknown direction: " + direction);
        }
    }

    private void setValue(GridDirection direction, int i, int j, int value) {
        switch (direction) {
            case UP:
                grid[j][i] = value;
                break;
            case DOWN:
                grid[size - 1 - j][i] = value;
                break;
            case LEFT:
                grid[i][j] = value;
                break;
            case RIGHT:
                grid[i][size - 1 - j] = value;
                break;
            default:
                throw new IllegalArgumentException("Unknown direction: " + direction);
        }
    }

    private boolean hasValue(int target) {
        for (int[] row : grid) {
            for (int value : row) {
                if (value == target) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean canMove() {
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                int value = grid[y][x];
                if (value == 0) {
                    return true;
                }
                if (x + 1 < size && grid[y][x + 1] == value) {
                    return true;
                }
                if (y + 1 < size && grid[y + 1][x] == value) {
                    return true;
                }
            }
        }
        return false;
    }


}
