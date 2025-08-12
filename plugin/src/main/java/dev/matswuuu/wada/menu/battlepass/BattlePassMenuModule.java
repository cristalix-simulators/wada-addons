package dev.matswuuu.wada.menu.battlepass;

import dev.matswuuu.wada.AddonsProtocolVersion;
import dev.matswuuu.wada.WadaAddons;
import dev.matswuuu.wada.WadaChannel;
import dev.matswuuu.wada.event.battlepass.*;
import dev.matswuuu.wada.menu.IAddonsMenuManager;
import dev.matswuuu.wada.menu.battlepass.data.BattlePassData;
import dev.matswuuu.wada.menu.battlepass.data.BattlePassSettings;
import dev.matswuuu.wada.menu.battlepass.data.mission.BattlePassMissionPeriod;
import dev.matswuuu.wada.util.GzipUtils;
import gg.cristalix.wada.transfer.ModTransfer;
import io.netty.buffer.Unpooled;
import lombok.AccessLevel;
import lombok.SneakyThrows;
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

    @NonFinal
    BattlePassSettings battlePassSettings;
    @NonFinal
    BattlePassDataProvider dataProvider;
    @NonFinal
    BattlePassInfoProvider infoProvider;

    public BattlePassMenuModule() {
        WadaAddons.registerBukkitEvents(this);
        WadaAddons.registerWadaChannel(WadaChannel.CLAIM_ITEM_BATTLE_PASS, (player, data) -> {
            val playerId = player.getUniqueId();
            val level = data.readInt();
            val tier = data.readString();
            val settings = openSettings.get(playerId);

            val levelData = settings.getLevels().get(level);
            val item = levelData.getItems().get(tier);
            if (item == null) {
                log.warn("VIOLATION. Player {} tried to claim non-existing item for level {}, tier {}", playerId, level, tier);
                return;
            }

            dataProvider.apply(player).thenAccept(battlePassData -> {
                if (level > battlePassData.getLevel() - 1) {
                    log.warn("VIOLATION. Player {} tried to claim upper-level reward for level {}, tier {}", playerId, level, tier);
                    return;
                }

                if (!battlePassData.getTiers().contains(tier)) {
                    log.warn("VIOLATION. Player {} tried to claim reward from blocked tier. Level {}, tier {}", playerId, level, tier);
                }

                val m = battlePassData.getClaimedRewards().get(level);
                if (m != null && m.contains(tier)) {
                    log.warn("VIOLATION. Player {} tried to claim already given reward for level {}, tier {}", playerId, level, tier);
                    return;
                }

                new PlayerClaimBattlePassItemEvent(player, item, level, tier).callEvent();
                updatePlayerData(player, battlePassData);
            });
        });
        WadaAddons.registerWadaChannel(WadaChannel.CLAIM_MISSION_XP_BATTLE_PASS, (player, data) -> {
            val periodIndex = data.readInt();
            val missionIndex = data.readInt();

            dataProvider.apply(player).thenAccept(battlePassData -> {
                val period = battlePassData.getMissionPeriods().get(periodIndex);
                val mission = period.getMissions().get(missionIndex);

                if (mission.getProgress() < mission.getRequired()) {
                    log.warn("VIOLATION. Player {} tried to get reward for period {}, mission {}",
                            player.getUniqueId(), period, mission);
                    return;
                }

                mission.setCanGetReward(false);

                val levels = battlePassSettings.getLevels();
                val currentLevel = battlePassData.getLevel();
                val nextLevel = currentLevel <= levels.size() ?
                        levels.get(currentLevel - 1).getRequiredExperience() : -1;

                new PlayerGetBattlePassMissionXpEvent(player, period, mission, nextLevel).callEvent();
                updatePlayerData(player, battlePassData);
            });
        });
//        WadaAddons.registerWadaChannel(WadaChannel.CLAIM_ALL_MISSION_XP_BATTLE_PASS, (player, data) -> {
//            dataProvider.apply(player).thenAccept(battlePassData -> {
//                val levels = battlePassSettings.getLevels();
//
//                for (val period : battlePassData.getMissionPeriods()) {
//                    for (val mission : period.getMissions()) {
//                        if (mission.getProgress() < mission.getRequired()) continue;
//
//                        mission.setCanGetReward(false);
//                        val currentLevel = battlePassData.getLevel();
//                        val nextLevel = currentLevel <= levels.size() ?
//                                levels.get(currentLevel - 1).getRequiredExperience() : -1;
//
//                        new PlayerGetBattlePassMissionXpEvent(player, period, mission, nextLevel).callEvent();
//                    }
//                }
//
//                updatePlayerData(player, battlePassData);
//            });
//        });
        WadaAddons.registerWadaChannel(WadaChannel.BUY_BATTLE_PASS, (player, data) -> {
//            val tier = data.readString();
            val event = new PlayerBuyBattlePassEvent(player, null);
            event.callEvent();
            event.getUpdateFuture().thenRun(() -> updatePlayerData(player));
        });
        WadaAddons.registerWadaChannel(WadaChannel.GIFT_BATTLE_PASS, (player, data) -> {
//            val tier = data.readString();
            val targetNick = data.readString();
            new PlayerGiftBattlePassEvent(player, targetNick, null).callEvent();

            val targetPlayer = Bukkit.getPlayer(targetNick);
            if (targetPlayer != null) {
                updatePlayerData(targetPlayer);
            }
        });
        WadaAddons.registerWadaChannel(WadaChannel.BATTLE_PASS_INFO_REQUEST, (player, data) -> {
            if (infoProvider == null) {
                throw new IllegalStateException("Battle pass info provider not set");
            }

            String response;

            val id = data.readInt();
            if (id == 0) {
                response = infoProvider.getBuyModalText(player);
            } else if (id == 1) {
                response = infoProvider.getGiftModalText(player);
            } else if (id == 2) {
                val levels = data.readInt();
                response = infoProvider.getSkipLevelModalText(player, levels);
            } else {
                throw new IllegalArgumentException("Unknown id " + id);
            }

            new ModTransfer()
                    .writeByte(AddonsProtocolVersion.SKIP_LEVEL_INFO_BATTLE_PASS_MENU)
                    .writeInt(id)
                    .writeString(response)
                    .send(WadaChannel.PREFIX + WadaChannel.BATTLE_PASS_INFO_RESPONSE, player);
        });
        WadaAddons.registerWadaChannel(WadaChannel.SKIP_LEVELS_BATTLE_PASS, (player, data) -> {
            val levels = data.readInt();
            val event = new PlayerSkipLevelBattlePassEvent(player, levels);
            event.callEvent();
            event.getUpdateFuture().thenRun(() -> updatePlayerData(player));
        });
    }

    @Override
    public void setBattlePassSettings(@Nullable BattlePassSettings battlePassSettings) {
        this.battlePassSettings = battlePassSettings;
    }

    @Override
    public @Nullable BattlePassSettings getBattlePassSettings() {
        return battlePassSettings;
    }

    @SneakyThrows
    @Override
    public void sendSettings(@NotNull BattlePassSettings battlePassSettings,
                             @NotNull Player... players) {
        for (val player : players) {
            openSettings.put(player.getUniqueId(), battlePassSettings);
        }

        val bytes = GzipUtils.jsonCompress(battlePassSettings);
        new ModTransfer()
                .writeByte(AddonsProtocolVersion.SETTINGS_BATTLE_PASS_MENU)
                .writeBuffer(Unpooled.wrappedBuffer(bytes))
                .send(WadaChannel.PREFIX + WadaChannel.SETTINGS_BATTLE_PASS_MENU, players);
    }

    @Override
    public void open(@NotNull Player... players) {
        updatePlayerData(players);
        new ModTransfer()
                .writeByte(AddonsProtocolVersion.OPEN_BATTLE_PASS_MENU)
                .send(WadaChannel.PREFIX + WadaChannel.OPEN_BATTLE_PASS_MENU, players);
    }

    @Override
    public void setPlayerDataProvider(@Nullable BattlePassDataProvider dataProvider) {
        this.dataProvider = dataProvider;
    }

    @Override
    public void setInfoProvider(@Nullable BattlePassInfoProvider infoProvider) {
        this.infoProvider = infoProvider;
    }

    @SneakyThrows
    private void updatePlayerData(@NotNull Player player, BattlePassData battlePassData) {
        val bytes = GzipUtils.jsonCompress(battlePassData);
        new ModTransfer()
                .writeByte(AddonsProtocolVersion.DATA_BATTLE_PASS_MENU)
                .writeBuffer(Unpooled.wrappedBuffer(bytes))
                .send(WadaChannel.PREFIX + WadaChannel.DATA_BATTLE_PASS_MENU, player);
    }

    @Override
    public void updatePlayerData(@NotNull Player... players) {
        for (val player : players) {
            dataProvider.apply(player).thenAccept(battlePassData -> updatePlayerData(player, battlePassData));
        }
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
