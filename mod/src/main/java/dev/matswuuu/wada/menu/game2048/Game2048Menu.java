package dev.matswuuu.wada.menu.game2048;

import dev.matswuuu.wada.AddonsProtocolVersion;
import dev.matswuuu.wada.WadaChannel;
import dev.matswuuu.wada.menu.MenuManager;
import dev.matswuuu.wada.menu.data.AbstractMenu;
import dev.matswuuu.wada.menu.game2048.data.Game2048Settings;
import dev.matswuuu.wada.menu.game2048.data.Game2048StateDto;
import dev.matswuuu.wada.menu.game2048.data.GridDirection;
import dev.matswuuu.wada.menu.game2048.element.GameBoardElement;
import dev.matswuuu.wada.menu.modal.GameOverModal;
import dev.xdark.clientapi.gui.Screen;
import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.event.input.MouseLeftClickEvent;
import gg.cristalix.enginex.event.input.MouseLeftReleaseEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.transfer.ModTransfer;
import org.lwjgl.input.Keyboard;

public class Game2048Menu extends AbstractMenu<VerticalLayout> {

    private static final double SWIPE_THRESHOLD = 25;

    final Game2048MenuManager manager;
    final Game2048Settings settings;

    final GameBoardElement board;
    final Text scoreValueText;
    final Text bestValueText;

    private int bestScore;

    private Game2048StateDto state;

    private final GameOverModal gameOverModal = new GameOverModal();

    private boolean pressing;
    private double pressX;
    private double pressY;
    private double lastMouseX;
    private double lastMouseY;

    public Game2048Menu(MenuManager menuManager, Game2048MenuManager manager, Game2048Settings settings) {
        super(new VerticalLayout(), menuManager);
        this.manager = manager;
        this.settings = settings;

        board = new GameBoardElement(settings);
        double boardSize = board.getSize().getX();

        setOpenAnimation(true);
        setCloseAnimation(true);

        addModal(gameOverModal)
                .setModalAlpha(0.62D)
                .setHasImageBackground(true);

        // Шапка: название, счет, рекорд, кнопка перезапуска
        Text titleText = new Text(settings.getTitle())
                .setScale(1.6D)
                .setColor(new Color(settings.getTitleColor()));

        scoreValueText = new Text();
        CarvedRectangle scoreBox = new CarvedRectangle()
                .setSize(new V3(120, 44))
                .setColor(Palette.GRAY_DARK_62)
                .addChild(scoreValueText);

        bestValueText = new Text();
        CarvedRectangle bestBox = new CarvedRectangle()
                .setSize(new V3(120, 44))
                .setColor(Palette.GRAY_DARK_62)
                .addChild(bestValueText);

        Button restartButton = new Button("Заново", ButtonColor.GREEN)
                .setSize(new V3(100, 44));
        restartButton.registerEvent(ButtonLeftActionEvent.class, event -> restart());

        Container header = new Container()
                .setSize(new V3(boardSize, 52))
                .setOriginAndAlign(Relative.CENTER);
        header.addChild(titleText.setPos(new V3(8, 0)).setOriginAndAlign(Relative.LEFT));
        header.addChild(bestBox.setPos(new V3(-8, 0)).setOriginAndAlign(Relative.RIGHT));
        header.addChild(scoreBox.setPos(new V3(-138, 0)).setOriginAndAlign(Relative.RIGHT));
        header.addChild(restartButton.setPos(new V3(-268, 0)).setOriginAndAlign(Relative.RIGHT));

        // Оверлей поверх поля заменен модальным окном окончания партии
        Container boardWrapper = new Container()
                .setSize(new V3(boardSize, boardSize))
                .setOriginAndAlign(Relative.CENTER);
        boardWrapper.addChild(board);
        board.setInteractive(true);

        // Кнопки управления под полем
        int buttonTotalWidth = 4 * 64 + 3 * 10;
        double buttonStartX = (boardSize - buttonTotalWidth) / 2;
        Container controlButtons = new Container()
                .setSize(new V3(boardSize, 38))
                .setOriginAndAlign(Relative.CENTER);
        addButton(controlButtons, "<", GridDirection.LEFT, buttonStartX);
        addButton(controlButtons, "^", GridDirection.UP, buttonStartX + 74);
        addButton(controlButtons, "v", GridDirection.DOWN, buttonStartX + 148);
        addButton(controlButtons, ">", GridDirection.RIGHT, buttonStartX + 222);

        Text hint = new Text("§7Стрелки, WASD или свайп по полю")
                .setOriginAndAlign(Relative.CENTER)
                .setScale(0.9D);

        getRootElement()
                .setSpacing(14)
                .addChild(header, boardWrapper, controlButtons, hint);

        registerSwipeEvents();
    }

