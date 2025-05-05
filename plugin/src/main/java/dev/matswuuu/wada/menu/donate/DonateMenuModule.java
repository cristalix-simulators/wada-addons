package dev.matswuuu.wada.menu.donate;

import dev.matswuuu.wada.AddonsProtocolVersion;
import dev.matswuuu.wada.WadaChannel;
import dev.matswuuu.wada.menu.IAddonsMenuManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerJoinEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.module.menu.IMenuManager;
import ru.cristalix.wada.module.menu.MenuManager;
import ru.cristalix.wada.util.ModTransfer;

import java.util.Objects;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DonateMenuModule implements IDonateMenuModule {

    IAddonsMenuManager menuManager;

    @NonFinal
    DonateSettings donateSettings;

    public DonateMenuModule(IAddonsMenuManager menuManager) {
        this.menuManager = menuManager;
    }

    @Override
    public Wada getWada() {
        return menuManager.getWada();
    }

    @Override
    public void setDonateSettings(@Nullable DonateSettings donateSettings) {
        this.donateSettings = donateSettings;
    }

    @Override
    public void sendSettings(@NotNull DonateSettings donateSettings,
                             @NotNull Player... players) {
        new ModTransfer()
                .writeByte(AddonsProtocolVersion.SETTINGS_DONATE_MENU)
                .writeJson(donateSettings)
                .send(WadaChannel.SETTINGS_DONATE_MENU, players);
    }

    @Override
    public void open(@NotNull Player... players) {
        new ModTransfer()
                .writeByte(AddonsProtocolVersion.OPEN_DONATE_MENU)
                .send(WadaChannel.OPEN_DONATE_MENU, players);
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        if (donateSettings != null) {
            val player = event.getPlayer();
            sendSettings(donateSettings, player);
        }
    }

}
