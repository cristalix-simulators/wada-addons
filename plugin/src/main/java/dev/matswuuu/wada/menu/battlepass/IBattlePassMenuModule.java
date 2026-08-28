package dev.matswuuu.wada.menu.battlepass;

import dev.matswuuu.wada.menu.battlepass.data.BattlePassSettings;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;

@ApiStatus.ScheduledForRemoval
@Deprecated
public interface IBattlePassMenuModule {

    void setBattlePassSettings(@Nullable BattlePassSettings battlePassSettings);

    @Nullable
    BattlePassSettings getBattlePassSettings();

    void sendSettings(@NotNull BattlePassSettings battlePassSettings,
                      @NotNull Player... players);

    default void sendSettings(@NotNull BattlePassSettings battlePassSettings,
                              @NotNull Collection<Player> players) {
        sendSettings(battlePassSettings, players.toArray(new Player[0]));
    }

    void open(@NotNull Player... players);

    default void open(@NotNull Collection<Player> players) {
        open(players.toArray(new Player[0]));
    }

    void setPlayerDataProvider(@Nullable BattlePassDataProvider dataProvider);

    void setInfoProvider(@Nullable BattlePassInfoProvider infoProvider);

    void updatePlayerData(@NotNull Player... players);

    default void updatePlayerData(@NotNull Collection<Player> players) {
        updatePlayerData(players.toArray(new Player[0]));
    }

}
