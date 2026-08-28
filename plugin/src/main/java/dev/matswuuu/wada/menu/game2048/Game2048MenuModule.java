package dev.matswuuu.wada.menu.game2048;

import dev.matswuuu.wada.AddonsProtocolVersion;
import dev.matswuuu.wada.WadaAddons;
import dev.matswuuu.wada.WadaChannel;
import dev.matswuuu.wada.event.game2048.PlayerGameOver2048Event;
import dev.matswuuu.wada.menu.game2048.data.Game2048Settings;
import dev.matswuuu.wada.menu.game2048.data.Game2048StateDto;
import dev.matswuuu.wada.menu.game2048.data.GridDirection;
import dev.matswuuu.wada.menu.game2048.logic.Game2048Engine;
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

public class Game2048MenuModule implements IGame2048MenuModule, Listener {

    private static final byte ACTION_MOVE = 1;
    private static final byte ACTION_RESTART = 2;

    /**
     * Игроки, которым уже отправлены настройки меню
     */
    private final Set<UUID> playersWithSettings = new HashSet<>();

    /**
     * Активные игры игроков
     */
    private final Map<UUID, Session> games = new HashMap<>();

    private Game2048Settings settings;

    public Game2048MenuModule() {
        WadaAddons.registerBukkitEvents(this);
        WadaAddons.registerWadaChannel(WadaChannel.MOVE_GAME_2048_MENU, this::handleAction);
    }

    @Override
    public void setSettings(@Nullable Game2048Settings settings) {
        this.settings = settings;
    }

    @Override
    public @Nullable Game2048Settings getSettings() {
        return settings;
    }

    @SneakyThrows
    @Override
    public void sendSettings(@NotNull Game2048Settings settings, @NotNull Player... players) {
        for (Player player : players) {
            playersWithSettings.add(player.getUniqueId());
        }

        new ModTransfer()
                .writeByte(AddonsProtocolVersion.SETTINGS_GAME_2048_MENU)
                .writeJson(settings)
                .send(WadaChannel.PREFIX + WadaChannel.SETTINGS_GAME_2048_MENU, players);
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
                .writeByte(AddonsProtocolVersion.OPEN_GAME_2048_MENU)
                .send(WadaChannel.PREFIX + WadaChannel.OPEN_GAME_2048_MENU, players);

        for (Player player : players) {
            sendState(player, games.get(player.getUniqueId()));
        }
    }

    private void handleAction(Player player, ModTransfer data) {
        byte protocolVersion = data.readByte();
        if (protocolVersion != AddonsProtocolVersion.MOVE_GAME_2048_MENU) {
            return;
        }

        Session session = games.get(player.getUniqueId());
        if (session == null) {
            return;
        }

        byte action = data.readByte();
        if (action == ACTION_MOVE) {
            if (session.engine.isGameOver()) {
                return;
            }
            byte directionOrdinal = data.readByte();
            GridDirection[] directions = GridDirection.values();
            if (directionOrdinal < 0 || directionOrdinal >= directions.length) {
                return;
            }
            session.engine.move(directions[directionOrdinal]);
            sendState(player, session);
        } else if (action == ACTION_RESTART) {
            session.reset(settings);
            sendState(player, session);
        }
    }

    private void sendState(Player player, Session session) {
        Game2048Engine engine = session.engine;

        boolean justWon = engine.isWon() && !session.winAnnounced;
        if (engine.isWon()) {
            session.winAnnounced = true;
        }

        if (justWon) {
            new PlayerGameOver2048Event(player, engine.getScore(), engine.getMaxTileValue(), true).callEvent();
        } else if (engine.isGameOver()) {
            new PlayerGameOver2048Event(player, engine.getScore(), engine.getMaxTileValue(), false).callEvent();
        }

        new ModTransfer()
                .writeByte(AddonsProtocolVersion.STATE_GAME_2048_MENU)
                .writeJson(new Game2048StateDto(engine.getGrid(), engine.getScore(),
                        engine.isWon(), engine.isGameOver(), justWon))
                .send(WadaChannel.PREFIX + WadaChannel.STATE_GAME_2048_MENU, player);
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

    private static final class Session {

        Game2048Engine engine;

        boolean winAnnounced;

        Session(Game2048Settings settings) {
            engine = new Game2048Engine(settings.getGridSize(), settings.getWinValue());
        }

        void reset(Game2048Settings settings) {
            engine = new Game2048Engine(settings.getGridSize(), settings.getWinValue());
            winAnnounced = false;
        }

    }

}
