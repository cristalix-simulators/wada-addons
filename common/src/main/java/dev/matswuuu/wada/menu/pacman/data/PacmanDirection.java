package dev.matswuuu.wada.menu.pacman.data;

/**
 * Направление движения в пакмане.
 * Порядок значений часть протокола (индексация кадров спрайтов)
 */
public enum PacmanDirection {

    UP(0, -1),
    LEFT(-1, 0),
    DOWN(0, 1),
    RIGHT(1, 0);

    public static final PacmanDirection[] BY_PRIORITY = {UP, LEFT, DOWN, RIGHT};

    private final int dx;
    private final int dy;

    PacmanDirection(int dx, int dy) {
        this.dx = dx;
        this.dy = dy;
    }

    public int getDx() {
        return dx;
    }

    public int getDy() {
        return dy;
    }

    public PacmanDirection opposite() {
        switch (this) {
            case UP:
                return DOWN;
            case DOWN:
                return UP;
            case LEFT:
                return RIGHT;
            default:
                return LEFT;
        }
    }

}
