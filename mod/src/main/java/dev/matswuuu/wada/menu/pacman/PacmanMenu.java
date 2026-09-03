package dev.matswuuu.wada.menu.pacman;

import dev.matswuuu.wada.AddonsProtocolVersion;
import dev.matswuuu.wada.WadaChannel;
import dev.matswuuu.wada.menu.MenuManager;
import dev.matswuuu.wada.menu.data.AbstractMenu;
import dev.matswuuu.wada.menu.modal.GameOverModal;
import dev.matswuuu.wada.menu.pacman.data.PacmanDirection;
import dev.matswuuu.wada.menu.pacman.data.PacmanInitDto;
import dev.matswuuu.wada.menu.pacman.data.PacmanSettings;
import dev.matswuuu.wada.menu.pacman.data.PacmanTickDto;
import dev.matswuuu.wada.menu.pacman.element.PacmanBoardElement;
import dev.matswuuu.wada.util.ImageUtil;
import dev.xdark.clientapi.gui.Screen;
import dev.xdark.clientapi.resource.ResourceLocation;
import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.event.element.GuiScreenCloseEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.transfer.ModTransfer;
import org.lwjgl.input.Keyboard;

public class PacmanMenu extends AbstractMenu<VerticalLayout> {

    final PacmanMenuManager manager;
    final PacmanSettings settings;

    /**
     * Поле создается лениво - лабиринт приходит первым снимком с сервера
     */
    private PacmanBoardElement board;

    final Container boardWrapper;
    final Text scoreValueText;
    final Text bestValueText;
    final Text levelValueText;
    final Text livesValueText;

    private int bestScore;

    private final GameOverModal gameOverModal = new GameOverModal();

    private ResourceLocation pendingTexture;

    /**
     * Локальная копия зерна, обновляется съеденными клетками из тиков
     */
    private int[][] pellets;

    private boolean gameFinishedShown;
    private boolean animationFrame;

    public PacmanMenu(MenuManager menuManager, PacmanMenuManager manager, PacmanSettings settings) {
        super(new VerticalLayout(), menuManager);
        this.manager = manager;
        this.settings = settings;

        double boardSize = computeBoardSize();

        setOpenAnimation(true);
        setCloseAnimation(true);

        addModal(gameOverModal)
                .setModalAlpha(0.62D)
                .setHasImageBackground(true);

        // Шапка: название, счет, рекорд, уровень, жизни
        Text titleText = new Text(settings.getTitle())
                .setScale(1.3D)
                .setColor(new Color(settings.getTitleColor()));

        scoreValueText = new Text();
        CarvedRectangle scoreBox = new CarvedRectangle()
                .setSize(new V3(64, 44))
                .setColor(Palette.GRAY_DARK_62)
                .addChild(scoreValueText);

        bestValueText = new Text();
        CarvedRectangle bestBox = new CarvedRectangle()
                .setSize(new V3(64, 44))
                .setColor(Palette.GRAY_DARK_62)
                .addChild(bestValueText);

        levelValueText = new Text();
        CarvedRectangle levelBox = new CarvedRectangle()
                .setSize(new V3(64, 44))
                .setColor(Palette.GRAY_DARK_62)
                .addChild(levelValueText);

        livesValueText = new Text();
        CarvedRectangle livesBox = new CarvedRectangle()
                .setSize(new V3(64, 44))
                .setColor(Palette.GRAY_DARK_62)
                .addChild(livesValueText);

        Container header = new Container()
                .setSize(new V3(boardSize, 52))
                .setOriginAndAlign(Relative.CENTER);
        header.addChild(titleText.setPos(new V3(8, 0)).setOriginAndAlign(Relative.LEFT));
        header.addChild(livesBox.setPos(new V3(-8, 0)).setOriginAndAlign(Relative.RIGHT));
        header.addChild(levelBox.setPos(new V3(-80, 0)).setOriginAndAlign(Relative.RIGHT));
        header.addChild(bestBox.setPos(new V3(-152, 0)).setOriginAndAlign(Relative.RIGHT));
        header.addChild(scoreBox.setPos(new V3(-224, 0)).setOriginAndAlign(Relative.RIGHT));

        // Оверлей поверх поля заменен модальным окном окончания партии
        boardWrapper = new Container()
                .setSize(new V3(boardSize, boardSize))
                .setOriginAndAlign(Relative.CENTER);

        // Кнопки управления под полем
        Container controlButtons = new Container()
                .setSize(new V3(boardSize, 38))
                .setOriginAndAlign(Relative.CENTER);
        Button restartButton = new Button("Заново", ButtonColor.GREEN)
                .setSize(new V3(boardSize / 2D - 5, 38))
                .setPos(new V3(0, 0));
        restartButton.registerEvent(ButtonLeftActionEvent.class, event -> restart());
        Container directionButtons = new Container()
                .setSize(new V3(boardSize / 2D - 5, 38))
                .setPos(new V3(boardSize / 2D + 5, 0));
        addButton(directionButtons, "<", PacmanDirection.LEFT, 0);
        addButton(directionButtons, "^", PacmanDirection.UP, 42);
        addButton(directionButtons, "v", PacmanDirection.DOWN, 84);
        addButton(directionButtons, ">", PacmanDirection.RIGHT, 126);
        controlButtons.addChild(restartButton, directionButtons);

        Text hint = new Text("§7Стрелки, WASD или кнопки под полем")
                .setOriginAndAlign(Relative.CENTER)
                .setScale(0.9D);

        getRootElement()
                .setSpacing(14)
                .addChild(header, boardWrapper, controlButtons, hint);

        ImageUtil.getResourceLocation(settings.getSpriteTextureUrl())
                .thenAccept(location -> {
                    if (location == null) {
                        return;
                    }
                    pendingTexture = location;
                    if (board != null) {
                        board.setTexture(location);
                    }
                });

        // Сервер перестает тикать игру после закрытия меню
        registerEvent(GuiScreenCloseEvent.class, event ->
                sendAction((byte) 3));

        refreshCounters(0, 0, 0);
    }

