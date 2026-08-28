package dev.matswuuu.wada.menu.stacktower;

import dev.matswuuu.wada.menu.stacktower.data.StackTowerSettings;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface IStackTowerMenuModule {

    void setSettings(@Nullable StackTowerSettings settings);

    @Nullable
    StackTowerSettings getSettings();

    void sendSettings(@NotNull StackTowerSettings settings, @NotNull Player... players);

    void open(@NotNull Player... players);

}
