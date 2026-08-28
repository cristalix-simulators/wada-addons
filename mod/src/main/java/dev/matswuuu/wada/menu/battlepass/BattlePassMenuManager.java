package dev.matswuuu.wada.menu.battlepass;

import dev.matswuuu.wada.AbstractModule;
import dev.matswuuu.wada.AddonsProtocolVersion;
import dev.matswuuu.wada.WadaChannel;
import dev.matswuuu.wada.menu.battlepass.data.BattlePassData;
import dev.matswuuu.wada.menu.battlepass.data.BattlePassSettings;
import dev.matswuuu.wada.util.GsonUtil;
import gg.cristalix.enginex.element.screen.type.GuiModal;
import lombok.Getter;

public class BattlePassMenuManager extends AbstractModule {

    private BattlePassMenu battlePassMenu;
    @Getter
    private BattlePassSettings battlePassSettings;
    @Getter
    private BattlePassData battlePassData;

    private void setBattlePassSettings(BattlePassSettings battlePassSettings) {
        this.battlePassSettings = battlePassSettings;
        this.battlePassData = new BattlePassData();
        this.battlePassMenu = new BattlePassMenu(wada.getMenuManager(), this, battlePassSettings);
    }

    @Override
    public void init() {
        registerChannel(WadaChannel.SETTINGS_BATTLE_PASS_MENU, data -> {
            byte protocolVersion = data.readByte();
            if (protocolVersion == AddonsProtocolVersion.SETTINGS_BATTLE_PASS_MENU) {
                String json = data.readString();
                BattlePassSettings settings = GsonUtil.fromJson(json, BattlePassSettings.class);
                setBattlePassSettings(settings);
            }
        });
        registerChannel(WadaChannel.DATA_BATTLE_PASS_MENU, data -> {
            byte protocolVersion = data.readByte();
            if (protocolVersion == AddonsProtocolVersion.DATA_BATTLE_PASS_MENU) {
                String json = data.readString();
                this.battlePassData = GsonUtil.fromJson(json, BattlePassData.class);

                for (GuiModal modal : battlePassMenu.getModalList()) {
                    if (modal.isActive()) modal.close();
                }

                battlePassMenu.update();
            }
        });
        registerChannel(WadaChannel.OPEN_BATTLE_PASS_MENU, data -> {
            byte protocolVersion = data.readByte();
            if (protocolVersion == AddonsProtocolVersion.OPEN_BATTLE_PASS_MENU) {
                battlePassMenu.open();
            }
        });
        registerChannel(WadaChannel.BATTLE_PASS_INFO_RESPONSE, data -> {
            byte protocolVersion = data.readByte();
            if (protocolVersion == AddonsProtocolVersion.SKIP_LEVEL_INFO_BATTLE_PASS_MENU) {
                int id = data.readInt();
                String text = data.readString();

                if (id == 0) {
                    battlePassMenu.getBuyModal().setInfoText(text);
                } else if (id == 1) {
                    battlePassMenu.getGiftModal().setInfoText(text);
                } else if (id == 2) {
                    battlePassMenu.getSkipLevelModal().setInfoText(text);
                } else {
                    throw new IllegalArgumentException("Unknown id " + id);
                }
            }
        });
    }

    @Override
    public void load() {

    }

    @Override
    public void unload() {
        battlePassMenu = null;
    }

}
