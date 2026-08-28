package dev.matswuuu.wada.menu.battlepass;

import dev.matswuuu.wada.AddonsProtocolVersion;
import dev.matswuuu.wada.WadaAddons;
import dev.matswuuu.wada.WadaChannel;
import dev.matswuuu.wada.event.battlepass.*;
import dev.matswuuu.wada.menu.IAddonsMenuManager;
import dev.matswuuu.wada.menu.battlepass.data.BattlePassData;
import dev.matswuuu.wada.menu.battlepass.data.BattlePassItem;
import dev.matswuuu.wada.menu.battlepass.data.BattlePassLevel;
import dev.matswuuu.wada.menu.battlepass.data.BattlePassSettings;
import dev.matswuuu.wada.menu.battlepass.data.mission.BattlePassMission;
import dev.matswuuu.wada.menu.battlepass.data.mission.BattlePassMissionPeriod;
import gg.cristalix.wada.transfer.ModTransfer;
import io.netty.buffer.Unpooled;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerPostJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@ApiStatus.ScheduledForRemoval
@Deprecated
@Slf4j
public class BattlePassMenuModule implements Listener, IBattlePassMenuModule {

    /**
     * key - ID игрока
     * value - настройки меню
     */
    private final Map<UUID, BattlePassSettings> openSettings = new HashMap<>();

    private BattlePassSettings battlePassSettings;
    private BattlePassDataProvider dataProvider;
    private BattlePassInfoProvider infoProvider;

    public BattlePassMenuModule() {
        WadaAddons.registerBukkitEvents(this);
        WadaAddons.registerWadaChannel(WadaChannel.CLAIM_ITEM_BATTLE_PASS, (player, data) -> {
            UUID playerId = player.getUniqueId();
            int level = data.readInt();
            String tier = data.readString();
            BattlePassSettings settings = openSettings.get(playerId);

            BattlePassLevel levelData = settings.getLevels().get(level);
            BattlePassItem item = levelData.getItems().get(tier);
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

                Set<String> m = battlePassData.getClaimedRewards().get(level);
                if (m != null && m.contains(tier)) {
                    log.warn("VIOLATION. Player {} tried to claim already given reward for level {}, tier {}", playerId, level, tier);
                    return;
                }

                new PlayerClaimBattlePassItemEvent(player, item, level, tier).callEvent();
                updatePlayerData(player, battlePassData);
            });
        });
        WadaAddons.registerWadaChannel(WadaChannel.CLAIM_MISSION_XP_BATTLE_PASS, (player, data) -> {
            int periodIndex = data.readInt();
            int missionIndex = data.readInt();

            dataProvider.apply(player).thenAccept(battlePassData -> {
                BattlePassMissionPeriod period = battlePassData.getMissionPeriods().get(periodIndex);
                BattlePassMission mission = period.getMissions().get(missionIndex);

                if (mission.getProgress() < mission.getRequired()) {
                    log.warn("VIOLATION. Player {} tried to get reward for period {}, mission {}",
                            player.getUniqueId(), period, mission);
                    return;
                }

                mission.setCanGetReward(false);

                List<BattlePassLevel> levels = battlePassSettings.getLevels();
                int currentLevel = battlePassData.getLevel();
                int nextLevel = currentLevel <= levels.size() ?
                        levels.get(currentLevel - 1).getRequiredExperience() : -1;

                new PlayerGetBattlePassMissionXpEvent(player, period, mission, nextLevel).callEvent();
                updatePlayerData(player, battlePassData);
            });
        });
//        WadaAddons.registerWadaChannel(WadaChannel.CLAIM_ALL_MISSION_XP_BATTLE_PASS, (player, data) -> {
//            dataProvider.apply(player).thenAccept(battlePassData -> {
//                List<BattlePassLevel> levels = battlePassSettings.getLevels();
//
//                for (BattlePassMissionPeriod period : battlePassData.getMissionPeriods()) {
//                    for (BattlePassMission mission : period.getMissions()) {
//                        if (mission.getProgress() < mission.getRequired()) continue;
//
//                        mission.setCanGetReward(false);
//                        int currentLevel = battlePassData.getLevel();
//                        int nextLevel = currentLevel <= levels.size() ?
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
//            String tier = data.readString();
            PlayerBuyBattlePassEvent event = new PlayerBuyBattlePassEvent(player, null);
            event.callEvent();
            event.getUpdateFuture().thenRun(() -> updatePlayerData(player));
        });
        WadaAddons.registerWadaChannel(WadaChannel.GIFT_BATTLE_PASS, (player, data) -> {
//            String tier = data.readString();
            String targetNick = data.readString();
            new PlayerGiftBattlePassEvent(player, targetNick, null).callEvent();

            Player targetPlayer = Bukkit.getPlayer(targetNick);
            if (targetPlayer != null) {
                updatePlayerData(targetPlayer);
            }
        });
        WadaAddons.registerWadaChannel(WadaChannel.BATTLE_PASS_INFO_REQUEST, (player, data) -> {
            if (infoProvider == null) {
                throw new IllegalStateException("Battle pass info provider not set");
            }

            String response;

            int id = data.readInt();
            if (id == 0) {
                response = infoProvider.getBuyModalText(player);
            } else if (id == 1) {
                response = infoProvider.getGiftModalText(player);
            } else if (id == 2) {
                int levels = data.readInt();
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
            int levels = data.readInt();
            PlayerSkipLevelBattlePassEvent event = new PlayerSkipLevelBattlePassEvent(player, levels);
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
        for (Player player : players) {
            openSettings.put(player.getUniqueId(), battlePassSettings);
        }

        new ModTransfer()
                .writeByte(AddonsProtocolVersion.SETTINGS_BATTLE_PASS_MENU)
                .writeJson(battlePassSettings)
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
        new ModTransfer()
                .writeByte(AddonsProtocolVersion.DATA_BATTLE_PASS_MENU)
                .writeJson(battlePassData)
                .send(WadaChannel.PREFIX + WadaChannel.DATA_BATTLE_PASS_MENU, player);
    }

    @Override
    public void updatePlayerData(@NotNull Player... players) {
        for (Player player : players) {
            dataProvider.apply(player).thenAccept(battlePassData -> updatePlayerData(player, battlePassData));
        }
    }

    @EventHandler
    public void onPlayerPostJoin(PlayerPostJoinEvent event) {
        if (battlePassSettings != null) {
            Player player = event.getPlayer();
            sendSettings(battlePassSettings, player);
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        UUID playerId = event.getPlayer().getUniqueId();
        openSettings.remove(playerId);
    }

}
