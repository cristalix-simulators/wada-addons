package dev.matswuuu.wada.menu.minesweeper;

import dev.matswuuu.wada.AbstractModule;
import dev.matswuuu.wada.AddonsProtocolVersion;
import dev.matswuuu.wada.WadaChannel;
import dev.matswuuu.wada.menu.minesweeper.data.MinesweeperSettings;
import dev.matswuuu.wada.menu.minesweeper.data.MinesweeperStateDto;
import dev.matswuuu.wada.util.GsonUtil;

public class MinesweeperMenuManager extends AbstractModule {

    private MinesweeperMenu minesweeperMenu;

    @Override
    public void init() {
        registerChannel(WadaChannel.SETTINGS_MINESWEEPER_MENU, data -> {
            byte protocolVersion = data.readByte();
            if (protocolVersion == AddonsProtocolVersion.SETTINGS_MINESWEEPER_MENU) {
                String json = data.readString();
                MinesweeperSettings settings = GsonUtil.fromJson(json, MinesweeperSettings.class);
                setSettings(settings);
            }
        });
        registerChannel(WadaChannel.OPEN_MINESWEEPER_MENU, data -> {
            byte protocolVersion = data.readByte();
            if (protocolVersion != AddonsProtocolVersion.OPEN_MINESWEEPER_MENU) {
                return;
            }

            if (minesweeperMenu == null) {
                throw new IllegalStateException("Minesweeper settings were not received");
            }

            wada.getMenuManager().open(minesweeperMenu);
        });
        registerChannel(WadaChannel.STATE_MINESWEEPER_MENU, data -> {
            byte protocolVersion = data.readByte();
            if (protocolVersion != AddonsProtocolVersion.STATE_MINESWEEPER_MENU) {
                return;
            }

            if (minesweeperMenu == null) {
                return;
            }

            String json = data.readString();
            MinesweeperStateDto state = GsonUtil.fromJson(json, MinesweeperStateDto.class);
            minesweeperMenu.onState(state);
        });
    }

    @Override
    public void load() {

    }

    @Override
    public void unload() {
        minesweeperMenu = null;
    }

    private void setSettings(MinesweeperSettings settings) {
        this.minesweeperMenu = new MinesweeperMenu(wada.getMenuManager(), this, settings);
    }

}
