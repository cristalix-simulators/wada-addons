package dev.matswuuu.wada.menu.gamechess;

import dev.matswuuu.wada.AddonsProtocolVersion;
import dev.matswuuu.wada.WadaChannel;
import dev.matswuuu.wada.menu.MenuManager;
import dev.matswuuu.wada.menu.data.AbstractMenu;
import dev.matswuuu.wada.menu.gamechess.data.ChessColor;
import dev.matswuuu.wada.menu.gamechess.data.GameChessOverReason;
import dev.matswuuu.wada.menu.gamechess.data.GameChessResult;
import dev.matswuuu.wada.menu.gamechess.data.GameChessSettings;
import dev.matswuuu.wada.menu.gamechess.data.GameChessStateDto;
import dev.matswuuu.wada.menu.gamechess.data.GameChessStatus;
import dev.matswuuu.wada.menu.gamechess.data.Move;
import dev.matswuuu.wada.menu.gamechess.data.Pieces;
import dev.matswuuu.wada.menu.gamechess.element.ChessBoardElement;
import dev.matswuuu.wada.menu.modal.GameOverModal;
import dev.matswuuu.wada.util.ImageUtil;
import dev.xdark.clientapi.resource.ResourceLocation;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Rectangle;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.transfer.ModTransfer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GameChessMenu extends AbstractMenu<VerticalLayout> {

    private static final int[] PIECE_UNITS = {0, 1, 3, 3, 5, 9, 0};

    final GameChessMenuManager manager;
    final GameChessSettings settings;

    final ChessBoardElement board;
    final Text statusValueText;

    final Container startOverlay;
    final Container promotionOverlay;

    private final GameOverModal gameOverModal = new GameOverModal();

    private ResourceLocation piecesTexture;

    private GameChessStateDto state;

    private boolean playerTurnShown;
    private int selectedSquare = -1;
    private List<Move> selectedTargets = Collections.emptyList();
    private int pendingPromotionFrom = -1;
    private int pendingPromotionTo = -1;

    public GameChessMenu(MenuManager menuManager, GameChessMenuManager manager, GameChessSettings settings) {
        super(new VerticalLayout(), menuManager);
        this.manager = manager;
        this.settings = settings;

        board = new ChessBoardElement(this::onSquareClick, settings);
        double boardSize = ChessBoardElement.BOARD_SIZE;

        setOpenAnimation(true);
        setCloseAnimation(true);

        addModal(gameOverModal)
                .setModalAlpha(0.62D)
                .setHasImageBackground(true);

        Text titleText = new Text(settings.getTitle())
                .setScale(1.6D)
                .setColor(new Color(settings.getTextColor()));

        statusValueText = new Text()
                .setOriginAndAlign(Relative.CENTER)
                .setScale(1.15D);

        Button restartButton = new Button("Заново", ButtonColor.GREEN)
                .setSize(new V3(100, 44));
        restartButton.registerEvent(ButtonLeftActionEvent.class, event -> restartSameColor());

        Container header = new Container()
                .setSize(new V3(boardSize, 52))
                .setOriginAndAlign(Relative.CENTER);
        header.addChild(titleText.setPos(new V3(8, 0)).setOriginAndAlign(Relative.LEFT));
        header.addChild(statusValueText.setPos(new V3(-60, 0)).setOriginAndAlign(Relative.CENTER));
        header.addChild(restartButton.setPos(new V3(-8, 0)).setOriginAndAlign(Relative.RIGHT));

        startOverlay = buildStartOverlay();
        promotionOverlay = buildPromotionOverlay();

        Container boardWrapper = new Container()
                .setSize(new V3(boardSize, boardSize))
                .setOriginAndAlign(Relative.CENTER);
        boardWrapper.addChild(board);
        boardWrapper.addChild(startOverlay);
        boardWrapper.addChild(promotionOverlay);

        Text hint = new Text("§7Клик по фигуре — подсветка ходов, клик по подсвеченной клетке — ход")
                .setOriginAndAlign(Relative.CENTER)
                .setScale(0.9D);

        getRootElement()
                .setSpacing(14)
                .addChild(header, boardWrapper, hint);

        ImageUtil.getResourceLocation(settings.getPieceTextureUrl())
                .thenAccept(location -> {
                    piecesTexture = location;
                    board.setTexture(location);
                    Enginex.getMinecraft().execute(this::refreshBoard);
                });
    }

    private Container buildStartOverlay() {
        double boardSize = ChessBoardElement.BOARD_SIZE;

        Rectangle background = new Rectangle()
                .setSize(new V3(boardSize, boardSize))
                .setColor(Palette.WHITE.alpha(0.7D));

        Text title = new Text("Шахматы")
                .setPos(new V3(0, -60))
                .setOriginAndAlign(Relative.CENTER)
                .setScale(2.0D)
                .setColor(new Color(settings.getTextColor()));

        Text subtitle = new Text("Выберите цвет фигур")
                .setPos(new V3(0, -14))
                .setOriginAndAlign(Relative.CENTER)
                .setScale(1.2D);

        Button whiteButton = new Button("Белыми", ButtonColor.GREEN)
                .setPos(new V3(-80, 44))
                .setOriginAndAlign(Relative.CENTER)
                .setSize(new V3(140, 44));
        whiteButton.registerEvent(ButtonLeftActionEvent.class, event -> chooseColor(ChessColor.WHITE));

        Button blackButton = new Button("Чёрными", ButtonColor.GREEN)
                .setPos(new V3(80, 44))
                .setOriginAndAlign(Relative.CENTER)
                .setSize(new V3(140, 44));
        blackButton.registerEvent(ButtonLeftActionEvent.class, event -> chooseColor(ChessColor.BLACK));

        return new Container()
                .setSize(new V3(boardSize, boardSize))
                .setEnabled(false)
                .addChild(background, title, subtitle, whiteButton, blackButton);
    }

    private Container buildPromotionOverlay() {
        double boardSize = ChessBoardElement.BOARD_SIZE;

        Rectangle background = new Rectangle()
                .setSize(new V3(boardSize, boardSize))
                .setColor(Palette.WHITE.alpha(0.7D));

        Text title = new Text("Превращение пешки")
                .setPos(new V3(0, -30))
                .setOriginAndAlign(Relative.CENTER)
                .setScale(1.6D)
                .setColor(new Color(settings.getTextColor()));

        Container overlay = new Container()
                .setSize(new V3(boardSize, boardSize))
                .setEnabled(false)
                .addChild(background, title);

        int[] types = {Pieces.QUEEN, Pieces.ROOK, Pieces.BISHOP, Pieces.KNIGHT};
        String[] names = {"Ферзь", "Ладья", "Слон", "Конь"};
        for (int i = 0; i < types.length; i++) {
            int promotionType = types[i];
            Button button = new Button(names[i], ButtonColor.ORANGE)
                    .setPos(new V3((i - 1.5D) * 130D, 28))
                    .setOriginAndAlign(Relative.CENTER)
                    .setSize(new V3(110, 44));
            button.registerEvent(ButtonLeftActionEvent.class, event -> choosePromotion(promotionType));
            overlay.addChild(button);
        }
        return overlay;
    }

    /**
     * Применяет состояние, полученное с сервера.
     * Ходы бота и статус партии приходят готовыми - мод только отображает
     */
    public void onState(GameChessStateDto newState) {
        state = newState;

        clearSelection();
        hideOverlays();

        if (!newState.isStarted()) {
            startOverlay.setEnabled(true);
            updateStatusPlain("");
            refreshBoard();
            return;
        }

        if (newState.getCheckSquare() >= 0 && newState.getStatusEnum() == GameChessStatus.CHECKMATE
                || newState.getStatusEnum() != GameChessStatus.ONGOING) {
            finishGame(newState);
            refreshBoard();
            return;
        }

        if (newState.isBotThinking()) {
            playerTurnShown = false;
            updateStatusPlain("Ход бота…");
            refreshBoard();
            return;
        }

        if (isPlayersTurn()) {
            if (!playerTurnShown) {
                playerTurnShown = true;
                updateTurnStatus(newState.getCheckSquare() >= 0);
            }
        } else {
            playerTurnShown = false;
        }

        refreshBoard();
    }

    private void chooseColor(ChessColor color) {
        sendAction((byte) 1, color.ordinal());
        updateStatusPlain("Ход бота…");
    }

    private void restartSameColor() {
        sendAction((byte) 3);
    }

    private void onSquareClick(int square) {
        if (!hasState() || !state.isStarted() || state.isBotThinking()
                || pendingPromotionFrom != -1
                || state.getStatusEnum() != GameChessStatus.ONGOING
                || !isPlayersTurn()) {
            return;
        }

        for (Move move : selectedTargets) {
            if (move.getTo() == square) {
                handleTargetMove(move);
                return;
            }
        }

        int piece = state.getBoard()[square];
        if (piece != Pieces.EMPTY && Pieces.colorOf(piece) == state.getPlayerColor()) {
            selectedSquare = square;

            List<Move> targets = new ArrayList<>();
            for (int[] move : state.getLegalMoves()) {
                if (move[0] == square) {
                    targets.add(new Move(move[0], move[1], move[2]));
                }
            }
            selectedTargets = targets;
        } else {
            clearSelection();
        }
        refreshBoard();
    }

    private void handleTargetMove(Move target) {
        // На клетке превращения несколько вариантов - показываем выбор фигуры
        int promotions = 0;
        for (Move move : selectedTargets) {
            if (move.getTo() == target.getTo()) {
                promotions++;
            }
        }

        if (promotions > 1) {
            pendingPromotionFrom = target.getFrom();
            pendingPromotionTo = target.getTo();
            promotionOverlay.setEnabled(true);
            return;
        }

        sendMove(target.getFrom(), target.getTo(), 0);
    }

    private void choosePromotion(int type) {
        if (pendingPromotionFrom == -1) {
            return;
        }
        int from = pendingPromotionFrom;
        int to = pendingPromotionTo;
        pendingPromotionFrom = -1;
        pendingPromotionTo = -1;
        promotionOverlay.setEnabled(false);

        sendMove(from, to, type);
    }

    private void sendMove(int from, int to, int promotion) {
        clearSelection();

        ModTransfer transfer = new ModTransfer()
                .writeByte(AddonsProtocolVersion.ACTION_GAME_CHESS_MENU)
                .writeByte((byte) 2)
                .writeInt(from)
                .writeInt(to)
                .writeInt(promotion);
        getMenuManager().getWada().getChannelManager().send(WadaChannel.ACTION_GAME_CHESS_MENU, transfer);
    }

    private void sendAction(byte action) {
        ModTransfer transfer = new ModTransfer()
                .writeByte(AddonsProtocolVersion.ACTION_GAME_CHESS_MENU)
                .writeByte(action);
        getMenuManager().getWada().getChannelManager().send(WadaChannel.ACTION_GAME_CHESS_MENU, transfer);
    }

    private void sendAction(byte action, int argument) {
        ModTransfer transfer = new ModTransfer()
                .writeByte(AddonsProtocolVersion.ACTION_GAME_CHESS_MENU)
                .writeByte(action)
                .writeByte((byte) argument);
        getMenuManager().getWada().getChannelManager().send(WadaChannel.ACTION_GAME_CHESS_MENU, transfer);
    }

    private boolean hasState() {
        return state != null;
    }

    private boolean isPlayersTurn() {
        return hasState() && state.getPlayerColor() >= 0 && state.getSideToMove() == state.getPlayerColor();
    }

    private void finishGame(GameChessStateDto state) {
        GameChessStatus status = state.getStatusEnum();

        GameChessResult result;
        switch (status) {
            case CHECKMATE: {
                boolean winnerIsWhite = state.getSideToMove() != Pieces.WHITE;
                result = winnerIsWhite == (state.getPlayerColor() == Pieces.WHITE)
                        ? GameChessResult.WIN : GameChessResult.LOSE;
                break;
            }
            case STALEMATE:
            case INSUFFICIENT_MATERIAL:
                result = GameChessResult.DRAW;
                break;
            default:
                return;
        }

        String title;
        switch (result) {
            case WIN:
                title = "§2Победа!";
                break;
            case LOSE:
                title = "§4Поражение";
                break;
            default:
                title = "§6Ничья";
                break;
        }

        String subtitle;
        switch (status) {
            case CHECKMATE:
                subtitle = result == GameChessResult.DRAW ? "§7Пат" : "§7Мат";
                break;
            case INSUFFICIENT_MATERIAL:
                subtitle = "§7Недостаточно материала";
                break;
            default:
                subtitle = "";
                break;
        }

        gameOverModal.show(title, subtitle, this::restartSameColor);
        updateStatusPlain("");
    }

    private void refreshBoard() {
        if (!hasState()) {
            board.render(new int[64], -1, null, -1, Collections.emptyList());
            return;
        }

        int[] boardArray = new int[64];
        for (int i = 0; i < 64; i++) {
            boardArray[i] = state.getBoard()[i];
        }

        Move lastMove = state.getLastMoveFrom() >= 0 ? new Move(state.getLastMoveFrom(), state.getLastMoveTo()) : null;

        boolean interactive = isPlayersTurn() && !state.isBotThinking()
                && state.getStatusEnum() == GameChessStatus.ONGOING;

        board.render(boardArray,
                selectedSquare,
                lastMove,
                state.getCheckSquare(),
                interactive ? selectedTargets : Collections.emptyList());
    }

    private void renderCurrentPosition() {
        refreshBoard();
    }

    private void clearSelection() {
        selectedSquare = -1;
        selectedTargets = Collections.emptyList();
    }

    private void hideOverlays() {
        startOverlay.setEnabled(false);
        promotionOverlay.setEnabled(false);
    }

    private void updateTurnStatus(boolean inCheck) {
        updateStatus((inCheck ? "§cШах! " : "") + materialSuffix());
    }

    private void updateStatus(String text) {
        statusValueText.setValue("§fВаш ход\n§7" + text.trim());
    }

    private void updateStatusPlain(String text) {
        statusValueText.setValue(text.isEmpty() ? "" : text + "\n" + materialSuffix());
    }

    private String materialSuffix() {
        if (!hasState()) {
            return "";
        }
        int diff = 0;
        byte[] boardArray = state.getBoard();
        for (int s = 0; s < 64; s++) {
            int piece = boardArray[s];
            if (piece == Pieces.EMPTY) continue;
            int value = PIECE_UNITS[Pieces.typeOf(piece)];
            diff += Pieces.colorOf(piece) == Pieces.WHITE ? value : -value;
        }
        if (diff == 0) {
            return "Материал равный";
        }
        boolean leadingIsWhite = diff > 0;
        boolean playerIsWhite = state.getPlayerColor() == Pieces.WHITE;
        boolean playerLeads = leadingIsWhite == playerIsWhite;
        return "Материал: §f+" + Math.abs(diff) + "§7 " + (playerLeads ? "в вашу пользу" : "у бота");
    }

}