    private void addButton(Container container, String label, PacmanDirection direction, double x) {
        Button button = new Button(label)
                .setSize(new V3(38, 38))
                .setPos(new V3(x, 0));
        button.registerEvent(ButtonLeftActionEvent.class, event ->
                requestDirection(direction.ordinal()));
        container.addChild(button);
    }

    /**
     * Применяет полный снимок состояния: открывается меню, рестарт или новый
     * уровень
     */
    public void onInit(PacmanInitDto init) {
        if (board == null) {
            board = new PacmanBoardElement(init.getWalls(), init.getDoors(), settings);
            boardWrapper.addChild(0, board);
            if (pendingTexture != null) {
                board.setTexture(pendingTexture);
            }
        }

        pellets = init.getPellets();

        refreshPellets();
        board.updateActors(init.getPacmanX(), init.getPacmanY(), init.getPacmanDir(),
                init.getGhosts(), false);

        refreshCounters(init.getScore(), init.getLives(), init.getLevel());
    }

    /**
     * Применяет тиковый снимок. Игровой цикл выполняется на сервере, мод только
     * отображает приходящие кадры
     */
    public void onTick(PacmanTickDto tick) {
        if (board == null || pellets == null) {
            return;
        }
        animationFrame = !animationFrame;

        for (int[] eaten : tick.getEatenPellets()) {
            pellets[eaten[1]][eaten[0]] = 0;
        }

        refreshPellets();
        board.updateActors(tick.getPacmanX(), tick.getPacmanY(), tick.getPacmanDir(),
                tick.getGhosts(), animationFrame);
        refreshCounters(tick.getScore(), tick.getLives(), tick.getLevel());

        if (tick.isGameOver() && !gameFinishedShown) {
            gameFinishedShown = true;
            gameOverModal.show(tick.isWon() ? "Победа!" : "Игра окончена",
                    "§7Счёт: §f" + tick.getScore() + "§7, уровень: §f" + tick.getLevel(),
                    this::restart);
        }
    }

    private void requestDirection(int directionOrdinal) {
        sendDirectedAction((byte) 1, directionOrdinal);
    }

    private void sendDirectedAction(byte action, int argument) {
        ModTransfer transfer = new ModTransfer()
                .writeByte(AddonsProtocolVersion.ACTION_PACMAN_MENU)
                .writeByte(action)
                .writeByte((byte) argument);
        getMenuManager().getWada().getChannelManager().send(WadaChannel.ACTION_PACMAN_MENU, transfer);
    }

    private void sendAction(byte action) {
        ModTransfer transfer = new ModTransfer()
                .writeByte(AddonsProtocolVersion.ACTION_PACMAN_MENU)
                .writeByte(action);
        getMenuManager().getWada().getChannelManager().send(WadaChannel.ACTION_PACMAN_MENU, transfer);
    }

    private void restart() {
        gameOverModal.hide();
        gameFinishedShown = false;
        animationFrame = false;
        sendAction((byte) 2);
    }

    private void refreshPellets() {
        board.updatePellets(pellets);
    }

    private static double computeBoardSize() {
        double cellSize = computeCellSize();
        double width = PacmanBoardElement.WIDTH;
        double height = PacmanBoardElement.HEIGHT;
        return Math.max(width * cellSize + (width + 1) * PacmanBoardElement.GAP,
                height * cellSize + (height + 1) * PacmanBoardElement.GAP);
    }

    private static double computeCellSize() {
        double byHeight = (PacmanBoardElement.MAX_BOARD_HEIGHT - PacmanBoardElement.GAP * (PacmanBoardElement.HEIGHT + 1))
                / PacmanBoardElement.HEIGHT;
        double byWidth = (PacmanBoardElement.MAX_BOARD_WIDTH - PacmanBoardElement.GAP * (PacmanBoardElement.WIDTH + 1))
                / PacmanBoardElement.WIDTH;
        return Math.max(14.0D, Math.min(Math.min(byHeight, byWidth), 20.0D));
    }

    private void refreshCounters(int score, int lives, int level) {
        if (score > bestScore) {
            bestScore = score;
        }
        scoreValueText.setValue("§7Счёт§r\n§f" + score);
        bestValueText.setValue("§7Рекорд§r\n§f" + bestScore);
        levelValueText.setValue("§7Уровень§r\n§f" + level);
        livesValueText.setValue("§7Жизни§r\n§f" + Math.max(lives, 0));
    }

    @Override
    public void open() {
        gameOverModal.hide();
        gameFinishedShown = false;
        animationFrame = false;
        super.open();
    }

    @Override
    public void keyTyped(Screen screen, char c, int code) {
        PacmanDirection direction = keyToDirection(code);
        if (direction != null) {
            requestDirection(direction.ordinal());
        }

        super.keyTyped(screen, c, code);
    }

    private static PacmanDirection keyToDirection(int code) {
        switch (code) {
            case Keyboard.KEY_UP:
            case Keyboard.KEY_W:
                return PacmanDirection.UP;
            case Keyboard.KEY_DOWN:
            case Keyboard.KEY_S:
                return PacmanDirection.DOWN;
            case Keyboard.KEY_LEFT:
            case Keyboard.KEY_A:
                return PacmanDirection.LEFT;
            case Keyboard.KEY_RIGHT:
            case Keyboard.KEY_D:
                return PacmanDirection.RIGHT;
            default:
                return null;
        }
    }

}
