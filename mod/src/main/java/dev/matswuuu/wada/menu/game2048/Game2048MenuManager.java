package dev.matswuuu.wada.menu.game2048;

import dev.matswuuu.wada.AbstractModule;
import dev.matswuuu.wada.AddonsProtocolVersion;
import dev.matswuuu.wada.WadaChannel;
import dev.matswuuu.wada.menu.game2048.data.Game2048Settings;
import dev.matswuuu.wada.menu.game2048.data.Game2048StateDto;
import dev.matswuuu.wada.util.GsonUtil;

public class Game2048MenuManager extends AbstractModule {

    private Game2048Menu game2048Menu;

    @Override
    public void init() {
        registerChannel(WadaChannel.SETTINGS_GAME_2048_MENU, data -> {
            byte protocolVersion = data.readByte();
            if (protocolVersion == AddonsProtocolVersion.SETTINGS_GAME_2048_MENU) {
                String json = data.readString();
                Game2048Settings settings = GsonUtil.fromJson(json, Game2048Settings.class);
                setSettings(settings);
            }
        });
        registerChannel(WadaChannel.OPEN_GAME_2048_MENU, data -> {
            byte protocolVersion = data.readByte();
            if (protocolVersion != AddonsProtocolVersion.OPEN_GAME_2048_MENU) {
                return;
            }

            if (game2048Menu == null) {
                throw new IllegalStateException("Game 2048 settings were not received");
            }

            wada.getMenuManager().open(game2048Menu);
        });
        registerChannel(WadaChannel.STATE_GAME_2048_MENU, data -> {
            byte protocolVersion = data.readByte();
            if (protocolVersion != AddonsProtocolVersion.STATE_GAME_2048_MENU) {
                return;
            }

            if (game2048Menu == null) {
                return;
            }

            String json = data.readString();
            Game2048StateDto state = GsonUtil.fromJson(json, Game2048StateDto.class);
            game2048Menu.onState(state);
        });
    }

    @Override
    public void load() {

    }

    @Override
    public void unload() {
        game2048Menu = null;
    }

    private void setSettings(Game2048Settings settings) {
        this.game2048Menu = new Game2048Menu(wada.getMenuManager(), this, settings);
    }

}
