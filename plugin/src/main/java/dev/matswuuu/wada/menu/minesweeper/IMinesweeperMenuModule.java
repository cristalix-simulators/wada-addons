package dev.matswuuu.wada.menu.minesweeper;

import dev.matswuuu.wada.menu.minesweeper.data.MinesweeperSettings;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface IMinesweeperMenuModule {

    void setSettings(@Nullable MinesweeperSettings settings);

    @Nullable
    MinesweeperSettings getSettings();

    void sendSettings(@NotNull MinesweeperSettings settings, @NotNull Player... players);

    void open(@NotNull Player... players);

}
