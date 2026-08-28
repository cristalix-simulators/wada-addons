package dev.matswuuu.wada.menu.tictactoe;

import dev.matswuuu.wada.AbstractModule;
import dev.matswuuu.wada.AddonsProtocolVersion;
import dev.matswuuu.wada.WadaChannel;
import dev.matswuuu.wada.menu.tictactoe.data.TicTacToeSettings;
import dev.matswuuu.wada.menu.tictactoe.data.TicTacToeStateDto;
import dev.matswuuu.wada.util.GsonUtil;

public class TicTacToeMenuManager extends AbstractModule {

    private TicTacToeMenu ticTacToeMenu;

    @Override
    public void init() {
        registerChannel(WadaChannel.SETTINGS_TIC_TAC_TOE_MENU, data -> {
            byte protocolVersion = data.readByte();
            if (protocolVersion == AddonsProtocolVersion.SETTINGS_TIC_TAC_TOE_MENU) {
                String json = data.readString();
                TicTacToeSettings settings = GsonUtil.fromJson(json, TicTacToeSettings.class);
                setSettings(settings);
            }
        });
        registerChannel(WadaChannel.OPEN_TIC_TAC_TOE_MENU, data -> {
            byte protocolVersion = data.readByte();
            if (protocolVersion != AddonsProtocolVersion.OPEN_TIC_TAC_TOE_MENU) {
                return;
            }

            if (ticTacToeMenu == null) {
                throw new IllegalStateException("Tic tac toe settings were not received");
            }

            wada.getMenuManager().open(ticTacToeMenu);
        });
        registerChannel(WadaChannel.STATE_TIC_TAC_TOE_MENU, data -> {
            byte protocolVersion = data.readByte();
            if (protocolVersion != AddonsProtocolVersion.STATE_TIC_TAC_TOE_MENU) {
                return;
            }

            if (ticTacToeMenu == null) {
                return;
            }

            String json = data.readString();
            TicTacToeStateDto state = GsonUtil.fromJson(json, TicTacToeStateDto.class);
            ticTacToeMenu.onState(state);
        });
    }

    @Override
    public void load() {

    }

    @Override
    public void unload() {
        ticTacToeMenu = null;
    }

    private void setSettings(TicTacToeSettings settings) {
        this.ticTacToeMenu = new TicTacToeMenu(wada.getMenuManager(), this, settings);
    }

}
