package dev.matswuuu.wada.menu.gamechess;

import dev.matswuuu.wada.AddonsProtocolVersion;
import dev.matswuuu.wada.WadaAddons;
import dev.matswuuu.wada.WadaChannel;
import dev.matswuuu.wada.event.gamechess.PlayerGameOverChessEvent;
import dev.matswuuu.wada.menu.gamechess.data.GameChessOverReason;
import dev.matswuuu.wada.menu.gamechess.data.GameChessResult;
import dev.matswuuu.wada.menu.gamechess.data.GameChessSettings;
import dev.matswuuu.wada.menu.gamechess.data.GameChessStateDto;
import dev.matswuuu.wada.menu.gamechess.data.GameChessStatus;
import dev.matswuuu.wada.menu.gamechess.data.Move;
import dev.matswuuu.wada.menu.gamechess.logic.ChessBot;
import dev.matswuuu.wada.menu.gamechess.logic.ChessEngine;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.transfer.ModTransfer;
import lombok.SneakyThrows;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerPostJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.scheduler.BukkitTask;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class GameChessMenuModule implements IGameChessMenuModule, Listener {

    private static final byte ACTION_CHOOSE_COLOR = 1;
    private static final byte ACTION_MOVE = 2;
    private static final byte ACTION_RESTART_SAME_COLOR = 3;
    private static final byte ACTION_RESTART_NEW_COLOR = 4;

    /**
     * Игроки, которым уже отправлены настройки меню
     */
    private final Set<UUID> playersWithSettings = new HashSet<>();

    /**
     * Активные игры игроков
     */
    private final Map<UUID, Session> games = new HashMap<>();

    private GameChessSettings settings;

    public GameChessMenuModule() {
        WadaAddons.registerBukkitEvents(this);
        WadaAddons.registerWadaChannel(WadaChannel.ACTION_GAME_CHESS_MENU, this::handleAction);
    }

    @Override
    public void setSettings(@Nullable GameChessSettings settings) {
        this.settings = settings;
    }

    @Override
    public @Nullable GameChessSettings getSettings() {
        return settings;
    }

    @SneakyThrows
    @Override
    public void sendSettings(@NotNull GameChessSettings settings, @NotNull Player... players) {
        for (Player player : players) {
            playersWithSettings.add(player.getUniqueId());
        }

        new ModTransfer()
                .writeByte(AddonsProtocolVersion.SETTINGS_GAME_CHESS_MENU)
                .writeJson(settings)
                .send(WadaChannel.PREFIX + WadaChannel.SETTINGS_GAME_CHESS_MENU, players);
    }

    @Override
    public void open(@NotNull Player... players) {
        if (settings != null) {
            for (Player player : players) {
                UUID playerId = player.getUniqueId();
                if (!playersWithSettings.contains(playerId)) {
                    sendSettings(settings, player);
                }
            }
        }

        for (Player player : players) {
            games.put(player.getUniqueId(), new Session());
        }

        new ModTransfer()
                .writeByte(AddonsProtocolVersion.OPEN_GAME_CHESS_MENU)
                .send(WadaChannel.PREFIX + WadaChannel.OPEN_GAME_CHESS_MENU, players);

        for (Player player : players) {
            sendState(player, games.get(player.getUniqueId()));
        }
    }

    private void handleAction(Player player, ModTransfer data) {
        byte protocolVersion = data.readByte();
        if (protocolVersion != AddonsProtocolVersion.ACTION_GAME_CHESS_MENU || settings == null) {
            return;
        }

        Session session = games.get(player.getUniqueId());
        if (session == null) {
            return;
        }

        byte action = data.readByte();
        switch (action) {
            case ACTION_CHOOSE_COLOR: {
                byte color = data.readByte();
                if (color < 0 || color > 1) {
                    return;
                }
                startGame(player, new Session(), color);
                break;
            }
            case ACTION_MOVE: {
                handleMove(player, session, data);
                break;
            }
            case ACTION_RESTART_SAME_COLOR: {
                if (session.playerColor >= 0) {
                    startGame(player, new Session(), session.playerColor);
                }
                break;
            }
            case ACTION_RESTART_NEW_COLOR: {
                games.put(player.getUniqueId(), new Session());
                sendState(player, games.get(player.getUniqueId()));
                break;
            }
            default:
                break;
        }
    }

    private void startGame(Player player, Session session, int playerColor) {
        session.playerColor = playerColor;
        session.started = true;
        session.bot = new ChessBot(session.engine, settings.getBotDepth());

        games.put(player.getUniqueId(), session);

        if (session.engine.sideToMove() != playerColor) {
            scheduleBotMove(player, session);
        } else {
            sendState(player, session);
        }
    }

    private void handleMove(Player player, Session session, ModTransfer data) {
        if (!session.started || session.botThinking
                || session.engine.getStatus() != GameChessStatus.ONGOING
                || session.engine.sideToMove() != session.playerColor) {
            return;
        }

        int from = data.readInt();
        int to = data.readInt();
        int promotion = data.readInt();

        Move match = null;
        for (Move move : session.engine.legalMovesFrom(from)) {
            if (move.getTo() == to && move.getPromotion() == promotion) {
                match = move;
                break;
            }
        }
        if (match == null) {
            return;
        }

        session.engine.makeMove(match);
        sendState(player, session);

        if (checkGameEnd(player, session)) {
            return;
        }

        if (session.engine.sideToMove() != session.playerColor) {
            scheduleBotMove(player, session);
        }
    }

    private void scheduleBotMove(Player player, Session session) {
        session.botThinking = true;
        session.searchGeneration++;

        long generation = session.searchGeneration;
        sendState(player, session);

        long delayTicks = Math.max(1L, settings.getMoveDelayMs() / 50L);

        session.botTask = Bukkit.getScheduler().runTaskLater(Wada.get().getBukkitPlugin(), () -> {
            session.botTask = null;
            if (games.get(player.getUniqueId()) != session || generation != session.searchGeneration) {
                return;
            }

            // Просчет вынесен из главного потока: поиск с квисценсей может занимать десятки миллисекунд.
            // Во время botThinking действия игрока отклоняются, поэтому состояние движка стабильно
            Bukkit.getScheduler().runTaskAsynchronously(Wada.get().getBukkitPlugin(), () -> {
                Move move = session.bot.findBestMove();
                Bukkit.getScheduler().runTask(Wada.get().getBukkitPlugin(), () -> {
                    if (games.get(player.getUniqueId()) != session
                            || generation != session.searchGeneration
                            || session.engine.getStatus() != GameChessStatus.ONGOING) {
                        return;
                    }

                    session.botThinking = false;
                    if (move != null) {
                        session.engine.makeMove(move);
                    }

                    sendState(player, session);
                    checkGameEnd(player, session);
                });
            });
        }, delayTicks);
    }

    private boolean checkGameEnd(Player player, Session session) {
        GameChessStatus status = session.engine.getStatus();
        if (status == GameChessStatus.ONGOING || session.resultSent) {
            return false;
        }
        session.resultSent = true;
        session.botThinking = false;

        GameChessResult result;
        GameChessOverReason reason;
        switch (status) {
            case CHECKMATE: {
                boolean winnerIsWhite = session.engine.sideToMove() != 0;
                result = winnerIsWhite == (session.playerColor == 0)
                        ? GameChessResult.WIN : GameChessResult.LOSE;
                reason = GameChessOverReason.CHECKMATE;
                break;
            }
            case STALEMATE: {
                result = GameChessResult.DRAW;
                reason = GameChessOverReason.STALEMATE;
                break;
            }
            default: {
                result = GameChessResult.DRAW;
                reason = GameChessOverReason.INSUFFICIENT_MATERIAL;
                break;
            }
        }

        new PlayerGameOverChessEvent(player, result, reason, (session.engine.getPlyCount() + 1) / 2).callEvent();
        return true;
    }

    private void sendState(Player player, Session session) {
        ChessEngine engine = session.engine;
        int side = engine.sideToMove();

        byte[] board = new byte[64];
        for (int i = 0; i < 64; i++) {
            board[i] = (byte) engine.getBoard()[i];
        }

        List<int[]> legalMoves = Collections.emptyList();
        if (session.started && engine.getStatus() == GameChessStatus.ONGOING
                && !session.botThinking && side == session.playerColor) {
            legalMoves = new ArrayList<>();
            for (Move move : engine.legalMoves()) {
                legalMoves.add(new int[]{move.getFrom(), move.getTo(), move.getPromotion()});
            }
        }

        int checkSquare = engine.inCheck(side) ? engine.kingSquare(side) : -1;
        Move lastMove = engine.getLastMove();

        new ModTransfer()
                .writeByte(AddonsProtocolVersion.STATE_GAME_CHESS_MENU)
                .writeJson(new GameChessStateDto(board, side, session.playerColor, session.started,
                        lastMove != null ? lastMove.getFrom() : -1,
                        lastMove != null ? lastMove.getTo() : -1,
                        checkSquare, legalMoves, engine.getStatus().ordinal(), session.botThinking))
                .send(WadaChannel.PREFIX + WadaChannel.STATE_GAME_CHESS_MENU, player);
    }

    @EventHandler
    public void onPlayerPostJoin(PlayerPostJoinEvent event) {
        if (settings != null) {
            sendSettings(settings, event.getPlayer());
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        UUID playerId = event.getPlayer().getUniqueId();
        playersWithSettings.remove(playerId);

        Session session = games.remove(playerId);
        if (session != null && session.botTask != null) {
            session.botTask.cancel();
        }
    }

    private static final class Session {

        final ChessEngine engine = new ChessEngine();
        ChessBot bot;

        int playerColor = -1;
        boolean started;
        boolean botThinking;
        boolean resultSent;
        BukkitTask botTask;
        long searchGeneration;

        Session() {
        }

    }

}
