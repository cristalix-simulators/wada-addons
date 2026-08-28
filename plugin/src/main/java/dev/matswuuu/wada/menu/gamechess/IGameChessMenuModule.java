package dev.matswuuu.wada.menu.gamechess;

import dev.matswuuu.wada.menu.gamechess.data.GameChessSettings;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface IGameChessMenuModule {

    void setSettings(@Nullable GameChessSettings settings);

    @Nullable
    GameChessSettings getSettings();

    void sendSettings(@NotNull GameChessSettings settings, @NotNull Player... players);

    void open(@NotNull Player... players);

}
