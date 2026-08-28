package dev.matswuuu.wada.menu.pacman;

import dev.matswuuu.wada.AddonsProtocolVersion;
import dev.matswuuu.wada.WadaAddons;
import dev.matswuuu.wada.WadaChannel;
import dev.matswuuu.wada.event.pacman.PlayerGameOverPacmanEvent;
import dev.matswuuu.wada.menu.pacman.data.PacmanDirection;
import dev.matswuuu.wada.menu.pacman.data.PacmanInitDto;
import dev.matswuuu.wada.menu.pacman.data.PacmanSettings;
import dev.matswuuu.wada.menu.pacman.data.PacmanTickDto;
import dev.matswuuu.wada.menu.pacman.logic.PacmanEngine;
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

public class PacmanMenuModule implements IPacmanMenuModule, Listener {

    private static final byte ACTION_DIRECTION = 1;
    private static final byte ACTION_RESTART = 2;
    private static final byte ACTION_CLOSE = 3;

    private static final byte STATE_KIND_INIT = 1;
    private static final byte STATE_KIND_TICK = 2;

    /**
     * Игроки, которым уже отправлены настройки меню
     */
    private final Set<UUID> playersWithSettings = new HashSet<>();

    /**
     * Активные игры игроков
     */
    private final Map<UUID, Session> games = new HashMap<>();

    private PacmanSettings settings;

    public PacmanMenuModule() {
        WadaAddons.registerBukkitEvents(this);
        WadaAddons.registerWadaChannel(WadaChannel.ACTION_PACMAN_MENU, this::handleAction);
    }

    @Override
    public void setSettings(@Nullable PacmanSettings settings) {
        this.settings = settings;
    }

    @Override
    public @Nullable PacmanSettings getSettings() {
        return settings;
    }

    @SneakyThrows
    @Override
    public void sendSettings(@NotNull PacmanSettings settings, @NotNull Player... players) {
        for (Player player : players) {
            playersWithSettings.add(player.getUniqueId());
        }

        new ModTransfer()
                .writeByte(AddonsProtocolVersion.SETTINGS_PACMAN_MENU)
                .writeJson(settings)
                .send(WadaChannel.PREFIX + WadaChannel.SETTINGS_PACMAN_MENU, players);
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
        }

        new ModTransfer()
                .writeByte(AddonsProtocolVersion.OPEN_PACMAN_MENU)
                .send(WadaChannel.PREFIX + WadaChannel.OPEN_PACMAN_MENU, players);

