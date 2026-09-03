package dev.matswuuu.wada.menu.stacktower;

import dev.matswuuu.wada.AddonsProtocolVersion;
import dev.matswuuu.wada.WadaChannel;
import dev.matswuuu.wada.menu.MenuManager;
import dev.matswuuu.wada.menu.data.AbstractMenu;
import dev.matswuuu.wada.menu.modal.GameOverModal;
import dev.matswuuu.wada.menu.stacktower.data.StackTowerSettings;
import dev.matswuuu.wada.menu.stacktower.data.StackTowerStateDto;
import dev.matswuuu.wada.menu.stacktower.element.StackBoardElement;
import dev.xdark.clientapi.gui.Screen;
import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.event.element.GuiScreenCloseEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.transfer.ModTransfer;
import org.lwjgl.input.Keyboard;

public class StackTowerMenu extends AbstractMenu<VerticalLayout> {

    private static final byte ACTION_STOP = 1;
    private static final byte ACTION_RESTART = 2;
    private static final byte ACTION_CLOSE = 3;

    final StackTowerMenuManager manager;
    final StackTowerSettings settings;

    final StackBoardElement board;
    final Text scoreValueText;
    final Text statusText;

    private final GameOverModal gameOverModal = new GameOverModal();

    private int bestScore;

    public StackTowerMenu(MenuManager menuManager, StackTowerMenuManager manager, StackTowerSettings settings) {
        super(new VerticalLayout(), menuManager);
        this.manager = manager;
        this.settings = settings;

        board = new StackBoardElement(settings);
        double boardSize = board.getSize().getX();

        setOpenAnimation(true);
        setCloseAnimation(true);

        addModal(gameOverModal)
                .setModalAlpha(0.62D)
                .setHasImageBackground(true);

        // Сервер перестает тикать игру после закрытия меню
        registerEvent(GuiScreenCloseEvent.class, event ->
                sendAction(ACTION_CLOSE));

        // Шапка: название, счет и кнопка перезапуска
        Text titleText = new Text(settings.getTitle())
                .setScale(1.6D)
                .setColor(new Color(settings.getTextColor()));

        scoreValueText = new Text()
                .setScale(1.2D)
                .setColor(new Color(settings.getTextColor()));

        Button restartButton = new Button("Заново", ButtonColor.GREEN)
                .setSize(new V3(110, 44));
        restartButton.registerEvent(ButtonLeftActionEvent.class, event -> restart());

        Container header = new Container()
                .setSize(new V3(boardSize, 48))
                .setOriginAndAlign(Relative.CENTER);
        header.addChild(titleText.setPos(new V3(8, 0)).setOriginAndAlign(Relative.LEFT));
        header.addChild(scoreValueText.setOriginAndAlign(Relative.CENTER));
        header.addChild(restartButton.setPos(new V3(-8, 0)).setOriginAndAlign(Relative.RIGHT));

        statusText = new Text("§7Пробел или кнопка Стоп - остановить сегмент")
                .setScale(0.9D)
                .setColor(new Color(settings.getTextColor()));

        Button stopButton = new Button("Стоп", ButtonColor.GREEN)
                .setSize(new V3(boardSize / 2D - 5, 44));
        stopButton.registerEvent(ButtonLeftActionEvent.class, event -> sendStop());
        Container controlButtons = new Container()
                .setSize(new V3(boardSize, 44))
                .setOriginAndAlign(Relative.CENTER);
        controlButtons.addChild(stopButton);

        getRootElement()
                .setSpacing(14)
                .addChild(header, board, controlButtons, statusText);
    }

    /**
     * Применяет состояние, полученное с сервера. Движение сегмента и вся логика
     * выполняются на сервере
     */
    public void onState(StackTowerStateDto newState) {
        board.update(newState, settings);

        if (newState.getScore() > bestScore) {
            bestScore = newState.getScore();
        }
        scoreValueText.setValue("§7Счёт§r\n§f" + bestScore);

        if (newState.isGameOver()) {
            gameOverModal.show(newState.isWon() ? "Победа!" : "Игра окончена",
                    "§7Рядов: §f" + newState.getScore(), this::restart);
        }
    }

    @Override
    public void keyTyped(Screen screen, char c, int code) {
        if (code == Keyboard.KEY_SPACE) {
            sendStop();
        }

        super.keyTyped(screen, c, code);
    }

    private void sendStop() {
        sendAction(ACTION_STOP);
    }

    private void restart() {
        gameOverModal.hide();
        sendAction(ACTION_RESTART);
    }

    private void sendAction(byte action) {
        ModTransfer transfer = new ModTransfer()
                .writeByte(AddonsProtocolVersion.ACTION_STACK_TOWER_MENU)
                .writeByte(action);
        getMenuManager().getWada().getChannelManager().send(WadaChannel.ACTION_STACK_TOWER_MENU, transfer);
    }

    @Override
    public void open() {
        gameOverModal.hide();
        bestScore = 0;
        super.open();
    }

}
