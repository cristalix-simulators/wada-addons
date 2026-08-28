package dev.matswuuu.wada.menu.tictactoe.logic;

import dev.matswuuu.wada.menu.tictactoe.data.TicTacToeDifficulty;
import dev.matswuuu.wada.menu.tictactoe.data.TicTacToeMark;
import lombok.experimental.UtilityClass;

import java.util.List;
import java.util.Random;

@UtilityClass
public class TicTacToeBot {

    private final Random RANDOM = new Random();

    /**
     * Максимальная глубина просчета для полей больше 3x3
     */
    private final int MAX_SEARCH_DEPTH = 4;

    /**
     * Глубина просчета на 3x3 в бесконечном режиме -
     * партия не заканчивается заполнением поля, поэтому фиксируем глубину
     */
    private final int ENDLESS_DEPTH_3X3 = 8;

    private final int WIN_SCORE = 1_000_000;

    /**
     * Подбирает ход бота в зависимости от сложности
     */
    public int[] findMove(TicTacToeEngine engine, TicTacToeDifficulty difficulty) {
        List<int[]> emptyCells = engine.getEmptyCells();
        if (emptyCells.isEmpty()) {
            return null;
        }

        switch (difficulty) {
            case EASY: {
                return emptyCells.get(RANDOM.nextInt(emptyCells.size()));
            }
            case MEDIUM: {
                // Выигрываем сами или блокируем выигрышный ход игрока, иначе играем случайно
                int[] immediateMove = findMarkMove(engine, TicTacToeMark.BOT);
                if (immediateMove != null) {
                    return immediateMove;
                }
                int[] blockingMove = findMarkMove(engine, TicTacToeMark.PLAYER);
                if (blockingMove != null) {
                    return blockingMove;
                }
                return emptyCells.get(RANDOM.nextInt(emptyCells.size()));
            }
            case HARD:
            default: {
                return bestMove(engine, emptyCells);
            }
        }
    }

    /**
     * Ищет клетку, в которой метка {@code mark} сразу выигрывает партию
     */
    private int[] findMarkMove(TicTacToeEngine engine, int mark) {
        int winLength = engine.getWinLength();
        int maxMarks = engine.getMaxMarks();
        SearchState state = createSearchState(engine);
        for (int[] cell : engine.getEmptyCells()) {
            Undo undo = applyMove(state, cell[0], cell[1], mark, maxMarks);
            boolean won = TicTacToeEngine.isWinAt(state.grid, cell[0], cell[1], mark, winLength);
            undoMove(state, cell[0], cell[1], undo);
            if (won) {
                return cell;
            }
        }
        return null;
    }

    /**
     * Лучший ход: минимакс с альфа-бета отсечением.
     * Для полей больше 3x3 просчет ограничен по глубине и использует эвристическую оценку позиции
     */
    private int[] bestMove(TicTacToeEngine engine, List<int[]> emptyCells) {
        int size = engine.getSize();
        int winLength = engine.getWinLength();
        int maxMarks = engine.getMaxMarks();
        boolean endless = maxMarks > 0;
        int depthLimit = endless
                ? (size == 3 ? ENDLESS_DEPTH_3X3 : MAX_SEARCH_DEPTH)
                : (size == 3 ? emptyCells.size() : Math.min(emptyCells.size(), MAX_SEARCH_DEPTH));

        SearchState state = createSearchState(engine);

        int[] bestMove = emptyCells.get(0);
        int bestScore = Integer.MIN_VALUE;

        for (int[] cell : emptyCells) {
            int score;
            Undo undo = applyMove(state, cell[0], cell[1], TicTacToeMark.BOT, maxMarks);
            if (TicTacToeEngine.isWinAt(state.grid, cell[0], cell[1], TicTacToeMark.BOT, winLength)) {
                score = WIN_SCORE;
            } else {
                score = alphabeta(state, depthLimit - 1, 1, Integer.MIN_VALUE, Integer.MAX_VALUE,
                        false, winLength, maxMarks);
            }
            undoMove(state, cell[0], cell[1], undo);

            if (score > bestScore) {
                bestScore = score;
                bestMove = cell;
            }
        }

        return bestMove;
    }

    /**
     * Совершает ход в состоянии поиска с учетом удаления старых меток
     *
     * @return информация для отмены хода
     */
    private Undo applyMove(SearchState state, int x, int y, int mark, int maxMarks) {
        Undo undo = new Undo();

        if (maxMarks > 0) {
            int ownCount = 0;
            int oldestX = -1;
            int oldestY = -1;
            int oldestOrder = Integer.MAX_VALUE;
            for (int cy = 0; cy < state.grid.length; cy++) {
                for (int cx = 0; cx < state.grid.length; cx++) {
                    if (state.grid[cy][cx] != mark) {
                        continue;
                    }
                    ownCount++;
                    if (state.order[cy][cx] < oldestOrder) {
                        oldestOrder = state.order[cy][cx];
                        oldestX = cx;
                        oldestY = cy;
                    }
                }
            }

            // Лимит достигнут - снимаем самую старую метку
            if (ownCount >= maxMarks && oldestX >= 0) {
                undo.evictedMark = mark;
                undo.evictedX = oldestX;
                undo.evictedY = oldestY;
                undo.evictedOrder = oldestOrder;
                state.grid[oldestY][oldestX] = TicTacToeEngine.EMPTY;
                state.order[oldestY][oldestX] = 0;
            }
        }

        state.grid[y][x] = mark;
        state.order[y][x] = state.nextSequence++;
        return undo;
    }

