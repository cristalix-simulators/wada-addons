package dev.matswuuu.wada.menu.pacman.element;

import dev.matswuuu.wada.menu.pacman.data.PacmanSettings;
import dev.xdark.clientapi.resource.ResourceLocation;
import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.Image;
import gg.cristalix.enginex.element.Rectangle;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.math.V3;
import lombok.AccessLevel;
import lombok.Getter;

import java.util.List;

/**
 * Поле игры «Пакман». Отображает снимки состояния, приходящие с сервера.
 * <p>
 * Спрайты берутся из атласа 8x3 тайлов по 16px, индексы идут построчно:
 * <pre>
 *  0 стена        1 зерно         2 энерджайзер   3 дверь дома
 *  4 пакман ↑ A   5 пакман ↑ B    6 пакман ← A    7 пакман ← B
 *  8 пакман ↓ A   9 пакман ↓ B    10 пакман → A   11 пакман → B
 * 12 призрак 1 A 13 призрак 1 B  14 призрак 2 A  15 призрак 2 B
 * 16 призрак 3 A 17 призрак 3 B  18 призрак 4 A  19 призрак 4 B
 * 20 испуган A   21 испуган B
 * </pre>
 * Пока атлас не загружен, используются геометрические фигуры.
 */
@Getter
public class PacmanBoardElement extends Container {

    /**
     * Размер лабиринта (часть протокола)
     */
    public static final int WIDTH = 19;
    public static final int HEIGHT = 21;

    public static final double GAP = 2;
    public static final double MAX_BOARD_WIDTH = 640;
    public static final double MAX_BOARD_HEIGHT = 430;
    public static final int GHOST_COUNT = 4;

    private static final int ATLAS_COLS = 8;
    private static final int ATLAS_ROWS = 3;

    private static final int TILE_WALL = 0;
    private static final int TILE_PELLET = 1;
    private static final int TILE_POWER = 2;
    private static final int TILE_DOOR = 3;
    private static final int TILE_PACMAN = 4;
    private static final int TILE_GHOST = 12;
    private static final int TILE_FRIGHTENED = 20;

    private static final int GHOST_STATE_EATEN = 3;
    private static final int GHOST_STATE_FRIGHTENED = 2;

    private final PacmanSettings settings;

    private final int width;
    private final int height;
    private final double cellSize;

    @Getter(AccessLevel.NONE)
    private ResourceLocation texture;

    @Getter(AccessLevel.NONE)
    private final Image[][] wallImages;
    @Getter(AccessLevel.NONE)
    private final CarvedRectangle[][] pelletShapes;
    @Getter(AccessLevel.NONE)
    private final Image[][] pelletImages;
    @Getter(AccessLevel.NONE)
    private final ActorView pacman;
    @Getter(AccessLevel.NONE)
    private final ActorView[] ghostViews;

