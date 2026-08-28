package dev.matswuuu.wada.menu.stacktower;

import dev.matswuuu.wada.AbstractModule;
import dev.matswuuu.wada.AddonsProtocolVersion;
import dev.matswuuu.wada.WadaChannel;
import dev.matswuuu.wada.menu.stacktower.data.StackTowerSettings;
import dev.matswuuu.wada.menu.stacktower.data.StackTowerStateDto;
import dev.matswuuu.wada.util.GsonUtil;

public class StackTowerMenuManager extends AbstractModule {

    private StackTowerMenu stackTowerMenu;

    @Override
    public void init() {
        registerChannel(WadaChannel.SETTINGS_STACK_TOWER_MENU, data -> {
            byte protocolVersion = data.readByte();
            if (protocolVersion == AddonsProtocolVersion.SETTINGS_STACK_TOWER_MENU) {
                String json = data.readString();
                StackTowerSettings settings = GsonUtil.fromJson(json, StackTowerSettings.class);
                setSettings(settings);
            }
        });
        registerChannel(WadaChannel.OPEN_STACK_TOWER_MENU, data -> {
            byte protocolVersion = data.readByte();
            if (protocolVersion != AddonsProtocolVersion.OPEN_STACK_TOWER_MENU) {
                return;
            }

            if (stackTowerMenu == null) {
                throw new IllegalStateException("Stack tower settings were not received");
            }

            wada.getMenuManager().open(stackTowerMenu);
        });
        registerChannel(WadaChannel.STATE_STACK_TOWER_MENU, data -> {
            byte protocolVersion = data.readByte();
            if (protocolVersion != AddonsProtocolVersion.STATE_STACK_TOWER_MENU) {
                return;
            }

            if (stackTowerMenu == null) {
                return;
            }

            String json = data.readString();
            stackTowerMenu.onState(GsonUtil.fromJson(json, StackTowerStateDto.class));
        });
    }

    @Override
    public void load() {

    }

    @Override
    public void unload() {
        stackTowerMenu = null;
    }

    private void setSettings(StackTowerSettings settings) {
        this.stackTowerMenu = new StackTowerMenu(wada.getMenuManager(), this, settings);
    }

}