    private void undoMove(SearchState state, int x, int y, Undo undo) {
        state.grid[y][x] = TicTacToeEngine.EMPTY;
        state.order[y][x] = 0;
        state.nextSequence--;

        if (undo.evictedMark != 0) {
            state.grid[undo.evictedY][undo.evictedX] = undo.evictedMark;
            state.order[undo.evictedY][undo.evictedX] = undo.evictedOrder;
        }
    }

    private int alphabeta(SearchState state, int depth, int ply, int alpha, int beta,
                          boolean botTurn, int winLength, int maxMarks) {
        int mark = botTurn ? TicTacToeMark.BOT : TicTacToeMark.PLAYER;

        boolean hasEmptyCell = false;
        int best = botTurn ? Integer.MIN_VALUE : Integer.MAX_VALUE;

        for (int y = 0; y < state.grid.length; y++) {
            for (int x = 0; x < state.grid.length; x++) {
                if (state.grid[y][x] != TicTacToeEngine.EMPTY) {
                    continue;
                }
                hasEmptyCell = true;

                Undo undo = applyMove(state, x, y, mark, maxMarks);
                int score;
                if (TicTacToeEngine.isWinAt(state.grid, x, y, mark, winLength)) {
                    // Быстрая победа ценится выше
                    score = botTurn ? WIN_SCORE - ply : -WIN_SCORE + ply;
                } else if (depth <= 1) {
                    score = evaluate(state.grid, winLength);
                } else {
                    score = alphabeta(state, depth - 1, ply + 1, alpha, beta, !botTurn,
                            winLength, maxMarks);
                }
                undoMove(state, x, y, undo);

                if (botTurn) {
                    best = Math.max(best, score);
                    alpha = Math.max(alpha, score);
                } else {
                    best = Math.min(best, score);
                    beta = Math.min(beta, score);
                }

                // Альфа-бета отсечение
                if (beta <= alpha) {
                    return best;
                }
            }
        }

        // В обычном режиме полное поле - ничья.
        // В бесконечном режиме пустые клетки всегда есть
        if (!hasEmptyCell) {
            return 0;
        }
        return best;
    }

    /**
     * Эвристическая оценка позиции. Положительное значение - преимущество бота,
     * отрицательное - игрока
     */
    private int evaluate(int[][] grid, int winLength) {
        int score = 0;
        int size = grid.length;

        // Горизонтали и вертикали
        for (int i = 0; i < size; i++) {
            for (int j = 0; j + winLength <= size; j++) {
                score += evaluateWindow(grid, j, i, 1, 0, winLength);
                score += evaluateWindow(grid, i, j, 0, 1, winLength);
            }
        }

        // Диагонали
        for (int j = 0; j + winLength <= size; j++) {
            for (int i = 0; i + winLength <= size; i++) {
                score += evaluateWindow(grid, i, j, 1, 1, winLength);
                score += evaluateWindow(grid, i + winLength - 1, j, -1, 1, winLength);
            }
        }

        return score;
    }

    private int evaluateWindow(int[][] grid, int startX, int startY, int dx, int dy, int winLength) {
        int botCount = 0;
        int playerCount = 0;
        for (int k = 0; k < winLength; k++) {
            int value = grid[startY + k * dy][startX + k * dx];
            if (value == TicTacToeMark.BOT) {
                botCount++;
            } else if (value == TicTacToeMark.PLAYER) {
                playerCount++;
            }
        }

        if (botCount > 0 && playerCount > 0) {
            return 0;
        }
        if (botCount > 0) {
            return (int) Math.pow(10, botCount - 1);
        }
        if (playerCount > 0) {
            return -(int) Math.pow(10, playerCount - 1);
        }
        return 0;
    }

    /**
     * Состояние поиска: сетка меток и порядок их установки
     */
    private static final class SearchState {

        final int[][] grid;
        final int[][] order;
        int nextSequence;

        SearchState(int[][] grid) {
            this.grid = grid;
            this.order = new int[grid.length][grid.length];
        }

    }

    /**
     * Информация для отмены хода в состоянии поиска
     */
    private static final class Undo {

        int evictedMark;
        int evictedX;
        int evictedY;
        int evictedOrder;

    }

    private SearchState createSearchState(TicTacToeEngine engine) {
        SearchState state = new SearchState(copyGrid(engine.getGrid()));
        int sequence = 1;
        for (int[] cell : engine.getPlayerMarkQueue()) {
            state.order[cell[1]][cell[0]] = sequence++;
        }
        for (int[] cell : engine.getBotMarkQueue()) {
            state.order[cell[1]][cell[0]] = sequence++;
        }
        state.nextSequence = sequence;
        return state;
    }

    private int[][] copyGrid(int[][] grid) {
        int[][] copy = new int[grid.length][grid.length];
        for (int y = 0; y < grid.length; y++) {
            copy[y] = grid[y].clone();
        }
        return copy;
    }

}
