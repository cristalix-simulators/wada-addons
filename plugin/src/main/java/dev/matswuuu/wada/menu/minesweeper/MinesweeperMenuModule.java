package dev.matswuuu.wada.menu.minesweeper;

import dev.matswuuu.wada.AddonsProtocolVersion;
import dev.matswuuu.wada.WadaAddons;
import dev.matswuuu.wada.WadaChannel;
import dev.matswuuu.wada.event.minesweeper.PlayerGameOverMinesweeperEvent;
import dev.matswuuu.wada.menu.minesweeper.data.MinesweeperSettings;
import dev.matswuuu.wada.menu.minesweeper.data.MinesweeperStateDto;
import dev.matswuuu.wada.menu.minesweeper.data.MinesweeperStatus;
import dev.matswuuu.wada.menu.minesweeper.logic.MinesweeperEngine;
import gg.cristalix.wada.transfer.ModTransfer;
import lombok.SneakyThrows;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerPostJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class MinesweeperMenuModule implements IMinesweeperMenuModule, Listener {

    private static final byte ACTION_REVEAL = 1;
    private static final byte ACTION_FLAG = 2;
    private static final byte ACTION_RESTART = 3;

    /**
     * Игроки, которым уже отправлены настройки меню
     */
    private final Set<UUID> playersWithSettings = new HashSet<>();

    /**
     * Активные игры игроков
     */
    private final Map<UUID, MinesweeperEngine> games = new HashMap<>();

    private MinesweeperSettings settings;

    public MinesweeperMenuModule() {
        WadaAddons.registerBukkitEvents(this);
        WadaAddons.registerWadaChannel(WadaChannel.ACTION_MINESWEEPER_MENU, this::handleAction);
    }

    @Override
    public void setSettings(@Nullable MinesweeperSettings settings) {
        this.settings = settings;
    }

    @Override
    public @Nullable MinesweeperSettings getSettings() {
        return settings;
    }

    @SneakyThrows
    @Override
    public void sendSettings(@NotNull MinesweeperSettings settings, @NotNull Player... players) {
        for (Player player : players) {
            playersWithSettings.add(player.getUniqueId());
        }

        new ModTransfer()
                .writeByte(AddonsProtocolVersion.SETTINGS_MINESWEEPER_MENU)
                .writeJson(settings)
                .send(WadaChannel.PREFIX + WadaChannel.SETTINGS_MINESWEEPER_MENU, players);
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
            games.put(player.getUniqueId(), createEngine());
        }

        new ModTransfer()
                .writeByte(AddonsProtocolVersion.OPEN_MINESWEEPER_MENU)
                .send(WadaChannel.PREFIX + WadaChannel.OPEN_MINESWEEPER_MENU, players);

        for (Player player : players) {
            sendState(player, games.get(player.getUniqueId()));
        }
    }

    private MinesweeperEngine createEngine() {
        return new MinesweeperEngine(settings.getWidth(), settings.getHeight(), settings.getMinesCount());
    }

    private void handleAction(Player player, ModTransfer data) {
        byte protocolVersion = data.readByte();
        if (protocolVersion != AddonsProtocolVersion.ACTION_MINESWEEPER_MENU) {
            return;
        }

        MinesweeperEngine engine = games.get(player.getUniqueId());
        if (engine == null || engine.isGameOver()) {
            return;
        }

        byte action = data.readByte();
        switch (action) {
            case ACTION_REVEAL: {
                int x = data.readInt();
                int y = data.readInt();
                engine.reveal(x, y);
                sendState(player, engine);
                break;
            }
            case ACTION_FLAG: {
                int x = data.readInt();
                int y = data.readInt();
                engine.toggleFlag(x, y);
                sendState(player, engine);
                break;
            }
            case ACTION_RESTART: {
                engine.reset();
                sendState(player, engine);
                break;
            }
            default:
                break;
        }
    }

    private void sendState(Player player, MinesweeperEngine engine) {
        int width = engine.getWidth();
        int height = engine.getHeight();

        boolean lost = engine.isGameOver() && !engine.isWon();
        boolean won = engine.isWon();

        int[][] cells = new int[height][width];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                boolean mine = engine.getMines()[y][x];
                boolean revealed = engine.getRevealed()[y][x];
                boolean flagged = engine.getFlagged()[y][x];

                if (mine && lost && !flagged) {
                    cells[y][x] = MinesweeperStateDto.MINE;
                } else if (revealed) {
                    cells[y][x] = mine ? MinesweeperStateDto.MINE : engine.getAdjacentMines()[y][x];
                } else if (flagged) {
                    cells[y][x] = lost && !mine
                            ? MinesweeperStateDto.WRONG_FLAG
                            : MinesweeperStateDto.FLAGGED;
                } else if (mine && won) {
                    // На победе оставшиеся мины отображаются как флажки
                    cells[y][x] = MinesweeperStateDto.FLAGGED;
                } else {
                    cells[y][x] = MinesweeperStateDto.HIDDEN;
                }
            }
        }

        MinesweeperStatus status = MinesweeperStatus.PLAYING;
        if (engine.isGameOver()) {
            status = won ? MinesweeperStatus.WON : MinesweeperStatus.LOST;
        }

        new ModTransfer()
                .writeByte(AddonsProtocolVersion.STATE_MINESWEEPER_MENU)
                .writeJson(new MinesweeperStateDto(width, height, engine.getMinesCount(),
                        cells, engine.getElapsedSeconds(), status.ordinal()))
                .send(WadaChannel.PREFIX + WadaChannel.STATE_MINESWEEPER_MENU, player);

        if (engine.isGameOver()) {
            new PlayerGameOverMinesweeperEvent(player, won, engine.getElapsedSeconds()).callEvent();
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
        games.remove(playerId);
    }

}
