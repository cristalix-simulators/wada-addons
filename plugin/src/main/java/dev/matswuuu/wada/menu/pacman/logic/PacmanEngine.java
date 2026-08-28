package dev.matswuuu.wada.menu.pacman.logic;

import dev.matswuuu.wada.menu.pacman.data.GhostState;
import dev.matswuuu.wada.menu.pacman.data.PacmanDirection;
import lombok.AccessLevel;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Getter
public class PacmanEngine {

    private static final Random RANDOM = new Random();

    /**
     * Карта лабиринта: '#' — стена, '.' — зерно, 'o' — энерджайзер,
     * ' ' — путь без зерна, '-' — дверь дома призраков.
     */
    private static final String[] MAZE_LAYOUT = {
            "###################",
            "#........#........#",
            "#o##.###.#.###.##o#",
            "#.................#",
            "#.##.#.#####.#.##.#",
            "#....#...#...#....#",
            "####.###.#.###.####",
            "####...........####",
            "####.####-####.####",
            "     ###   ###     ",
            "####.#########.####",
            "####...........####",
            "####.####.####.####",
            "#.................#",
            "#.##.###.#.###.##.#",
            "#o...##..#..##...o#",
            "##.#.##..#..##.#.##",
            "#........#........#",
            "#.######.#.######.#",
            "#.................#",
            "###################"
    };

    public static final int WIDTH = MAZE_LAYOUT[0].length();
    public static final int HEIGHT = MAZE_LAYOUT.length;

    private static final int TUNNEL_ROW = 9;
    private static final int PACMAN_START_X = 9;
    private static final int PACMAN_START_Y = 13;
    private static final int HOUSE_X = 9;
    private static final int HOUSE_Y = 9;
    private static final int HOUSE_EXIT_X = 9;
    private static final int HOUSE_EXIT_Y = 7;
    private static final int DEATH_FREEZE_TICKS = 9;
    private static final int EATEN_RESPAWN_TICKS = 14;
    private static final int GHOST_RELEASE_INTERVAL = 7;
    private static final double LEVEL_SPEEDUP = 0.92D;

    private final boolean[][] walls = new boolean[HEIGHT][WIDTH];
    private final boolean[][] doors = new boolean[HEIGHT][WIDTH];
    private final int[][] pellets = new int[HEIGHT][WIDTH];

    private final List<Ghost> ghosts = new ArrayList<>();
    private final long baseIntervalMs;
    private final int winLevels;

    private int pacmanX;
    private int pacmanY;
    private PacmanDirection pacmanDir;
    private PacmanDirection queuedDir;

    private int score;
    private int lives;
    private int level;
    private int pelletsRemaining;

    private boolean gameOver;
    private boolean won;
    private boolean frightened;
    private int frightenedTicks;
    private int ghostChain;

    /**
     * Пауза после смерти или перед следующим уровнем.
     */
    private int freezeTicks;
    private boolean deathPending;
    private boolean levelClearPending;

    @Getter(AccessLevel.NONE)
    private int frightenedDurationTicks;

    private long tickCount;

    public PacmanEngine(int lives, int winLevels, long baseIntervalMs, long frightenedDurationMs) {
        this.baseIntervalMs = baseIntervalMs;
        this.winLevels = winLevels;
        parseMaze();
        this.lives = Math.max(1, lives);
        this.frightenedDurationTicks = (int) Math.max(1, frightenedDurationMs / baseIntervalMs);
        reset();
    }