        for (Player player : players) {
            Session session = games.get(player.getUniqueId());
            if (session != null) {
                sendInit(player, session);
            }
        }
    }

    private void handleAction(Player player, ModTransfer data) {
        byte protocolVersion = data.readByte();
        if (protocolVersion != AddonsProtocolVersion.ACTION_PACMAN_MENU || settings == null) {
            return;
        }

        UUID playerId = player.getUniqueId();
        byte action = data.readByte();

        if (action == ACTION_DIRECTION) {
            Session session = games.get(playerId);
            if (session == null || session.engine.isGameOver()) {
                return;
            }
            byte directionOrdinal = data.readByte();
            PacmanDirection[] directions = PacmanDirection.values();
            if (directionOrdinal < 0 || directionOrdinal >= directions.length) {
                return;
            }
            session.engine.requestDirection(directions[directionOrdinal]);
        } else if (action == ACTION_RESTART) {
            stopSession(playerId);
            startSession(player);
            sendInit(player, games.get(playerId));
        } else if (action == ACTION_CLOSE) {
            stopSession(playerId);
        }
    }

    private void startSession(Player player) {
        Session session = new Session(new PacmanEngine(settings.getLives(), settings.getWinLevels(),
                settings.getMoveIntervalMs(), settings.getFrightenedDurationMs()));
        games.put(player.getUniqueId(), session);
        startTicker(player, session);
    }

    /**
     * Игровой цикл перенесен с клиента на сервер: тикер аккумулирует время
     * и продвигает движок с интервалом, зависящим от уровня
     */
    private void startTicker(Player player, Session session) {
        Plugin plugin = Wada.get().getBukkitPlugin();
        session.task = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            if (session.engine.isGameOver()) {
                return;
            }

            session.accumulatedMs += 50L;
            long interval = Math.max(session.engine.getMoveIntervalMs(), 1L);

            while (session.accumulatedMs >= interval && !session.engine.isGameOver()) {
                session.accumulatedMs -= interval;

                int[][] before = copyGrid(session.engine.getPellets());
                session.engine.tick();

                if (session.engine.getLevel() != session.lastLevel) {
                    // Новый уровень: зерно восстановлено - отправляем полный снимок
                    session.lastLevel = session.engine.getLevel();
                    sendInit(player, session);
                } else {
                    sendTick(player, session, before);
                }

                interval = Math.max(session.engine.getMoveIntervalMs(), 1L);
            }

            if (session.engine.isGameOver()) {
                finishGame(player, session);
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
            new PlayerGameOverPacmanEvent(player, session.engine.getScore(),
                    session.engine.getLevel(), session.engine.isWon()).callEvent();
        }

        games.remove(player.getUniqueId());
    }

    private void sendInit(Player player, Session session) {
        new ModTransfer()
                .writeByte(AddonsProtocolVersion.STATE_PACMAN_MENU)
                .writeByte(STATE_KIND_INIT)
                .writeJson(buildInit(session))
                .send(WadaChannel.PREFIX + WadaChannel.STATE_PACMAN_MENU, player);
    }

    private PacmanInitDto buildInit(Session session) {
        PacmanEngine engine = session.engine;

        List<int[]> ghosts = new ArrayList<>();
        for (PacmanEngine.Ghost ghost : engine.getGhosts()) {
            ghosts.add(new int[]{ghost.getId(), ghost.getX(), ghost.getY(),
                    ghost.getState().ordinal(), ghost.getDir().ordinal()});
        }

        return new PacmanInitDto(copyGrid(engine.getWalls()), copyGrid(engine.getDoors()),
                copyGrid(engine.getPellets()), engine.getPacmanX(), engine.getPacmanY(),
                engine.getPacmanDir().ordinal(), ghosts, engine.getScore(),
                engine.getLives(), engine.getLevel(), engine.getMoveIntervalMs());
    }

    private void sendTick(Player player, Session session, int[][] pelletsBefore) {
        PacmanEngine engine = session.engine;

        List<int[]> eaten = new ArrayList<>();
        int[][] pellets = engine.getPellets();
        for (int y = 0; y < pellets.length; y++) {
            for (int x = 0; x < pellets[y].length; x++) {
                if (pelletsBefore[y][x] != 0 && pellets[y][x] == 0) {
                    eaten.add(new int[]{x, y});
                }
            }
        }

        List<int[]> ghosts = new ArrayList<>();
        for (PacmanEngine.Ghost ghost : engine.getGhosts()) {
            ghosts.add(new int[]{ghost.getId(), ghost.getX(), ghost.getY(),
                    ghost.getState().ordinal(), ghost.getDir().ordinal()});
        }

        new ModTransfer()
                .writeByte(AddonsProtocolVersion.STATE_PACMAN_MENU)
                .writeByte(STATE_KIND_TICK)
                .writeJson(new PacmanTickDto(engine.getPacmanX(), engine.getPacmanY(),
                        engine.getPacmanDir().ordinal(), ghosts, eaten,
                        engine.getScore(), engine.getLives(), engine.getLevel(),
                        engine.isFrightened(), engine.getMoveIntervalMs(),
                        engine.isDying(), engine.isLevelCleared(),
                        engine.isGameOver(), engine.isWon()))
                .send(WadaChannel.PREFIX + WadaChannel.STATE_PACMAN_MENU, player);
    }

    private static boolean[][] copyGrid(boolean[][] grid) {
        boolean[][] copy = new boolean[grid.length][];
        for (int i = 0; i < grid.length; i++) {
            copy[i] = grid[i].clone();
        }
        return copy;
    }

    private static int[][] copyGrid(int[][] grid) {
        int[][] copy = new int[grid.length][];
        for (int i = 0; i < grid.length; i++) {
            copy[i] = grid[i].clone();
        }
        return copy;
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

        final PacmanEngine engine;

        BukkitTask task;
        long accumulatedMs;
        int lastLevel = 1;
        boolean resultSent;

        Session(PacmanEngine engine) {
            this.engine = engine;
        }

    }

}
