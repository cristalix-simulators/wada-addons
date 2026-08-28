package dev.matswuuu.wada.menu.checkers;

import dev.matswuuu.wada.AddonsProtocolVersion;
import dev.matswuuu.wada.WadaAddons;
import dev.matswuuu.wada.WadaChannel;
import dev.matswuuu.wada.event.checkers.PlayerGameOverCheckersEvent;
import dev.matswuuu.wada.menu.checkers.data.CheckersResult;
import dev.matswuuu.wada.menu.checkers.data.CheckersSettings;
import dev.matswuuu.wada.menu.checkers.data.CheckersStateDto;
import dev.matswuuu.wada.menu.checkers.logic.CheckersEngine;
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
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class CheckersMenuModule implements ICheckersMenuModule, Listener {

    private static final byte ACTION_HOP = 1;
    private static final byte ACTION_RESTART = 2;

    /**
     * Косметическая задержка перед просчетом хода бота
     */
    private static final long BOT_THINK_DELAY_TICKS = 9L;

    /**
     * Пауза между прыжками в серии взятий бота
     */
    private static final long BOT_STEP_DELAY_TICKS = 6L;

    /**
     * Игроки, которым уже отправлены настройки меню
     */
    private final Set<UUID> playersWithSettings = new HashSet<>();

    /**
     * Активные игры игроков
     */
    private final Map<UUID, Session> games = new HashMap<>();

    private CheckersSettings settings;

    public CheckersMenuModule() {
        WadaAddons.registerBukkitEvents(this);
        WadaAddons.registerWadaChannel(WadaChannel.ACTION_CHECKERS_MENU, this::handleAction);
    }

    @Override
    public void setSettings(@Nullable CheckersSettings settings) {
        this.settings = settings;
    }

    @Override
    public @Nullable CheckersSettings getSettings() {
        return settings;
    }

    @SneakyThrows
    @Override
    public void sendSettings(@NotNull CheckersSettings settings, @NotNull Player... players) {
        for (Player player : players) {
            playersWithSettings.add(player.getUniqueId());
        }

        new ModTransfer()
                .writeByte(AddonsProtocolVersion.SETTINGS_CHECKERS_MENU)
                .writeJson(settings)
                .send(WadaChannel.PREFIX + WadaChannel.SETTINGS_CHECKERS_MENU, players);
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
                .writeByte(AddonsProtocolVersion.OPEN_CHECKERS_MENU)
                .send(WadaChannel.PREFIX + WadaChannel.OPEN_CHECKERS_MENU, players);

        for (Player player : players) {
            sendState(player, games.get(player.getUniqueId()));
        }
    }

    private void handleAction(Player player, ModTransfer data) {
        byte protocolVersion = data.readByte();
        if (protocolVersion != AddonsProtocolVersion.ACTION_CHECKERS_MENU) {
            return;
        }

        Session session = games.get(player.getUniqueId());
        if (session == null || session.botThinking || session.engine.isGameOver()) {
            return;
        }

        byte action = data.readByte();
        if (action == ACTION_HOP) {
            handleHop(player, session, data);
        } else if (action == ACTION_RESTART) {
            games.put(player.getUniqueId(), new Session());
            sendState(player, games.get(player.getUniqueId()));
        }
    }

    private void handleHop(Player player, Session session, ModTransfer data) {
        int fromX = data.readInt();
        int fromY = data.readInt();
        int toX = data.readInt();
        int toY = data.readInt();

        if (!session.engine.applyHop(fromX, fromY, toX, toY)) {
            return;
        }

        sendState(player, session);
        if (checkGameEnd(player, session)) {
            return;
        }

        if (!session.engine.isMidChain() && !session.engine.isPlayersTurn()) {
            scheduleBotMove(player, session);
        }
    }

    private void scheduleBotMove(Player player, Session session) {
        session.botThinking = true;
        sendState(player, session);

        session.botTask = Bukkit.getScheduler().runTaskLater(Wada.get().getBukkitPlugin(), () -> {
            session.botTask = null;
            if (games.get(player.getUniqueId()) != session || session.engine.isGameOver()) {
                return;
            }

            // Просчет вынесен из главного потока: на больших глубинах поиск может занимать десятки миллисекунд
            Bukkit.getScheduler().runTaskAsynchronously(Wada.get().getBukkitPlugin(), () -> {
                List<int[]> chain = session.engine.findBestChain(settings.getBotDepth());
                Bukkit.getScheduler().runTask(Wada.get().getBukkitPlugin(), () -> {
                    if (games.get(player.getUniqueId()) != session || session.engine.isGameOver()) {
                        return;
                    }
                    applyBotChain(player, session, chain, 0);
                });
            });
        }, BOT_THINK_DELAY_TICKS);
    }

    private void applyBotChain(Player player, Session session, List<int[]> chain, int index) {
        if (games.get(player.getUniqueId()) != session) {
            return;
        }
        if (session.engine.isGameOver() || index >= chain.size()) {
            session.botThinking = false;
            sendState(player, session);
            checkGameEnd(player, session);
            return;
        }

        int[] hop = chain.get(index);
        boolean hasMoreHops = index + 1 < chain.size();

        session.engine.applyHop(hop[0], hop[1], hop[2], hop[3]);

        // Флаг сбрасывается до отправки финального состояния,
        // иначе мод навсегда останется с блокировкой ввода
        session.botThinking = hasMoreHops;
        sendState(player, session);

        if (checkGameEnd(player, session)) {
            session.botThinking = false;
            return;
        }

        if (hasMoreHops) {
            session.botTask = Bukkit.getScheduler().runTaskLater(Wada.get().getBukkitPlugin(),
                    () -> applyBotChain(player, session, chain, index + 1), BOT_STEP_DELAY_TICKS);
        }
    }

    private boolean checkGameEnd(Player player, Session session) {
        if (!session.engine.isGameOver() || session.resultSent) {
            return false;
        }
        session.resultSent = true;

        CheckersResult result = session.engine.getResult();
        new PlayerGameOverCheckersEvent(player,
                result == CheckersResult.WHITE_WIN,
                result == CheckersResult.DRAW,
                session.engine.getCapturedCount(false),
                session.engine.getCapturedCount(true)).callEvent();
        return true;
    }

    private void sendState(Player player, Session session) {
        CheckersEngine engine = session.engine;

        List<int[]> destinations = new ArrayList<>();
        for (int[] piece : engine.getMovablePieces()) {
            for (int[] destination : engine.getDestinations(piece[0], piece[1])) {
                destinations.add(new int[]{piece[0], piece[1], destination[0], destination[1]});
            }
        }

        new ModTransfer()
                .writeByte(AddonsProtocolVersion.STATE_CHECKERS_MENU)
                .writeJson(new CheckersStateDto(engine.getGrid(), engine.getMovablePieces(), destinations,
                        engine.isMidChain(), engine.getChainX(), engine.getChainY(),
                        engine.getCapturedCount(false), engine.getCapturedCount(true),
                        session.botThinking, engine.isGameOver(),
                        engine.getResult() != null ? engine.getResult().ordinal() : -1))
                .send(WadaChannel.PREFIX + WadaChannel.STATE_CHECKERS_MENU, player);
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

        final CheckersEngine engine = new CheckersEngine();

        BukkitTask botTask;
        boolean botThinking;
        boolean resultSent;

    }

}
