package dev.matswuuu.wada.menu.tictactoe;

import dev.matswuuu.wada.AddonsProtocolVersion;
import dev.matswuuu.wada.WadaAddons;
import dev.matswuuu.wada.WadaChannel;
import dev.matswuuu.wada.event.tictactoe.PlayerGameOverTicTacToeEvent;
import dev.matswuuu.wada.menu.tictactoe.data.TicTacToeResult;
import dev.matswuuu.wada.menu.tictactoe.data.TicTacToeSettings;
import dev.matswuuu.wada.menu.tictactoe.data.TicTacToeStateDto;
import dev.matswuuu.wada.menu.tictactoe.logic.TicTacToeBot;
import dev.matswuuu.wada.menu.tictactoe.logic.TicTacToeEngine;
import gg.cristalix.wada.transfer.ModTransfer;
import gg.cristalix.wada.Wada;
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

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class TicTacToeMenuModule implements ITicTacToeMenuModule, Listener {

    private static final byte ACTION_PLACE = 1;
    private static final byte ACTION_RESTART = 2;

    /**
     * Косметическая задержка хода бота
     */
    private static final long BOT_THINK_DELAY_TICKS = 8L;

    /**
     * Игроки, которым уже отправлены настройки меню
     */
    private final Set<UUID> playersWithSettings = new HashSet<>();

    /**
     * Активные игры игроков
     */
    private final Map<UUID, Session> games = new HashMap<>();

    private TicTacToeSettings settings;

    public TicTacToeMenuModule() {
        WadaAddons.registerBukkitEvents(this);
        WadaAddons.registerWadaChannel(WadaChannel.ACTION_TIC_TAC_TOE_MENU, this::handleAction);
    }

    @Override
    public void setSettings(@Nullable TicTacToeSettings settings) {
        this.settings = settings;
    }

    @Override
    public @Nullable TicTacToeSettings getSettings() {
        return settings;
    }

    @SneakyThrows
    @Override
    public void sendSettings(@NotNull TicTacToeSettings settings, @NotNull Player... players) {
        for (Player player : players) {
            playersWithSettings.add(player.getUniqueId());
        }

        new ModTransfer()
                .writeByte(AddonsProtocolVersion.SETTINGS_TIC_TAC_TOE_MENU)
                .writeJson(settings)
                .send(WadaChannel.PREFIX + WadaChannel.SETTINGS_TIC_TAC_TOE_MENU, players);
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
            games.put(player.getUniqueId(), new Session(settings));
        }

        new ModTransfer()
                .writeByte(AddonsProtocolVersion.OPEN_TIC_TAC_TOE_MENU)
                .send(WadaChannel.PREFIX + WadaChannel.OPEN_TIC_TAC_TOE_MENU, players);

        for (Player player : players) {
            sendState(player, games.get(player.getUniqueId()));
        }
    }

    private void handleAction(Player player, ModTransfer data) {
        byte protocolVersion = data.readByte();
        if (protocolVersion != AddonsProtocolVersion.ACTION_TIC_TAC_TOE_MENU) {
            return;
        }

        Session session = games.get(player.getUniqueId());
        if (session == null || settings == null) {
            return;
        }

        byte action = data.readByte();
        if (action == ACTION_PLACE) {
            handlePlace(player, session, data);
        } else if (action == ACTION_RESTART) {
            cancelBotTask(session);
            session.reset(settings);
            sendState(player, session);
        }
    }

    private void handlePlace(Player player, Session session, ModTransfer data) {
        if (!session.engine.isPlayerTurn()) {
            return;
        }

        int x = data.readInt();
        int y = data.readInt();
        if (!session.engine.placePlayerMark(x, y)) {
            return;
        }

        if (session.engine.isGameOver()) {
            sendState(player, session);
            checkGameEnd(player, session);
            return;
        }

        scheduleBotMove(player, session);
    }

    private void scheduleBotMove(Player player, Session session) {
        session.botThinking = true;
        sendState(player, session);

        session.botTask = Bukkit.getScheduler().runTaskLater(Wada.get().getBukkitPlugin(), () -> {
            session.botTask = null;
            if (games.get(player.getUniqueId()) != session || session.engine.isGameOver()) {
                return;
            }

            session.botThinking = false;
            int[] move = TicTacToeBot.findMove(session.engine, settings.getDifficulty());
            if (move != null) {
                session.engine.placeBotMark(move[0], move[1]);
            }

            sendState(player, session);
            checkGameEnd(player, session);
        }, BOT_THINK_DELAY_TICKS);
    }

    private void checkGameEnd(Player player, Session session) {
        if (!session.engine.isGameOver() || session.resultSent) {
            return;
        }
        session.resultSent = true;

        TicTacToeResult result = session.engine.getResult();
        new PlayerGameOverTicTacToeEvent(player,
                result == TicTacToeResult.PLAYER_WIN,
                result == TicTacToeResult.DRAW,
                session.engine.getPlayerMoves()).callEvent();
    }

    private void sendState(Player player, Session session) {
        TicTacToeEngine engine = session.engine;
        new ModTransfer()
                .writeByte(AddonsProtocolVersion.STATE_TIC_TAC_TOE_MENU)
                .writeJson(new TicTacToeStateDto(engine.getGrid(), engine.isPlayerTurn(),
                        session.botThinking, resultOrdinal(engine)))
                .send(WadaChannel.PREFIX + WadaChannel.STATE_TIC_TAC_TOE_MENU, player);
    }

    private static int resultOrdinal(TicTacToeEngine engine) {
        return engine.isGameOver() && engine.getResult() != null ? engine.getResult().ordinal() : -1;
    }

    private void cancelBotTask(Session session) {
        if (session.botTask != null) {
            session.botTask.cancel();
            session.botTask = null;
        }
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
        if (session != null) {
            cancelBotTask(session);
        }
    }

    private static final class Session {

        TicTacToeEngine engine;
        BukkitTask botTask;
        boolean botThinking;
        boolean resultSent;

        Session(TicTacToeSettings settings) {
            engine = createEngine(settings);
        }

        void reset(TicTacToeSettings settings) {
            engine = createEngine(settings);
            botThinking = false;
            resultSent = false;
        }

        static TicTacToeEngine createEngine(TicTacToeSettings settings) {
            return new TicTacToeEngine(settings.getGridSize(), settings.getWinLength(),
                    settings.isEndless() ? settings.getWinLength() : 0);
        }

    }

}
