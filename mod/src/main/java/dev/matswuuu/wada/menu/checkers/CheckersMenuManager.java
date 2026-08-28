package dev.matswuuu.wada.menu.checkers;

import dev.matswuuu.wada.AbstractModule;
import dev.matswuuu.wada.AddonsProtocolVersion;
import dev.matswuuu.wada.WadaChannel;
import dev.matswuuu.wada.menu.checkers.data.CheckersSettings;
import dev.matswuuu.wada.menu.checkers.data.CheckersStateDto;
import dev.matswuuu.wada.util.GsonUtil;

public class CheckersMenuManager extends AbstractModule {

    private CheckersMenu checkersMenu;

    @Override
    public void init() {
        registerChannel(WadaChannel.SETTINGS_CHECKERS_MENU, data -> {
            byte protocolVersion = data.readByte();
            if (protocolVersion == AddonsProtocolVersion.SETTINGS_CHECKERS_MENU) {
                String json = data.readString();
                CheckersSettings settings = GsonUtil.fromJson(json, CheckersSettings.class);
                setSettings(settings);
            }
        });
        registerChannel(WadaChannel.OPEN_CHECKERS_MENU, data -> {
            byte protocolVersion = data.readByte();
            if (protocolVersion != AddonsProtocolVersion.OPEN_CHECKERS_MENU) {
                return;
            }

            if (checkersMenu == null) {
                throw new IllegalStateException("Checkers settings were not received");
            }

            wada.getMenuManager().open(checkersMenu);
        });
        registerChannel(WadaChannel.STATE_CHECKERS_MENU, data -> {
            byte protocolVersion = data.readByte();
            if (protocolVersion != AddonsProtocolVersion.STATE_CHECKERS_MENU) {
                return;
            }

            if (checkersMenu == null) {
                return;
            }

            String json = data.readString();
            CheckersStateDto state = GsonUtil.fromJson(json, CheckersStateDto.class);
            checkersMenu.onState(state);
        });
    }

    @Override
    public void load() {

    }

    @Override
    public void unload() {
        checkersMenu = null;
    }

    private void setSettings(CheckersSettings settings) {
        this.checkersMenu = new CheckersMenu(wada.getMenuManager(), this, settings);
    }

}
