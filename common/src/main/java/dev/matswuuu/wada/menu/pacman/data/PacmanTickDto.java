package dev.matswuuu.wada.menu.pacman.data;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.util.ArrayList;
import java.util.List;

/**
 * Тиковый снимок состояния пакмана, отправляется сервером каждый шаг игры
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class PacmanTickDto {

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

    /**
     * Съеденное за тик зерно: {x, y}
     */
    private List<int[]> eatenPellets = new ArrayList<>();

    private int score;

    private int lives;

    private int level;

    private boolean frightened;

    private long moveIntervalMs;

    /**
     * Пакман погибает (пауза перед респауном)
     */
    private boolean deathPending;

    /**
     * Уровень пройден (пауза перед следующим уровнем)
     */
    private boolean levelClearPending;

    private boolean gameOver;

    private boolean won;

}
