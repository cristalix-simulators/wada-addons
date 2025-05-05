package dev.matswuuu.wada.menu.donate;

import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import ru.cristalix.wada.module.IModule;

import java.util.Collection;

public interface IDonateMenuModule extends IModule {

    void setDonateSettings(@Nullable DonateSettings donateSettings);

    void sendSettings(@NotNull DonateSettings donateSettings,
                      @NotNull Player... players);

    default void sendSettings(@NotNull DonateSettings donateSettings,
                              @NotNull Collection<Player> players) {
        sendSettings(donateSettings, players.toArray(new Player[0]));
    }

    void open(@NotNull Player... players);

    default void open(@NotNull Collection<Player> players) {
        open(players.toArray(new Player[0]));
    }

}
