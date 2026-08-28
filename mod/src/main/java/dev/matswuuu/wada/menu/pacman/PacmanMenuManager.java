package dev.matswuuu.wada.menu.pacman;

import dev.matswuuu.wada.AbstractModule;
import dev.matswuuu.wada.AddonsProtocolVersion;
import dev.matswuuu.wada.WadaChannel;
import dev.matswuuu.wada.menu.pacman.data.PacmanInitDto;
import dev.matswuuu.wada.menu.pacman.data.PacmanSettings;
import dev.matswuuu.wada.menu.pacman.data.PacmanTickDto;
import dev.matswuuu.wada.util.GsonUtil;

public class PacmanMenuManager extends AbstractModule {

    private static final byte STATE_KIND_INIT = 1;
    private static final byte STATE_KIND_TICK = 2;

    private PacmanMenu pacmanMenu;

    @Override
    public void init() {
        registerChannel(WadaChannel.SETTINGS_PACMAN_MENU, data -> {
            byte protocolVersion = data.readByte();
            if (protocolVersion == AddonsProtocolVersion.SETTINGS_PACMAN_MENU) {
                String json = data.readString();
                PacmanSettings settings = GsonUtil.fromJson(json, PacmanSettings.class);
                setSettings(settings);
            }
        });
        registerChannel(WadaChannel.OPEN_PACMAN_MENU, data -> {
            byte protocolVersion = data.readByte();
            if (protocolVersion != AddonsProtocolVersion.OPEN_PACMAN_MENU) {
                return;
            }

            if (pacmanMenu == null) {
                throw new IllegalStateException("Pacman settings were not received");
            }

            wada.getMenuManager().open(pacmanMenu);
        });
        registerChannel(WadaChannel.STATE_PACMAN_MENU, data -> {
            byte protocolVersion = data.readByte();
            if (protocolVersion != AddonsProtocolVersion.STATE_PACMAN_MENU) {
                return;
            }

            if (pacmanMenu == null) {
                return;
            }

            byte kind = data.readByte();
            String json = data.readString();

            if (kind == STATE_KIND_INIT) {
                pacmanMenu.onInit(GsonUtil.fromJson(json, PacmanInitDto.class));
            } else if (kind == STATE_KIND_TICK) {
                pacmanMenu.onTick(GsonUtil.fromJson(json, PacmanTickDto.class));
            }
        });
    }

    @Override
    public void load() {

    }

    @Override
    public void unload() {
        pacmanMenu = null;
    }

    private void setSettings(PacmanSettings settings) {
        this.pacmanMenu = new PacmanMenu(wada.getMenuManager(), this, settings);
    }

}
