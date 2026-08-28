package dev.matswuuu.wada.menu.stacktower;

import dev.matswuuu.wada.AddonsProtocolVersion;
import dev.matswuuu.wada.WadaAddons;
import dev.matswuuu.wada.WadaChannel;
import dev.matswuuu.wada.event.stacktower.PlayerGameOverStackTowerEvent;
import dev.matswuuu.wada.menu.stacktower.data.StackTowerSettings;
import dev.matswuuu.wada.menu.stacktower.data.StackTowerStateDto;
import dev.matswuuu.wada.menu.stacktower.logic.StackTowerEngine;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.transfer.ModTransfer;
import lombok.SneakyThrows;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerPostJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.Plugin;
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

public class StackTowerMenuModule implements IStackTowerMenuModule, Listener {

    private static final byte ACTION_STOP = 1;
    private static final byte ACTION_RESTART = 2;
    private static final byte ACTION_CLOSE = 3;

    /**
     * Игроки, которым уже отправлены настройки меню
     */
    private final Set<UUID> playersWithSettings = new HashSet<>();

    /**
     * Активные игры игроков
     */
    private final Map<UUID, Session> games = new HashMap<>();

    private StackTowerSettings settings;

    public StackTowerMenuModule() {
        WadaAddons.registerBukkitEvents(this);
        WadaAddons.registerWadaChannel(WadaChannel.ACTION_STACK_TOWER_MENU, this::handleAction);
    }

    @Override
    public void setSettings(@Nullable StackTowerSettings settings) {
        this.settings = settings;
    }

    @Override
    public @Nullable StackTowerSettings getSettings() {
        return settings;
    }

    @SneakyThrows
    @Override
    public void sendSettings(@NotNull StackTowerSettings settings, @NotNull Player... players) {
        for (Player player : players) {
            playersWithSettings.add(player.getUniqueId());
        }

        new ModTransfer()
                .writeByte(AddonsProtocolVersion.SETTINGS_STACK_TOWER_MENU)
                .writeJson(settings)
                .send(WadaChannel.PREFIX + WadaChannel.SETTINGS_STACK_TOWER_MENU, players);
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
            startSession(player);
            sendState(player, games.get(player.getUniqueId()));
        }

        new ModTransfer()
                .writeByte(AddonsProtocolVersion.OPEN_STACK_TOWER_MENU)
                .send(WadaChannel.PREFIX + WadaChannel.OPEN_STACK_TOWER_MENU, players);
    }

    private void handleAction(Player player, ModTransfer data) {
        byte protocolVersion = data.readByte();
        if (protocolVersion != AddonsProtocolVersion.ACTION_STACK_TOWER_MENU || settings == null) {
            return;
        }

        UUID playerId = player.getUniqueId();
        Session session = games.get(playerId);
        if (session == null || session.engine.isGameOver()) {
            return;
        }

        byte action = data.readByte();
        if (action == ACTION_STOP) {
            session.engine.stop();
            sendState(player, session);

            if (session.engine.isGameOver()) {
                finishGame(player, session);
            }
        } else if (action == ACTION_RESTART) {
            stopSession(playerId);
            startSession(player);
            sendState(player, games.get(playerId));
        } else if (action == ACTION_CLOSE) {
            stopSession(playerId);
        }
    }

    private void startSession(Player player) {
        Session session = new Session(new StackTowerEngine(settings));
        games.put(player.getUniqueId(), session);
        startTicker(player, session);
    }

    /**
     * Игровой цикл на сервере: тикер аккумулирует время и двигает сегмент
     * с интервалом, ускоряющимся с каждым рядом
     */
    private void startTicker(Player player, Session session) {
        Plugin plugin = Wada.get().getBukkitPlugin();
        session.task = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            if (session.engine.isGameOver()) {
                return;
            }

            session.accumulatedMs += 50L;
            long interval = Math.max(session.engine.getIntervalMs(), 1L);

            while (session.accumulatedMs >= interval && !session.engine.isGameOver()) {
                session.accumulatedMs -= interval;

                session.engine.tick();
                sendState(player, session);

                interval = Math.max(session.engine.getIntervalMs(), 1L);
            }
        }, 1L, 1L);
    }

    private void finishGame(Player player, Session session) {
        if (session.task != null) {
            session.task.cancel();
            session.task = null;
        }

        if (!session.resultSent) {
            session.resultSent = true;
            new PlayerGameOverStackTowerEvent(player, session.engine.getScore(),
                    session.engine.isWon()).callEvent();
        }

        games.remove(player.getUniqueId());
    }

    private void sendState(Player player, Session session) {
        if (session == null) {
            return;
        }

        StackTowerEngine engine = session.engine;
        List<int[]> rows = new ArrayList<>(engine.getRows());

        new ModTransfer()
                .writeByte(AddonsProtocolVersion.STATE_STACK_TOWER_MENU)
                .writeJson(new StackTowerStateDto(rows, engine.getSegmentX(),
                        engine.getSegmentLength(), engine.getRow(), engine.getScore(),
                        engine.isGameOver(), engine.isWon()))
                .send(WadaChannel.PREFIX + WadaChannel.STATE_STACK_TOWER_MENU, player);
    }

    private void stopSession(UUID playerId) {
        Session session = games.remove(playerId);
        if (session != null && session.task != null) {
            session.task.cancel();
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
        stopSession(playerId);
    }

    private static final class Session {

        final StackTowerEngine engine;

        BukkitTask task;
        long accumulatedMs;
        boolean resultSent;

        Session(StackTowerEngine engine) {
            this.engine = engine;
        }

    }

}
