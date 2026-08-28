package dev.matswuuu.wada.menu.pacman.data;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

@Accessors(chain = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PacmanSettings {

    private String title = "Пакман";
    private int lives = 3;
    private int winLevels = 3;
    private long moveIntervalMs = 160L;
    private long frightenedDurationMs = 6000L;
    private String spriteTextureUrl = "https://storage.c7x.dev/matswuuu/pacman/v1/sprites.png";

    /**
     * Цвет заголовка
     */
    private int titleColor = 0x2121DE;

    /**
     * Цвета лабиринта: фон, стены, дверь призраков и точки
     */
    private int backgroundColor = 0x0A0A14;
    private int wallColor = 0x2121DE;
    private int doorColor = 0xFFB8DE;
    private int pelletColor = 0xFFB897;

    /**
     * Цвета актеров: пакман, напуганные призраки и призраки по порядку
     */
    private int pacmanColor = 0xFFFF00;
    private int frightenedGhostColor = 0x2121DE;
    private int[] ghostColors = {
            0xFF0000,
            0xFFB8FF,
            0x00FFFF,
            0xFFB852
    };

    public PacmanSettings(int lives, int winLevels) {
        this.lives = lives;
        this.winLevels = winLevels;
    }

}
