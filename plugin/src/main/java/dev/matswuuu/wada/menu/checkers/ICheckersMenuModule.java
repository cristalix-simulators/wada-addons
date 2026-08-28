package dev.matswuuu.wada.menu.checkers;

import dev.matswuuu.wada.menu.checkers.data.CheckersSettings;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface ICheckersMenuModule {

    void setSettings(@Nullable CheckersSettings settings);

    @Nullable
    CheckersSettings getSettings();

    void sendSettings(@NotNull CheckersSettings settings, @NotNull Player... players);

    void open(@NotNull Player... players);

}
