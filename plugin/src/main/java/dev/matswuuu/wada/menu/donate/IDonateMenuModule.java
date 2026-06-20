package dev.matswuuu.wada.menu.donate;

import dev.matswuuu.wada.menu.donate.data.BalanceData;
import dev.matswuuu.wada.menu.donate.data.DonateSettings;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;

public interface IDonateMenuModule {

    void setDonateSettings(@Nullable DonateSettings donateSettings);

    void setDonateCustomizer(@Nullable DonateObjectCustomizer objectCustomizer);

    @Nullable
    DonateSettings getDonateSettings();

    void setBalanceProvider(@Nullable Function<UUID, CompletableFuture<BalanceData>> balanceProvider);

    void sendSettings(@NotNull DonateSettings donateSettings,
                      @NotNull Player... players);

    default void sendSettings(@NotNull DonateSettings donateSettings,
                              @NotNull Collection<Player> players) {
        sendSettings(donateSettings, players.toArray(new Player[0]));
    }

    void updateBalance(@NotNull Player... players);

    default void updateBalance(@NotNull Collection<Player> players) {
        updateBalance(players.toArray(new Player[0]));
    }

    void open(@NotNull Player... players);

    default void open(@NotNull Collection<Player> players) {
        open(players.toArray(new Player[0]));
    }

    void openItem(@NotNull String itemKey, @NotNull Player... players);

    default void openItem(@NotNull String itemKey, @NotNull Collection<Player> players) {
        openItem(itemKey, players.toArray(new Player[0]));
    }

}
