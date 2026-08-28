package dev.matswuuu.wada.menu.checkers;

import dev.matswuuu.wada.AddonsProtocolVersion;
import dev.matswuuu.wada.WadaChannel;
import dev.matswuuu.wada.menu.MenuManager;
import dev.matswuuu.wada.menu.checkers.data.CheckersResult;
import dev.matswuuu.wada.menu.checkers.data.CheckersSettings;
import dev.matswuuu.wada.menu.checkers.data.CheckersStateDto;
import dev.matswuuu.wada.menu.checkers.element.BoardElement;
import dev.matswuuu.wada.menu.data.AbstractMenu;
import dev.matswuuu.wada.menu.modal.GameOverModal;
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

import java.util.ArrayList;
import java.util.List;

public class CheckersMenu extends AbstractMenu<VerticalLayout> implements BoardElement.ClickHandler {

    final CheckersMenuManager manager;
    final CheckersSettings settings;

    final BoardElement board;
    final Text capturedValueText;
    final Text statusText;

    private final GameOverModal gameOverModal = new GameOverModal();

    private CheckersStateDto state;

    private int selectedX = -1;
    private int selectedY = -1;

    public CheckersMenu(MenuManager menuManager, CheckersMenuManager manager, CheckersSettings settings) {
        super(new VerticalLayout(), menuManager);
        this.manager = manager;
        this.settings = settings;

        board = new BoardElement(this, settings);
        double boardSize = board.getSize().getX();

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

        // Оверлей поверх поля заменен модальным окном окончания партии
        Container boardWrapper = new Container()
                .setSize(new V3(boardSize, boardSize))
                .setOriginAndAlign(Relative.CENTER);
        boardWrapper.addChild(board);

        capturedValueText = new Text();
        statusText = new Text()
                .setScale(0.9D)
                .setColor(new Color(settings.getTextColor()));

        getRootElement()
                .setSpacing(14)
                .addChild(header, boardWrapper, capturedValueText, statusText);

        showHint();
    }

    /**
     * Применяет состояние, полученное с сервера.
     * Логика игры и серии взятий бота приходят готовыми - мод только отображает
     */
    public void onState(CheckersStateDto newState) {
        state = newState;

        refreshBoard();
        refreshCaptured();

        if (newState.isMidChain() && isPlayersTurn()) {
            // Серия взятий продолжается с новой клетки
            selectPiece(newState.getChainX(), newState.getChainY());
            statusText.setValue("§eЕсть ещё взятие - продолжайте бой!");
            return;
        }

        if (newState.isBotThinking()) {
            deselect();
            statusText.setValue("§7Бот думает...");
            return;
        }

        if (newState.isGameOver()) {
            deselect();
            checkGameEnd();
            return;
        }

        deselect();
        showHint();
    }

    private boolean hasState() {
        return state != null;
    }

    private boolean isPlayersTurn() {
        return hasState() && !state.isBotThinking();
    }

    private boolean canAct() {
        return hasState() && !state.isGameOver() && !state.isBotThinking();
    }

    @Override
    public void onCellClick(int x, int y) {
        if (!canAct() || state.isMidChain()) {
            return;
        }

        // Клик по подсвеченной клетке - отправляем хоп на сервер
        if (isSomethingSelected()) {
            for (int[] destination : getSelectedDestinations()) {
                if (destination[0] == x && destination[1] == y) {
                    sendHop(selectedX, selectedY, x, y);
                    return;
                }
            }
        }

        // Клик по своей шашке - выбираем её
        for (int[] piece : state.getMovablePieces()) {
            if (piece[0] == x && piece[1] == y) {
                selectPiece(x, y);
                return;
            }
        }

        deselect();
    }

    /**
     * Назначения выбранной шашки: {x, y}
     */
    private List<int[]> getSelectedDestinations() {
        List<int[]> destinations = new ArrayList<>();
        for (int[] move : state.getDestinations()) {
            if (move[0] == selectedX && move[1] == selectedY) {
                destinations.add(new int[]{move[2], move[3]});
            }
        }
        return destinations;
    }

    private void sendHop(int fromX, int fromY, int toX, int toY) {
        ModTransfer transfer = new ModTransfer()
                .writeByte(AddonsProtocolVersion.ACTION_CHECKERS_MENU)
                .writeByte((byte) 1)
                .writeInt(fromX)
                .writeInt(fromY)
                .writeInt(toX)
                .writeInt(toY);
        getMenuManager().getWada().getChannelManager().send(WadaChannel.ACTION_CHECKERS_MENU, transfer);
    }

    private void restart() {
        state = null;
        deselect();
        gameOverModal.hide();
        showHint();

        ModTransfer transfer = new ModTransfer()
                .writeByte(AddonsProtocolVersion.ACTION_CHECKERS_MENU)
                .writeByte((byte) 2);
        getMenuManager().getWada().getChannelManager().send(WadaChannel.ACTION_CHECKERS_MENU, transfer);
    }

    private void selectPiece(int x, int y) {
        if (selectedX == x && selectedY == y) {
            deselect();
            return;
        }
        selectedX = x;
        selectedY = y;
        refreshHighlights();
    }

    private void deselect() {
        selectedX = -1;
        selectedY = -1;
        refreshHighlights();
    }

    private boolean isSomethingSelected() {
        return selectedX >= 0;
    }

    private void checkGameEnd() {
        if (!hasState() || !state.isGameOver()) {
            return;
        }

        CheckersResult result = state.getResultEnum();
        if (result == CheckersResult.WHITE_WIN) {
            gameOverModal.show("Победа!", "§7Вы обыграли бота", this::restart);
        } else if (result == CheckersResult.BLACK_WIN) {
            gameOverModal.show("Поражение", "§7Бот оказался сильнее", this::restart);
        } else {
            gameOverModal.show("Ничья", "§7Силы равны", this::restart);
        }
    }

    private void refreshBoard() {
        if (hasState()) {
            board.update(state.getGrid());
        }
    }

    private void refreshHighlights() {
        board.clearHighlights();
        if (!hasState() || !isSomethingSelected()) {
            return;
        }
        board.showSelected(selectedX, selectedY);
        board.showDestinations(getSelectedDestinations());
    }

    private void refreshCaptured() {
        if (!hasState()) {
            capturedValueText.setValue("");
            return;
        }
        capturedValueText.setValue("§7Взято: §f" + state.getCapturedByPlayer()
                + " §8| §7Потеряно: §f" + state.getLostByPlayer());
    }

    private void showHint() {
        statusText.setValue("§7Кликните по своей шашке, затем по подсвеченной клетке");
    }

    @Override
    public void open() {
        restart();
        super.open();
    }

}
