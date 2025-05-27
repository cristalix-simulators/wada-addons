package dev.matswuuu.wada.menu.battlepass;

import dev.matswuuu.wada.AddonsProtocolVersion;
import dev.matswuuu.wada.WadaChannel;
import dev.matswuuu.wada.event.battlepass.PlayerBuyBattlePassEvent;
import dev.matswuuu.wada.event.battlepass.PlayerClaimBattlePassItemEvent;
import dev.matswuuu.wada.event.battlepass.PlayerGiftBattlePassEvent;
import dev.matswuuu.wada.event.battlepass.PlayerSlipLevelBattlePassEvent;
import dev.matswuuu.wada.menu.IAddonsMenuManager;
import dev.matswuuu.wada.menu.battlepass.data.BattlePassSettings;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerPostJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.util.ModTransfer;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BattlePassMenuModule implements Listener, IBattlePassMenuModule {

    /**
     * key - ID игрока
     * value - настройки меню
     */
    final Map<UUID, BattlePassSettings> openSettings = new HashMap<>();

    IAddonsMenuManager menuManager;

    @NonFinal
    BattlePassSettings battlePassSettings;
    @NonFinal
    BattlePassDataProvider dataProvider;

    public BattlePassMenuModule(IAddonsMenuManager menuManager) {
        this.menuManager = menuManager;

        Wada.get().registerBukkitEvents(this);
        Wada.registerWadaChannel(WadaChannel.CLAIM_ITEM_BATTLE_PASS, (player, data) -> {
            val playerId = player.getUniqueId();
            val level = data.readInt();
            val tier = data.readString();
            val settings = openSettings.get(playerId);

            val levelData =settings.getLevels().get(level);
            val item = levelData.getItems().get(tier);
            if (item == null) {
                log.warn("VIOLATION. Player {} tried to claim non existing item for level {}, tier {}", playerId, level, tier);
                return;
            }

            new PlayerClaimBattlePassItemEvent(player, item).callEvent();
            updatePlayerData(player);
        });
        Wada.registerWadaChannel(WadaChannel.BUY_BATTLE_PASS, (player, data) -> {
//            val tier = data.readString();
            new PlayerBuyBattlePassEvent(player, null).callEvent();
            updatePlayerData(player);
        });
        Wada.registerWadaChannel(WadaChannel.GIFT_BATTLE_PASS, (player, data) -> {
//            val tier = data.readString();
            val targetNick = data.readString();
            new PlayerGiftBattlePassEvent(player, targetNick, null).callEvent();

            val targetPlayer = Bukkit.getPlayer(targetNick);
            if (targetPlayer != null) {
                updatePlayerData(targetPlayer);
            }
        });
        Wada.registerWadaChannel(WadaChannel.SKIP_LEVELS_BATTLE_PASS, (player, data) -> {
            val levels = data.readInt();
            new PlayerSlipLevelBattlePassEvent(player, levels).callEvent();
            updatePlayerData(player);
        });
    }

    @Override
    public void setBattlePassSettings(@Nullable BattlePassSettings battlePassSettings) {
        this.battlePassSettings = battlePassSettings;
    }

    @Override
    public void sendSettings(@NotNull BattlePassSettings battlePassSettings,
                             @NotNull Player... players) {
        for (val player : players) {
            openSettings.put(player.getUniqueId(), battlePassSettings);
        }

        new ModTransfer()
                .writeByte(AddonsProtocolVersion.SETTINGS_BATTLE_PASS_MENU)
                .writeJson(battlePassSettings)
                .send("w2:" + WadaChannel.SETTINGS_BATTLE_PASS_MENU, players);
    }

    @Override
    public void open(@NotNull Player... players) {
        updatePlayerData(players);
        new ModTransfer()
                .writeByte(AddonsProtocolVersion.OPEN_BATTLE_PASS_MENU)
                .send("w2:" + WadaChannel.OPEN_BATTLE_PASS_MENU, players);
    }

    @Override
    public void setPlayerDataProvider(@Nullable BattlePassDataProvider dataProvider) {
        this.dataProvider = dataProvider;
    }

    @Override
    public void updatePlayerData(@NotNull Player... players) {
        for (val player : players) {
            dataProvider.apply(player).thenAccept(balanceData ->
                    new ModTransfer()
                            .writeByte(AddonsProtocolVersion.DATA_BATTLE_PASS_MENU)
                            .writeJson(balanceData)
                            .send("w2:" + WadaChannel.DATA_BATTLE_PASS_MENU, player)
            );
        }
    }

    @Override
    public Wada getWada() {
        return menuManager.getWada();
    }

    @EventHandler
    public void onPlayerPostJoin(PlayerPostJoinEvent event) {
        if (battlePassSettings != null) {
            val player = event.getPlayer();
            sendSettings(battlePassSettings, player);
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        val playerId = event.getPlayer().getUniqueId();
        openSettings.remove(playerId);
    }

}
