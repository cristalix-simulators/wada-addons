package dev.matswuuu.wada.menu.pacman.data;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.util.ArrayList;
import java.util.List;

/**
 * Начальный снимок состояния пакмана: статичный лабиринт, зерно и актеры.
 * Отправляется при открытии меню, перезапуске и после перехода на новый уровень
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class PacmanInitDto {

    private boolean[][] walls;

    private boolean[][] doors;

    /**
     * 0 - нет зерна, 1 - зерно, 2 - энерджайзер
     */
    private int[][] pellets;

    private int pacmanX;

    private int pacmanY;

    /**
     * Ordinal {@link PacmanDirection}
     */
    private int pacmanDir;

    /**
     * Призраки: {id, x, y, stateOrdinal, dirOrdinal}
     */
    private List<int[]> ghosts = new ArrayList<>();

    private int score;

    private int lives;

    private int level;

    private long moveIntervalMs;

}
