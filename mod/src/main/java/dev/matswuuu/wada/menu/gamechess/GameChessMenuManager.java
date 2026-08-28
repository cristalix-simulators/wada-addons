package dev.matswuuu.wada.menu.gamechess;

import dev.matswuuu.wada.AbstractModule;
import dev.matswuuu.wada.AddonsProtocolVersion;
import dev.matswuuu.wada.WadaChannel;
import dev.matswuuu.wada.menu.gamechess.data.GameChessSettings;
import dev.matswuuu.wada.menu.gamechess.data.GameChessStateDto;
import dev.matswuuu.wada.util.GsonUtil;

public class GameChessMenuManager extends AbstractModule {

    private GameChessMenu gameChessMenu;

    @Override
    public void init() {
        registerChannel(WadaChannel.SETTINGS_GAME_CHESS_MENU, data -> {
            byte protocolVersion = data.readByte();
            if (protocolVersion == AddonsProtocolVersion.SETTINGS_GAME_CHESS_MENU) {
                String json = data.readString();
                GameChessSettings settings = GsonUtil.fromJson(json, GameChessSettings.class);
                setSettings(settings);
            }
        });
        registerChannel(WadaChannel.OPEN_GAME_CHESS_MENU, data -> {
            byte protocolVersion = data.readByte();
            if (protocolVersion != AddonsProtocolVersion.OPEN_GAME_CHESS_MENU) {
                return;
            }

            if (gameChessMenu == null) {
                throw new IllegalStateException("Game chess settings were not received");
            }

            wada.getMenuManager().open(gameChessMenu);
        });
        registerChannel(WadaChannel.STATE_GAME_CHESS_MENU, data -> {
            byte protocolVersion = data.readByte();
            if (protocolVersion != AddonsProtocolVersion.STATE_GAME_CHESS_MENU) {
                return;
            }

            if (gameChessMenu == null) {
                return;
            }

            String json = data.readString();
            GameChessStateDto state = GsonUtil.fromJson(json, GameChessStateDto.class);
            gameChessMenu.onState(state);
        });
    }

    @Override
    public void load() {

    }

    @Override
    public void unload() {
        gameChessMenu = null;
    }

    private void setSettings(GameChessSettings settings) {
        this.gameChessMenu = new GameChessMenu(wada.getMenuManager(), this, settings);
    }

}
