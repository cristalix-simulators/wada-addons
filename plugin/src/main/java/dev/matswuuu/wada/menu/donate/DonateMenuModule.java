package dev.matswuuu.wada.menu.donate;

import dev.matswuuu.wada.AddonsProtocolVersion;
import dev.matswuuu.wada.WadaAddons;
import dev.matswuuu.wada.WadaChannel;
import dev.matswuuu.wada.event.donate.PlayerDonateEvent;
import dev.matswuuu.wada.event.donate.PlayerEnterPromoCodeEvent;
import dev.matswuuu.wada.event.donate.PlayerPurchaseGiftEvent;
import dev.matswuuu.wada.menu.AddonsMenuManager;
import dev.matswuuu.wada.menu.IAddonsMenuManager;
import dev.matswuuu.wada.menu.donate.data.BalanceData;
import dev.matswuuu.wada.menu.donate.data.DonateObject;
import dev.matswuuu.wada.menu.donate.data.DonateSettings;
import dev.matswuuu.wada.menu.donate.data.amount.DropDownItemAmount;
import dev.matswuuu.wada.menu.donate.data.amount.ItemAmount;
import dev.matswuuu.wada.menu.donate.data.amount.InputItemAmount;
import dev.matswuuu.wada.menu.donate.data.item.DonateItemData;
import dev.matswuuu.wada.menu.donate.data.item.SpecialItemData;
import dev.matswuuu.wada.visual.display.Display;
import dev.matswuuu.wada.visual.display.item.ItemDisplay;
import gg.cristalix.wada.transfer.ModTransfer;
import io.netty.buffer.Unpooled;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerPostJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Slf4j
public class DonateMenuModule implements Listener, IDonateMenuModule {

    /**
     * key - ID игрока
     * value - настройки меню
     */
    private final Map<UUID, DonateSettings> openSettings = new HashMap<>();

    private DonateSettings donateSettings;
    private Function<UUID, CompletableFuture<BalanceData>> balanceProvider;
    private DonateObjectCustomizer objectCustomizer;

    public DonateMenuModule() {
        WadaAddons.registerBukkitEvents(this);
        WadaAddons.registerWadaChannel(WadaChannel.REQUEST_ITEM_DONATE_MENU, (player, data) -> {
            DonateSettings donateSettings = getPlayerDonateSettings(player);
            String key = data.readString();
            DonateItemData itemData = getItemData(donateSettings, key);

            ModTransfer sendData = new ModTransfer()
                    .writeByte(AddonsProtocolVersion.ITEM_DONATE_MENU);
            sendData.writeCollection(itemData.getContent(), (transferData, v) -> {
                Display display = v.getDisplay();
                transferData.writeColor(v.getRarityColor())
                        .writeJson(display)
                        .writeString(v.getTitle())
                        .writeString(v.getDescription())
                        .writeInt(v.getAmount());
            });

            sendData.send(WadaChannel.PREFIX + WadaChannel.ITEM_DONATE_MENU, player);
        });
        WadaAddons.registerWadaChannel(WadaChannel.BUY_DONATE_MENU, (player, data) -> {
            DonateSettings donateSettings = getPlayerDonateSettings(player);
            UUID playerId = player.getUniqueId();
            String key = data.readString();
            int amount = data.readInt();
            String currencyKey = data.readString();
            DonateItemData itemData = getItemData(donateSettings, key);

            if (!isInRange(itemData, amount)) {
                log.warn("VIOLATION. Player {} tried to purchase impossible amount for key '{}'. Amount: {}", playerId, key, amount);
                return;
            }

            PlayerDonateEvent event = new PlayerDonateEvent(player, key, amount, currencyKey);
            event.callEvent();

            event.getResult().thenAccept(result -> {
                if (result == PlayerDonateEvent.Result.SUCCESS) {
                    updateBalance(player);
                }

                new ModTransfer()
                        .writeByte(AddonsProtocolVersion.RESULT_BUY)
                        .writeInt(result.ordinal())
                        .send(WadaChannel.PREFIX + WadaChannel.RESULT_BUY_DONATE_MENU, player);
            });
        });
        WadaAddons.registerWadaChannel(WadaChannel.GIFT_DONATE_MENU, (player, data) -> {
            DonateSettings donateSettings = getPlayerDonateSettings(player);
            UUID playerId = player.getUniqueId();
            String key = data.readString();
            int amount = data.readInt();
            String currencyKey = data.readString();
            String playerName = data.readString();
            DonateItemData itemData = getItemData(donateSettings, key);

            if (!isInRange(itemData, amount)) {
                log.warn("VIOLATION. Player {} tried to purchase gift with impossible amount for key '{}'. Amount: {}", playerId, key, amount);
                return;
            }

            PlayerPurchaseGiftEvent event = new PlayerPurchaseGiftEvent(player, key, amount, currencyKey, playerName);
            event.callEvent();

            event.getResult().thenAccept(result -> {
                if (result == PlayerDonateEvent.Result.SUCCESS) {
                    updateBalance(player);
                }

                new ModTransfer()
                        .writeByte(AddonsProtocolVersion.RESULT_GIFT)
                        .writeInt(result.ordinal())
                        .send(WadaChannel.PREFIX + WadaChannel.RESULT_GIFT_DONATE_MENU, player);
            });
        });
        WadaAddons.registerWadaChannel(WadaChannel.ENTER_PROMO_CODE, (player, data) -> {
            String promoCode = data.readString();
            PlayerEnterPromoCodeEvent event = new PlayerEnterPromoCodeEvent(player, promoCode);
            event.callEvent();
            new ModTransfer()
                    .writeByte(AddonsProtocolVersion.RESULT_PROMO_CODE)
                    .writeInt(event.getResult().ordinal())
                    .send(WadaChannel.PREFIX + WadaChannel.RESULT_PROMO_CODE, player);
        });
    }

