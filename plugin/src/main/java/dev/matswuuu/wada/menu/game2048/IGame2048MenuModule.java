package dev.matswuuu.wada.menu.game2048;

import dev.matswuuu.wada.menu.game2048.data.Game2048Settings;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface IGame2048MenuModule {

    void setSettings(@Nullable Game2048Settings settings);

    @Nullable
    Game2048Settings getSettings();

    void sendSettings(@NotNull Game2048Settings settings, @NotNull Player... players);

    void open(@NotNull Player... players);

}