    public PacmanBoardElement(boolean[][] walls, boolean[][] doors, PacmanSettings settings) {
        this.settings = settings;
        this.width = WIDTH;
        this.height = HEIGHT;
        this.cellSize = computeCellSize();

        double boardWidth = width * cellSize + (width + 1) * GAP;
        double boardHeight = height * cellSize + (height + 1) * GAP;
        setSize(new V3(boardWidth, boardHeight));

        addChild(new Rectangle()
                .setSize(new V3(boardWidth, boardHeight))
                .setColor(new Color(settings.getBackgroundColor())));

        wallImages = new Image[height][width];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                boolean door = doors[y][x];
                if (!walls[y][x] && !door) {
                    continue;
                }
                double px = GAP + x * (cellSize + GAP);
                double py = GAP + y * (cellSize + GAP);

                addChild(new Rectangle()
                        .setPos(new V3(px, py))
                        .setSize(new V3(cellSize, cellSize))
                        .setColor(new Color(door ? settings.getDoorColor() : settings.getWallColor())));

                Image image = new Image()
                        .setPos(new V3(px, py))
                        .setSize(new V3(cellSize, cellSize))
                        .setEnabled(false);
                applyTile(image, door ? TILE_DOOR : TILE_WALL);
                wallImages[y][x] = image;
                addChild(image);
            }
        }

        pelletShapes = new CarvedRectangle[height][width];
        pelletImages = new Image[height][width];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (walls[y][x] || doors[y][x]) {
                    continue;
                }

                CarvedRectangle shape = new CarvedRectangle()
                        .setEnabled(false);
                shape.setCarveCorners(true, true, true, true);
                shape.setColor(new Color(settings.getPelletColor()));
                pelletShapes[y][x] = shape;
                addChild(shape);

                Image image = new Image()
                        .setEnabled(false);
                pelletImages[y][x] = image;
                addChild(image);
            }
        }

        pacman = new ActorView(new Color(settings.getPacmanColor()));
        addChild(pacman);

        ghostViews = new ActorView[GHOST_COUNT];
        for (int i = 0; i < GHOST_COUNT; i++) {
            ActorView view = new ActorView(new Color(ghostColor(i)));
            ghostViews[i] = view;
            addChild(view);
        }
    }

    /**
     * Задает атлас спрайтов; геометрические фигуры скрываются.
     */
    public void setTexture(ResourceLocation texture) {
        this.texture = texture;

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Image image = wallImages[y][x];
                if (image != null) {
                    image.setTexture(texture);
                    image.setEnabled(true);
                }
            }
        }
        pacman.shape.setEnabled(false);
        pacman.image.setTexture(texture);
        pacman.image.setEnabled(true);
        for (ActorView view : ghostViews) {
            view.shape.setEnabled(false);
            view.image.setTexture(texture);
            view.image.setEnabled(true);
        }
    }

    /**
     * Обновляет зерно в соответствии со снимком сервера.
     */
    public void updatePellets(int[][] pellets) {
        for (int y = 0; y < height && y < pellets.length; y++) {
            for (int x = 0; x < width && x < pellets[y].length; x++) {
                CarvedRectangle shape = pelletShapes[y][x];
                Image image = pelletImages[y][x];
                if (shape == null) {
                    continue;
                }

                int pellet = pellets[y][x];
                if (pellet == 0) {
                    shape.setEnabled(false);
                    image.setEnabled(false);
                    continue;
                }

                boolean power = pellet == 2;
                double size = power ? cellSize * 0.75D : cellSize * 0.3D;
                double px = GAP + x * (cellSize + GAP) + (cellSize - size) / 2D;
                double py = GAP + y * (cellSize + GAP) + (cellSize - size) / 2D;

                shape.setPos(new V3(px, py));
                shape.setSize(new V3(size, size));
                image.setPos(new V3(px, py));
                image.setSize(new V3(size, size));

                if (texture != null) {
                    applyTile(image, power ? TILE_POWER : TILE_PELLET);
                    image.setEnabled(true);
                    shape.setEnabled(false);
                } else {
                    image.setEnabled(false);
                    shape.setEnabled(true);
                }
            }
        }
    }

    /**
     * Обновляет позиции и кадры анимации актеров.
     *
     * @param ghosts призраки в кодировке {id, x, y, stateOrdinal, dirOrdinal}
     */
    public void updateActors(int pacmanX, int pacmanY, int pacmanDir,
                             List<int[]> ghosts, boolean animationFrame) {
        pacman.moveTo(cellPosX(pacmanX), cellPosY(pacmanY));
        applyTile(pacman.image, TILE_PACMAN + pacmanDir * 2 + (animationFrame ? 1 : 0));

        for (int i = 0; i < GHOST_COUNT && i < ghosts.size(); i++) {
            int[] ghost = ghosts.get(i);
            int id = ghost[0];
            int x = ghost[1];
            int y = ghost[2];
            int stateOrdinal = ghost[3];

            ActorView view = ghostViews[i % GHOST_COUNT];
            view.moveTo(cellPosX(x), cellPosY(y));

            boolean frightened = stateOrdinal == GHOST_STATE_FRIGHTENED;
            applyTile(view.image,
                    (frightened ? TILE_FRIGHTENED : TILE_GHOST + id * 2)
                            + (animationFrame ? 1 : 0));
            boolean visible = stateOrdinal != GHOST_STATE_EATEN;
            view.shape.setColor(new Color(frightened
                    ? settings.getFrightenedGhostColor() : ghostColor(id)));
            view.shape.setEnabled(texture == null && visible);
            view.image.setEnabled(texture != null && visible);
        }
    }

    private double cellPosX(int x) {
        return GAP + x * (cellSize + GAP);
    }

    private double cellPosY(int y) {
        return GAP + y * (cellSize + GAP);
    }

    private void applyTile(Image image, int tile) {
        int col = tile % ATLAS_COLS;
        int row = tile / ATLAS_COLS;
        image.setMinUV(new V3(col / (double) ATLAS_COLS, row / (double) ATLAS_ROWS, 0));
        image.setMaxUV(new V3((col + 1) / (double) ATLAS_COLS, (row + 1) / (double) ATLAS_ROWS, 0));
    }

    private int ghostColor(int index) {
        int[] colors = settings.getGhostColors();
        return colors[index % colors.length];
    }

    private static double computeCellSize() {
        double byHeight = (MAX_BOARD_HEIGHT - GAP * (HEIGHT + 1)) / HEIGHT;
        double byWidth = (MAX_BOARD_WIDTH - GAP * (WIDTH + 1)) / WIDTH;
        return Math.max(14.0D, Math.min(Math.min(byHeight, byWidth), 20.0D));
    }

    @Getter
    private class ActorView extends Container {

        final CarvedRectangle shape;
        final Image image;

        ActorView(Color color) {
            setSize(new V3(cellSize, cellSize));

            shape = new CarvedRectangle(cellSize / 2D)
                    .setSize(new V3(cellSize, cellSize))
                    .setColor(color);
            shape.setCarveCorners(true, true, true, true);
            addChild(shape);

            image = new Image()
                    .setSize(new V3(cellSize, cellSize))
                    .setEnabled(false);
            addChild(image);
        }

        void moveTo(double x, double y) {
            setPos(new V3(x, y));
        }

    }

}