    private DonateSettings getPlayerDonateSettings(Player player) {
        UUID playerId = player.getUniqueId();
        DonateSettings donateSettings = openSettings.get(playerId);
        if (donateSettings == null) {
            throw new IllegalStateException("Donate settings for player: " + playerId + " not found");
        }

        return donateSettings;
    }

    private DonateItemData getItemData(DonateSettings donateSettings, String key) {
        Stream<? extends DonateItemData> categoryItems = donateSettings.getCategories().stream()
                .flatMap(category -> category.getItems().stream())
                .filter(item -> key == null || item.getKey().equals(key));
        Stream<SpecialItemData> specialItems = donateSettings.getSpecial().stream()
                .filter(item -> key == null || item.getKey().equals(key));
        return Stream.concat(categoryItems, specialItems)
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
        ItemAmount itemAmount = itemData.getAmount();
        if (itemAmount instanceof DropDownItemAmount dropDown) {
            return dropDown.getAmounts().contains(amount);
        } else if (itemAmount instanceof InputItemAmount input) {
            return amount >= input.getMin() && amount <= input.getMax();
        }

        throw new IllegalArgumentException("Unhandled item amount for class " + itemAmount.getClass());
    }

    @Override
    public void setDonateSettings(@Nullable DonateSettings donateSettings) {
        if (donateSettings != null) {
            AddonsMenuManager.validate(donateSettings);
        }
        this.donateSettings = donateSettings;
    }

    @Override
    public void setDonateCustomizer(@Nullable DonateObjectCustomizer objectCustomizer) {
        this.objectCustomizer = objectCustomizer;
    }

    @Override
    public @Nullable DonateSettings getDonateSettings() {
        return donateSettings;
    }

    @Override
    public void setBalanceProvider(@Nullable Function<UUID, CompletableFuture<BalanceData>> balanceProvider) {
        this.balanceProvider = balanceProvider;
    }

    @SneakyThrows
    @Override
    public void sendSettings(@NotNull DonateSettings donateSettings,
                             @NotNull Player... players) {
        for (Player player : players) {
            openSettings.put(player.getUniqueId(), donateSettings);
        }

        new ModTransfer()
                .writeByte(AddonsProtocolVersion.SETTINGS_DONATE_MENU)
                .writeJson(donateSettings)
                .send(WadaChannel.PREFIX + WadaChannel.SETTINGS_DONATE_MENU, players);
    }

    @Override
    public void updateBalance(@NotNull Player... players) {
        for (Player player : players) {
            balanceProvider.apply(player.getUniqueId()).thenAccept(balanceData ->
                    new ModTransfer()
                            .writeByte(AddonsProtocolVersion.BALANCE_DONATE_MENU)
                            .writeJson(balanceData)
                            .send(WadaChannel.PREFIX + WadaChannel.BALANCE_DONATE_MENU, player)
            );
        }
    }

    private Set<DonateObject> applyCustomizer(Player player) {
        Set<DonateObject> items = donateSettings.getCategories().stream()
                .flatMap(category -> category.getItems().stream())
                .collect(Collectors.<DonateObject>toSet());
        items.addAll(donateSettings.getSpecial());
        items.addAll(donateSettings.getBanners());

        HashSet<DonateObject> updatedItems = new HashSet<>();
        for (DonateObject item : items) {
            DonateObject clone = item.copy();
            boolean updated = objectCustomizer.customize(player, clone);
            if (updated) {
                updatedItems.add(clone);
            }
        }
        return updatedItems;
    }

    @SneakyThrows
    @Override
    public void open(@NotNull Player... players) {
        updateBalance(players);

        for (Player player : players) {
            Set<DonateObject> updatedObjects = objectCustomizer == null ?
                    Collections.emptySet() : applyCustomizer(player);

            new ModTransfer()
                    .writeByte(AddonsProtocolVersion.OPEN_DONATE_MENU)
                    .writeJson(updatedObjects)
                    .send(WadaChannel.PREFIX + WadaChannel.OPEN_DONATE_MENU, player);
        }
    }

    @SneakyThrows
    @Override
    public void openItem(@NotNull String itemKey, @NotNull Player... players) {
        updateBalance(players);

        for (Player player : players) {
            Set<DonateObject> updatedObjects = objectCustomizer == null ?
                    Collections.emptySet() : applyCustomizer(player);

            new ModTransfer()
                    .writeByte(AddonsProtocolVersion.OPEN_DONATE_MENU_ITEM)
                    .writeJson(updatedObjects)
                    .writeString(itemKey)
                    .send(WadaChannel.PREFIX + WadaChannel.OPEN_DONATE_MENU, player);
        }
    }

    @EventHandler
    public void onPlayerPostJoin(PlayerPostJoinEvent event) {
        if (donateSettings != null) {
            Player player = event.getPlayer();
            sendSettings(donateSettings, player);
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        UUID playerId = event.getPlayer().getUniqueId();
        openSettings.remove(playerId);
    }

}
