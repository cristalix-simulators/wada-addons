package dev.matswuuu.wada.menu.minesweeper;

import dev.matswuuu.wada.AddonsProtocolVersion;
import dev.matswuuu.wada.WadaChannel;
import dev.matswuuu.wada.menu.MenuManager;
import dev.matswuuu.wada.menu.data.AbstractMenu;
import dev.matswuuu.wada.menu.minesweeper.data.MinesweeperSettings;
import dev.matswuuu.wada.menu.minesweeper.data.MinesweeperStateDto;
import dev.matswuuu.wada.menu.minesweeper.element.CellElement;
import dev.matswuuu.wada.menu.minesweeper.element.MineBoardElement;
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
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.transfer.ModTransfer;

public class MinesweeperMenu extends AbstractMenu<VerticalLayout> {

    final MinesweeperMenuManager manager;
    final MinesweeperSettings settings;

    final MineBoardElement board;
    final Text minesValueText;
    final Text timeValueText;

    private final GameOverModal gameOverModal = new GameOverModal();

    private MinesweeperStateDto state;

    /**
     * Локальная интерполяция таймера между состояниями сервера
     */
    private long elapsedSyncMillis;
    private int elapsedSyncSeconds;

    public MinesweeperMenu(MenuManager menuManager, MinesweeperMenuManager manager, MinesweeperSettings settings) {
        super(new VerticalLayout(), menuManager);
        this.manager = manager;
        this.settings = settings;

        board = new MineBoardElement(settings, new CellCallback());
        double boardSize = board.getSize().getX();

        setOpenAnimation(true);
        setCloseAnimation(true);

        addModal(gameOverModal)
                .setModalAlpha(0.62D)
                .setHasImageBackground(true);

        // Шапка: название, счетчик мин, время, кнопка перезапуска
        Text titleText = new Text(settings.getTitle())
                .setScale(1.6D)
                .setColor(new Color(settings.getTitleColor()));

        minesValueText = new Text();
        CarvedRectangle minesBox = new CarvedRectangle()
                .setSize(new V3(110, 44))
                .setColor(Palette.GRAY_DARK_62)
                .addChild(minesValueText);

        timeValueText = new Text();
        CarvedRectangle timeBox = new CarvedRectangle()
                .setSize(new V3(110, 44))
                .setColor(Palette.GRAY_DARK_62)
                .addChild(timeValueText);

        Button restartButton = new Button("Заново", ButtonColor.GREEN)
                .setSize(new V3(100, 44));
        restartButton.registerEvent(ButtonLeftActionEvent.class, event -> restart());

        Container header = new Container()
                .setSize(new V3(boardSize, 52))
                .setOriginAndAlign(Relative.CENTER);
        header.addChild(titleText.setPos(new V3(8, 0)).setOriginAndAlign(Relative.LEFT));
        header.addChild(timeBox.setPos(new V3(-8, 0)).setOriginAndAlign(Relative.RIGHT));
        header.addChild(minesBox.setPos(new V3(-128, 0)).setOriginAndAlign(Relative.RIGHT));
        header.addChild(restartButton.setPos(new V3(-258, 0)).setOriginAndAlign(Relative.RIGHT));

        // Оверлей поверх поля заменен модальным окном окончания партии
        Container boardWrapper = new Container()
                .setSize(board.getSize())
                .setOriginAndAlign(Relative.CENTER);
        boardWrapper.addChild(board);

        Text hint = new Text("§7ЛКМ — открыть ячейку, ПКМ — установить флажок")
                .setOriginAndAlign(Relative.CENTER)
                .setScale(0.9D);

        getRootElement()
                .setSpacing(14)
                .addChild(header, boardWrapper, hint);

        refreshCounters();
    }

    /**
     * Применяет состояние, полученное с сервера. Вся логика, включая
     * расстановку мин, выполняется на сервере: мины передаются только после
     * конца партии
     */
    public void onState(MinesweeperStateDto newState) {
        state = newState;
        elapsedSyncSeconds = newState.getElapsedSeconds();
        elapsedSyncMillis = System.currentTimeMillis();

        refreshBoard();
        refreshCounters();

        if (newState.getStatusEnum() == null) {
            return;
        }

        switch (newState.getStatusEnum()) {
            case WON:
                gameOverModal.show("Победа!", "§7Время: §f" + formatTime(newState.getElapsedSeconds()),
                        this::restart);
                break;
            case LOST:
                gameOverModal.show("Игра окончена", "§7Вы наткнулись на мину", this::restart);
                break;
            default:
                gameOverModal.hide();
                break;
        }
    }

    private void sendAction(byte action, int x, int y) {
        ModTransfer transfer = new ModTransfer()
                .writeByte(AddonsProtocolVersion.ACTION_MINESWEEPER_MENU)
                .writeByte(action)
                .writeInt(x)
                .writeInt(y);
        getMenuManager().getWada().getChannelManager().send(WadaChannel.ACTION_MINESWEEPER_MENU, transfer);
    }

    private void restart() {
        gameOverModal.hide();
        ModTransfer transfer = new ModTransfer()
                .writeByte(AddonsProtocolVersion.ACTION_MINESWEEPER_MENU)
                .writeByte((byte) 3);
        getMenuManager().getWada().getChannelManager().send(WadaChannel.ACTION_MINESWEEPER_MENU, transfer);
    }

    private void refreshBoard() {
        if (state != null) {
            board.update(state);
        }
    }

    private int countFlags() {
        if (state == null) {
            return 0;
        }
        int flags = 0;
        for (int[] row : state.getCells()) {
            for (int value : row) {
                if (value == MinesweeperStateDto.FLAGGED || value == MinesweeperStateDto.WRONG_FLAG) {
                    flags++;
                }
            }
        }
        return flags;
    }

    private int getElapsedSeconds() {
        if (state == null || elapsedSyncMillis == 0L) {
            return 0;
        }
        if (state.getStatus() != 0) {
            // Партия окончена - время зафиксировано сервером
            return elapsedSyncSeconds;
        }
        long passed = (System.currentTimeMillis() - elapsedSyncMillis) / 1000L;
        return elapsedSyncSeconds + (int) passed;
    }

    private void refreshCounters() {
        int remainingMines = Math.max(settings.getMinesCount() - countFlags(), 0);
        minesValueText.setValue("§7Мины§r\n§f" + remainingMines);
        updateTime();
    }

    private void updateTime() {
        timeValueText.setValue("§7Время§r\n§f" + formatTime(getElapsedSeconds()));
    }

    private static String formatTime(int totalSeconds) {
        return (totalSeconds / 60) + ":" + String.format("%02d", totalSeconds % 60);
    }

    @Override
    public void open() {
        state = null;
        elapsedSyncMillis = 0L;
        elapsedSyncSeconds = 0;
        gameOverModal.hide();
        super.open();
    }

    @Override
    public void drawScreen(Screen screen, int mouseX, int mouseY, float partialTicks) {
        updateTime();
        super.drawScreen(screen, mouseX, mouseY, partialTicks);
    }

    private class CellCallback implements CellElement.CellCallback {

        @Override
        public void onReveal(int x, int y) {
            if (state == null || state.getStatus() != 0) {
                return;
            }
            sendAction((byte) 1, x, y);
        }

        @Override
        public void onToggleFlag(int x, int y) {
            if (state == null || state.getStatus() != 0) {
                return;
            }
            sendAction((byte) 2, x, y);
        }

    }

}
