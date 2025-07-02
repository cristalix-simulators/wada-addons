package dev.matswuuu.wada.menu.battlepass;

import dev.matswuuu.wada.AbstractModule;
import dev.matswuuu.wada.AddonsProtocolVersion;
import dev.matswuuu.wada.WadaChannel;
import dev.matswuuu.wada.menu.battlepass.data.BattlePassData;
import dev.matswuuu.wada.menu.battlepass.data.BattlePassSettings;
import dev.matswuuu.wada.util.GsonUtil;
import dev.matswuuu.wada.util.GzipUtils;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.nio.charset.StandardCharsets;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class BattlePassMenuManager extends AbstractModule {

    BattlePassMenu battlePassMenu;
    @Getter
    BattlePassSettings battlePassSettings;
    @Getter
    BattlePassData battlePassData;

    private void setBattlePassSettings(BattlePassSettings battlePassSettings) {
        this.battlePassSettings = battlePassSettings;
        this.battlePassData = new BattlePassData();
        this.battlePassMenu = new BattlePassMenu(wada.getMenuManager(), this, battlePassSettings);
    }

    @Override
    public void init() {
        registerChannel(WadaChannel.SETTINGS_BATTLE_PASS_MENU, data -> {
            val protocolVersion = data.readByte();
            if (protocolVersion == AddonsProtocolVersion.SETTINGS_BATTLE_PASS_MENU) {
                val json = GzipUtils.readCompressedString(data.getBuffer());
                val settings = GsonUtil.fromJson(json, BattlePassSettings.class);
                setBattlePassSettings(settings);
            }
        });
        registerChannel(WadaChannel.DATA_BATTLE_PASS_MENU, data -> {
            val protocolVersion = data.readByte();
            if (protocolVersion == AddonsProtocolVersion.DATA_BATTLE_PASS_MENU) {
                val json = GzipUtils.readCompressedString(data.getBuffer());
                this.battlePassData = GsonUtil.fromJson(json, BattlePassData.class);

                for (val modal : battlePassMenu.getModalList()) {
                    if (modal.isActive()) modal.close();
                }

                battlePassMenu.update();
            }
        });
        registerChannel(WadaChannel.OPEN_BATTLE_PASS_MENU, data -> {
            val protocolVersion = data.readByte();
            if (protocolVersion == AddonsProtocolVersion.OPEN_BATTLE_PASS_MENU) {
                battlePassMenu.openMenu();
            }
        });
        registerChannel(WadaChannel.BATTLE_PASS_INFO_RESPONSE, data -> {
            val protocolVersion = data.readByte();
            if (protocolVersion == AddonsProtocolVersion.SKIP_LEVEL_INFO_BATTLE_PASS_MENU) {
                val id = data.readInt();
                val text = data.readString();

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
