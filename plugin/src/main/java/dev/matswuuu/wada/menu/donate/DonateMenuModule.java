package dev.matswuuu.wada.menu.donate;

import dev.matswuuu.wada.AddonsProtocolVersion;
import dev.matswuuu.wada.WadaChannel;
import dev.matswuuu.wada.event.PlayerDonateEvent;
import dev.matswuuu.wada.menu.IAddonsMenuManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.module.menu.IMenuManager;
import ru.cristalix.wada.module.menu.MenuManager;
import ru.cristalix.wada.module.menu.top.TopMenuModule;
import ru.cristalix.wada.module.menu.top.event.GlobalTopRequestEvent;
import ru.cristalix.wada.util.ModTransfer;

import java.util.*;

@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DonateMenuModule implements IDonateMenuModule {

    /**
     * key - ID игрока
     * value - открытое меню
     */
    Map<UUID, DonateSettings> openSettings = new HashMap<>();
    IAddonsMenuManager menuManager;

    @NonFinal
    DonateSettings donateSettings;

    public DonateMenuModule(IAddonsMenuManager menuManager) {
        this.menuManager = menuManager;
        Wada.registerWadaChannel(WadaChannel.BUY_DONATE_MENU, (player, data) -> {
            val playerId = player.getUniqueId();
            val donateSettings = openSettings.get(playerId);
            if (donateSettings == null) {
                log.warn("Donate settings for player {} not found", playerId);
                return;
            }

            val key = data.readString();
            val amount = data.readInt();
            val itemData = getItemData(donateSettings, key);
            if (!isInRange(itemData, amount)) {
                log.warn("Player {} tried to purchase impossible amount for key '{}'. Amount: {}", playerId, key, amount);
                return;
            }

            new PlayerDonateEvent(player, key, amount).callEvent();
        });
    }

    private DonateItemData getItemData(DonateSettings donateSettings, String key) {
        return donateSettings.getCategories().stream()
                .flatMap(category -> category.getItems().stream())
                .filter(item -> item.getKey().equals(key))
                .findFirst()
                .orElseThrow(() -> new IllformedLocaleException("No item found for key " + key));
    }

    /**
     * Проверяет возможно ли купить количество, указанное игроком
     * @param itemData Настройки предмета
     * @param amount Количество, указанное игроком
     * @return true - если возможно, false - если нет
     */
    private boolean isInRange(DonateItemData itemData, int amount) {
        val itemAmount = itemData.getAmount();
        if (itemAmount instanceof ItemAmount.DropDown) {
            val dropDown = (ItemAmount.DropDown) itemAmount;
            return dropDown.getAmounts().contains(amount);
        } else if (itemAmount instanceof ItemAmount.Input) {
            val input = (ItemAmount.Input) itemAmount;
            return amount >= input.getMin() && amount <= input.getMax();
        }

        throw new IllegalArgumentException("Unhandled item amount for class " + itemAmount.getClass());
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
        for (val player : players) {
            openSettings.put(player.getUniqueId(), donateSettings);
        }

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

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        val playerId = event.getPlayer().getUniqueId();
        openSettings.remove(playerId);
    }

}
