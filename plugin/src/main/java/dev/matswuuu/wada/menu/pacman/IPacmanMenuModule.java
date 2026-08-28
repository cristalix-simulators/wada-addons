package dev.matswuuu.wada.menu.pacman;

import dev.matswuuu.wada.menu.pacman.data.PacmanSettings;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface IPacmanMenuModule {

    void setSettings(@Nullable PacmanSettings settings);

    @Nullable
    PacmanSettings getSettings();

    void sendSettings(@NotNull PacmanSettings settings, @NotNull Player... players);

    void open(@NotNull Player... players);

}
