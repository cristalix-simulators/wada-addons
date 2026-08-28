package dev.matswuuu.wada.menu.tictactoe;

import dev.matswuuu.wada.menu.tictactoe.data.TicTacToeSettings;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface ITicTacToeMenuModule {

    void setSettings(@Nullable TicTacToeSettings settings);

    @Nullable
    TicTacToeSettings getSettings();

    void sendSettings(@NotNull TicTacToeSettings settings, @NotNull Player... players);

    void open(@NotNull Player... players);

}