    private void parseMaze() {
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                char c = MAZE_LAYOUT[y].charAt(x);
                walls[y][x] = c == '#';
                doors[y][x] = c == '-';
            }
        }
    }

    public final void reset() {
        score = 0;
        lives = Math.max(1, lives);
        level = 1;
        gameOver = false;
        won = false;
        freezeTicks = 0;
        deathPending = false;
        levelClearPending = false;
        restorePellets();
        resetActors();
    }

    private void restorePellets() {
        pelletsRemaining = 0;
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                char c = MAZE_LAYOUT[y].charAt(x);
                int pellet = c == '.' ? 1 : c == 'o' ? 2 : 0;
                pellets[y][x] = pellet;
                if (pellet > 0) {
                    pelletsRemaining++;
                }
            }
        }
    }

    private void resetActors() {
        pacmanX = PACMAN_START_X;
        pacmanY = PACMAN_START_Y;
        pacmanDir = PacmanDirection.LEFT;
        queuedDir = null;
        frightened = false;
        frightenedTicks = 0;
        ghostChain = 0;

        ghosts.clear();
        ghosts.add(new Ghost(0, HOUSE_EXIT_X, HOUSE_EXIT_Y, PacmanDirection.LEFT, 0));
        ghosts.add(new Ghost(1, HOUSE_X - 1, HOUSE_Y, PacmanDirection.UP, GHOST_RELEASE_INTERVAL));
        ghosts.add(new Ghost(2, HOUSE_X, HOUSE_Y, PacmanDirection.UP, GHOST_RELEASE_INTERVAL * 2));
        ghosts.add(new Ghost(3, HOUSE_X + 1, HOUSE_Y, PacmanDirection.UP, GHOST_RELEASE_INTERVAL * 3));
    }

    /**
     * Запрашивает направление движения пакмана. Поворот применяется на ближайшем тике,
     * если он возможен; разворот на 180 градусов выполняется сразу.
     */
    public void requestDirection(PacmanDirection direction) {
        if (gameOver || freezeTicks > 0) {
            return;
        }
        if (direction == pacmanDir.opposite()) {
            queuedDir = null;
            if (canPacmanEnter(pacmanX + direction.getDx(), pacmanY + direction.getDy())) {
                pacmanDir = direction;
            }
            return;
        }
        queuedDir = direction;
    }

    /**
     * Продвигает игру на один шаг.
     */
    public void tick() {
        tickCount++;
        if (gameOver) {
            return;
        }

        if (freezeTicks > 0) {
            freezeTicks--;
            if (freezeTicks == 0) {
                if (deathPending) {
                    deathPending = false;
                    resetActors();
                } else if (levelClearPending) {
                    levelClearPending = false;
                    level++;
                    restorePellets();
                    resetActors();
                }
            }
            return;
        }

        movePacman();
        moveGhosts();
        checkCollisions();

        if (pelletsRemaining <= 0) {
            frightened = false;
            if (level >= winLevels) {
                won = true;
                gameOver = true;
            } else {
                levelClearPending = true;
                freezeTicks = DEATH_FREEZE_TICKS;
            }
            return;
        }

        if (frightened) {
            frightenedTicks--;
            if (frightenedTicks <= 0) {
                frightened = false;
                ghostChain = 0;
            }
        }
    }

    private void movePacman() {
        if (queuedDir != null) {
            if (canPacmanEnter(pacmanX + queuedDir.getDx(), pacmanY + queuedDir.getDy())) {
                pacmanDir = queuedDir;
                queuedDir = null;
            } else if (pacmanDir == queuedDir.opposite()) {
                pacmanDir = queuedDir;
                queuedDir = null;
            }
        }

        if (!canPacmanEnter(pacmanX + pacmanDir.getDx(), pacmanY + pacmanDir.getDy())) {
            return;
        }

        pacmanX = wrapX(pacmanX + pacmanDir.getDx());
        pacmanY += pacmanDir.getDy();

        eatAt(pacmanX, pacmanY);
    }

    private void eatAt(int x, int y) {
        int pellet = pellets[y][x];
        if (pellet == 0) {
            return;
        }
        pellets[y][x] = 0;
        pelletsRemaining--;
        if (pellet == 1) {
            score += 10;
            return;
        }
        score += 50;
        frightened = true;
        frightenedTicks = frightenedDurationTicks;
        ghostChain = 0;
        for (Ghost ghost : ghosts) {
            if (ghost.state == GhostState.NORMAL || ghost.state == GhostState.IN_HOUSE) {
                ghost.state = GhostState.FRIGHTENED;
            }
        }
    }

    private void moveGhosts() {
        for (Ghost ghost : ghosts) {
            switch (ghost.state) {
                case EATEN:
                    if (--ghost.timer <= 0) {
                        ghost.x = HOUSE_X;
                        ghost.y = HOUSE_Y;
                        ghost.dir = PacmanDirection.UP;
                        ghost.state = GhostState.IN_HOUSE;
                        ghost.releaseDelay = 4;
                    }
                    continue;
                case IN_HOUSE:
                    if (--ghost.releaseDelay <= 0) {
                        ghost.x = HOUSE_EXIT_X;
                        ghost.y = HOUSE_EXIT_Y;
                        ghost.dir = PacmanDirection.LEFT;
                        ghost.state = frightened ? GhostState.FRIGHTENED : GhostState.NORMAL;
                    }
                    continue;
                case FRIGHTENED:
                    if (tickCount % 2 == 0) {
                        stepGhost(ghost, null);
                    }
                    continue;
                default:
                    stepGhost(ghost, ghostTarget(ghost));
            }
        }
    }

    private void stepGhost(Ghost ghost, int[] target) {
        ArrayList<PacmanDirection> candidates = new ArrayList<>();
        for (PacmanDirection direction : PacmanDirection.BY_PRIORITY) {
            if (direction == ghost.dir.opposite()) {
                continue;
            }
            if (canGhostEnter(ghost.x + direction.getDx(), ghost.y + direction.getDy())) {
                candidates.add(direction);
            }
        }
        if (candidates.isEmpty()) {
            if (!canGhostEnter(ghost.x + ghost.dir.opposite().getDx(), ghost.y + ghost.dir.opposite().getDy())) {
                return;
            }
            ghost.dir = ghost.dir.opposite();
        } else if (ghost.state == GhostState.FRIGHTENED) {
            ghost.dir = candidates.get(RANDOM.nextInt(candidates.size()));
        } else {
            PacmanDirection best = candidates.get(0);
            double bestDistance = Double.MAX_VALUE;
            for (PacmanDirection candidate : candidates) {
                int nx = wrapX(ghost.x + candidate.getDx());
                int ny = ghost.y + candidate.getDy();
                double distance = target == null
                        ? RANDOM.nextDouble()
                        : distanceSq(nx, ny, target[0], target[1]);
                if (distance < bestDistance) {
                    bestDistance = distance;
                    best = candidate;
                }
            }
            ghost.dir = best;
        }

        ghost.x = wrapX(ghost.x + ghost.dir.getDx());
        ghost.y += ghost.dir.getDy();
    }

    private int[] ghostTarget(Ghost ghost) {
        int pacmanAheadX = wrapX(pacmanX + pacmanDir.getDx() * 2);
        int pacmanAheadY = pacmanY + pacmanDir.getDy() * 2;
        switch (ghost.id) {
            case 0:
                return new int[]{pacmanX, pacmanY};
            case 1:
                return new int[]{wrapX(pacmanX + pacmanDir.getDx() * 4), pacmanY + pacmanDir.getDy() * 4};
            case 2:
                Ghost blinky = ghosts.get(0);
                int pivotX = pacmanAheadX;
                int pivotY = pacmanAheadY;
                return new int[]{pivotX * 2 - blinky.x, pivotY * 2 - blinky.y};
            default:
                double distance = distanceSq(pacmanX, pacmanY, ghost.x, ghost.y);
                return distance > 49 ? new int[]{pacmanX, pacmanY} : new int[]{1, HEIGHT - 2};
        }
    }

    private void checkCollisions() {
        for (Ghost ghost : ghosts) {
            if (ghost.state == GhostState.EATEN || ghost.state == GhostState.IN_HOUSE) {
                continue;
            }
            boolean sameCell = ghost.x == pacmanX && ghost.y == pacmanY;
            boolean swapped = ghost.x == pacmanX - pacmanDir.getDx() && ghost.y == pacmanY - pacmanDir.getDy()
                    && pacmanDir == ghost.dir.opposite();
            if (!sameCell && !swapped) {
                continue;
            }
            if (ghost.state == GhostState.FRIGHTENED) {
                ghostChain++;
                score += 200 << Math.min(ghostChain - 1, 3);
                ghost.state = GhostState.EATEN;
                ghost.timer = EATEN_RESPAWN_TICKS;
            } else {
                lives--;
                if (lives <= 0) {
                    gameOver = true;
                } else {
                    deathPending = true;
                    freezeTicks = DEATH_FREEZE_TICKS;
                }
                return;
            }
        }
    }

    private boolean canPacmanEnter(int x, int y) {
        if (y < 0 || y >= HEIGHT) {
            return false;
        }
        x = wrapX(x);
        return !walls[y][x] && !doors[y][x];
    }

    private boolean canGhostEnter(int x, int y) {
        if (y < 0 || y >= HEIGHT) {
            return false;
        }
        x = wrapX(x);
        return !walls[y][x] && !doors[y][x];
    }

    private int wrapX(int x) {
        if (x < 0) {
            return WIDTH - 1;
        }
        if (x >= WIDTH) {
            return 0;
        }
        return x;
    }

    private static double distanceSq(int ax, int ay, int bx, int by) {
        int dx = ax - bx;
        int dy = ay - by;
        return dx * (double) dx + dy * (double) dy;
    }

    public boolean isDying() {
        return deathPending && freezeTicks > 0;
    }

    public boolean isLevelCleared() {
        return levelClearPending && freezeTicks > 0;
    }

    public long getMoveIntervalMs() {
        double interval = baseIntervalMs * Math.pow(LEVEL_SPEEDUP, level - 1);
        return Math.max(60L, (long) interval);
    }

    public int getMaxPellets() {
        int count = 0;
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                char c = MAZE_LAYOUT[y].charAt(x);
                if (c == '.' || c == 'o') {
                    count++;
                }
            }
        }
        return count;
    }

    @Getter
    public static class Ghost {

        private final int id;
        private int x;
        private int y;
        private PacmanDirection dir;
        private GhostState state;
        private int timer;
        private int releaseDelay;

        Ghost(int id, int x, int y, PacmanDirection dir, int releaseDelay) {
            this.id = id;
            this.x = x;
            this.y = y;
            this.dir = dir;
            this.state = GhostState.IN_HOUSE;
            this.releaseDelay = releaseDelay;
        }

    }

}
