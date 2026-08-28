package dev.matswuuu.wada.menu.tictactoe;

import dev.matswuuu.wada.AddonsProtocolVersion;
import dev.matswuuu.wada.WadaChannel;
import dev.matswuuu.wada.menu.MenuManager;
import dev.matswuuu.wada.menu.data.AbstractMenu;
import dev.matswuuu.wada.menu.tictactoe.data.TicTacToeResult;
import dev.matswuuu.wada.menu.tictactoe.data.TicTacToeSettings;
import dev.matswuuu.wada.menu.tictactoe.data.TicTacToeStateDto;
import dev.matswuuu.wada.menu.modal.GameOverModal;
import dev.matswuuu.wada.menu.tictactoe.element.BoardElement;
import dev.matswuuu.wada.menu.tictactoe.element.CellElement;
import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.transfer.ModTransfer;

public class TicTacToeMenu extends AbstractMenu<VerticalLayout> {

    final TicTacToeMenuManager manager;
    final TicTacToeSettings settings;

    final BoardElement board;
    final Text statusText;

    private final GameOverModal gameOverModal = new GameOverModal();

    private TicTacToeStateDto state;

    private boolean botThinkingHintShown;

    public TicTacToeMenu(MenuManager menuManager, TicTacToeMenuManager manager, TicTacToeSettings settings) {
        super(new VerticalLayout(), menuManager);
        this.manager = manager;
        this.settings = settings;

        board = new BoardElement(settings);
        for (CellElement[] row : board.getCells()) {
            for (CellElement cell : row) {
                cell.registerEvent(ButtonLeftActionEvent.class,
                        event -> onCellClick(cell.getX(), cell.getY()));
            }
        }
        double boardSize = board.getBoardSize();

        setOpenAnimation(true);
        setCloseAnimation(true);

        addModal(gameOverModal)
                .setModalAlpha(0.62D)
                .setHasImageBackground(true);

        // Шапка: название и кнопка перезапуска
        Text titleText = new Text(settings.getTitle())
                .setScale(1.6D)
                .setColor(new Color(settings.getTextColor()));

        Button restartButton = new Button("Заново", ButtonColor.GREEN)
                .setSize(new V3(110, 44));
        restartButton.registerEvent(ButtonLeftActionEvent.class, event -> restart());

        Container header = new Container()
                .setSize(new V3(boardSize, 48))
                .setOriginAndAlign(Relative.CENTER);
        header.addChild(titleText.setPos(new V3(8, 0)).setOriginAndAlign(Relative.LEFT));
        header.addChild(restartButton.setPos(new V3(-8, 0)).setOriginAndAlign(Relative.RIGHT));

        Container boardWrapper = new Container()
                .setSize(new V3(boardSize, boardSize))
                .setOriginAndAlign(Relative.CENTER);
        boardWrapper.addChild(board);

        statusText = new Text()
                .setScale(0.9D)
                .setColor(new Color(settings.getTextColor()));

        getRootElement()
                .setSpacing(14)
                .addChild(header, boardWrapper, statusText);

        refreshAll();
    }

    private void onCellClick(int x, int y) {
        if (state == null || !state.isYourTurn() || state.isBotThinking()) {
            return;
        }

        if (state.getGrid()[y][x] != 0) {
            return;
        }

        sendAction(x, y);
    }

    /**
     * Применяет состояние, полученное с сервера.
     * Вся игровая логика, включая ходы бота, выполняется на сервере
     */
    public void onState(TicTacToeStateDto newState) {
        state = newState;

        refreshBoard();
        refreshStatus();

        if (newState.getResultEnum() == null) {
            gameOverModal.hide();
            return;
        }

        TicTacToeResult result = newState.getResultEnum();
        if (result == TicTacToeResult.PLAYER_WIN) {
            gameOverModal.show("Победа!", "§7Вы обыграли бота", this::restart);
        } else if (result == TicTacToeResult.BOT_WIN) {
            gameOverModal.show("Поражение", "§7Бот оказался сильнее", this::restart);
        } else {
            gameOverModal.show("Ничья", "§7Силы равны", this::restart);
        }
    }

    private void sendAction(int x, int y) {
        ModTransfer transfer = new ModTransfer()
                .writeByte(AddonsProtocolVersion.ACTION_TIC_TAC_TOE_MENU)
                .writeByte((byte) 1)
                .writeInt(x)
                .writeInt(y);
        getMenuManager().getWada().getChannelManager().send(WadaChannel.ACTION_TIC_TAC_TOE_MENU, transfer);
    }

    private void restart() {
        state = null;
        botThinkingHintShown = false;
        gameOverModal.hide();

        int[][] emptyGrid = new int[settings.getGridSize()][settings.getGridSize()];
        board.update(emptyGrid);
        statusText.setValue("");

        ModTransfer transfer = new ModTransfer()
                .writeByte(AddonsProtocolVersion.ACTION_TIC_TAC_TOE_MENU)
                .writeByte((byte) 2);
        getMenuManager().getWada().getChannelManager().send(WadaChannel.ACTION_TIC_TAC_TOE_MENU, transfer);
    }

    private void refreshBoard() {
        if (state != null) {
            board.update(state.getGrid());
        }
    }

    private void refreshStatus() {
        if (state.isBotThinking()) {
            if (!botThinkingHintShown) {
                botThinkingHintShown = true;
                statusText.setValue("§7Бот думает...");
            }
            return;
        }
        botThinkingHintShown = false;
        showYourTurnHint();
    }

    private void refreshAll() {
        showYourTurnHint();
    }

    private void showYourTurnHint() {
        if (settings.isEndless()) {
            statusText.setValue("§7Ваш ход §f- поставьте X, самая старая метка исчезнет");
        } else {
            statusText.setValue("§7Ваш ход §f- поставьте X в свободную клетку");
        }
    }

    @Override
    public void open() {
        restart();
        super.open();
    }

}