    private void addButton(Container container, String label, GridDirection direction, double x) {
        Button button = new Button(label)
                .setSize(new V3(64, 38));
        button.registerEvent(ButtonLeftActionEvent.class, event -> makeMove(direction));
        container.addChild(button.setPos(new V3(x, 0)));
    }

    private void registerSwipeEvents() {
        board.registerEvent(MouseLeftClickEvent.class, event -> {
            pressing = true;
            pressX = lastMouseX;
            pressY = lastMouseY;
        });
        board.registerEvent(MouseLeftReleaseEvent.class, event -> {
            if (!pressing) {
                return;
            }
            pressing = false;

            double deltaX = lastMouseX - pressX;
            double deltaY = lastMouseY - pressY;
            if (Math.abs(deltaX) < SWIPE_THRESHOLD && Math.abs(deltaY) < SWIPE_THRESHOLD) {
                return;
            }

            if (Math.abs(deltaX) > Math.abs(deltaY)) {
                makeMove(deltaX > 0 ? GridDirection.RIGHT : GridDirection.LEFT);
            } else {
                makeMove(deltaY > 0 ? GridDirection.DOWN : GridDirection.UP);
            }
        });
    }

    /**
     * Применяет состояние, полученное с сервера. Вся игровая логика выполняется
     * на сервере, мод только отображает поле
     */
    public void onState(Game2048StateDto newState) {
        state = newState;

        refreshTiles();
        refreshScore();

        if (newState.isJustWon()) {
            gameOverModal.show("Победа!", "§7Достигнута плитка §f" + settings.getWinValue(),
                    "Продолжить", () -> {
                    });
            return;
        }

        if (newState.isGameOver()) {
            gameOverModal.show("Игра окончена", "§7Счёт: §f" + newState.getScore(), this::restart);
        }
    }

    public void makeMove(GridDirection direction) {
        if (state == null || state.isGameOver()) {
            return;
        }

        ModTransfer transfer = new ModTransfer()
                .writeByte(AddonsProtocolVersion.MOVE_GAME_2048_MENU)
                .writeByte((byte) 1)
                .writeByte((byte) direction.ordinal());
        getMenuManager().getWada().getChannelManager().send(WadaChannel.MOVE_GAME_2048_MENU, transfer);
    }

    private void restart() {
        gameOverModal.hide();
        ModTransfer transfer = new ModTransfer()
                .writeByte(AddonsProtocolVersion.MOVE_GAME_2048_MENU)
                .writeByte((byte) 2);
        getMenuManager().getWada().getChannelManager().send(WadaChannel.MOVE_GAME_2048_MENU, transfer);
    }

    private void refreshTiles() {
        if (state != null) {
            board.update(state.getGrid());
        }
    }

    private void refreshScore() {
        if (state == null) {
            return;
        }
        int score = state.getScore();
        if (score > bestScore) {
            bestScore = score;
        }
        scoreValueText.setValue("§7Счёт§r\n§f" + score);
        bestValueText.setValue("§7Рекорд§r\n§f" + bestScore);
    }

    @Override
    public void open() {
        gameOverModal.hide();
        super.open();
    }

    @Override
    public void keyTyped(Screen screen, char c, int code) {
        GridDirection direction = keyToDirection(code);
        if (direction != null) {
            makeMove(direction);
        }

        super.keyTyped(screen, c, code);
    }

    private static GridDirection keyToDirection(int code) {
        switch (code) {
            case Keyboard.KEY_UP:
            case Keyboard.KEY_W:
                return GridDirection.UP;
            case Keyboard.KEY_DOWN:
            case Keyboard.KEY_S:
                return GridDirection.DOWN;
            case Keyboard.KEY_LEFT:
            case Keyboard.KEY_A:
                return GridDirection.LEFT;
            case Keyboard.KEY_RIGHT:
            case Keyboard.KEY_D:
                return GridDirection.RIGHT;
            default:
                return null;
        }
    }

    @Override
    public void drawScreen(Screen screen, int mouseX, int mouseY, float partialTicks) {
        lastMouseX = mouseX;
        lastMouseY = mouseY;
        super.drawScreen(screen, mouseX, mouseY, partialTicks);
    }

}
