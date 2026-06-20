package dev.matswuuu.wada.menu.donate;

import dev.matswuuu.wada.AddonsProtocolVersion;
import dev.matswuuu.wada.WadaAddons;
import dev.matswuuu.wada.WadaChannel;
import dev.matswuuu.wada.event.donate.PlayerDonateEvent;
import dev.matswuuu.wada.event.donate.PlayerEnterPromoCodeEvent;
import dev.matswuuu.wada.event.donate.PlayerPurchaseGiftEvent;
import dev.matswuuu.wada.menu.donate.data.BalanceData;
import dev.matswuuu.wada.menu.donate.data.DonateObject;
import dev.matswuuu.wada.menu.donate.data.DonateSettings;
import dev.matswuuu.wada.menu.donate.data.amount.DropDownItemAmount;
import dev.matswuuu.wada.menu.donate.data.amount.InputItemAmount;
import dev.matswuuu.wada.menu.donate.data.item.DonateItemData;
import gg.cristalix.wada.transfer.ModTransfer;
import io.netty.buffer.Unpooled;
import lombok.AccessLevel;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerPostJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DonateMenuModule implements Listener, IDonateMenuModule {

    /**
     * key - ID игрока
     * value - настройки меню
     */
    final Map<UUID, DonateSettings> openSettings = new HashMap<>();

    DonateSettings donateSettings;
    Function<UUID, CompletableFuture<BalanceData>> balanceProvider;
    DonateObjectCustomizer objectCustomizer;

    public DonateMenuModule() {
        WadaAddons.registerBukkitEvents(this);
        WadaAddons.registerWadaChannel(WadaChannel.REQUEST_ITEM_DONATE_MENU, (player, data) -> {
            val donateSettings = getPlayerDonateSettings(player);
            val key = data.readString();
            val itemData = getItemData(donateSettings, key);

            val sendData = new ModTransfer()
                    .writeByte(AddonsProtocolVersion.ITEM_DONATE_MENU);
            sendData.writeCollection(itemData.getContent(), (transferData, v) -> {
                val isItemStack = v.getItemStack() != null;
                transferData.writeBoolean(isItemStack)
                        .writeColor(v.getRarityColor());

                if (isItemStack) {
                    transferData.writeItem(v.getItemStack());
                } else {
                    transferData.writeString(v.getImage())
                            .writeString(v.getTitle())
                            .writeString(v.getDescription())
                            .writeInt(v.getAmount());
                }
            });

            sendData.send(WadaChannel.PREFIX + WadaChannel.ITEM_DONATE_MENU, player);
        });
        WadaAddons.registerWadaChannel(WadaChannel.BUY_DONATE_MENU, (player, data) -> {
            val donateSettings = getPlayerDonateSettings(player);
            val playerId = player.getUniqueId();
            val key = data.readString();
            val amount = data.readInt();
            val currencyKey = data.readString();
            val itemData = getItemData(donateSettings, key);

            if (!isInRange(itemData, amount)) {
                log.warn("VIOLATION. Player {} tried to purchase impossible amount for key '{}'. Amount: {}", playerId, key, amount);
                return;
            }

            val event = new PlayerDonateEvent(player, key, amount, currencyKey);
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
            val donateSettings = getPlayerDonateSettings(player);
            val playerId = player.getUniqueId();
            val key = data.readString();
            val amount = data.readInt();
            val currencyKey = data.readString();
            val playerName = data.readString();
            val itemData = getItemData(donateSettings, key);

            if (!isInRange(itemData, amount)) {
                log.warn("VIOLATION. Player {} tried to purchase gift with impossible amount for key '{}'. Amount: {}", playerId, key, amount);
                return;
            }

            val event = new PlayerPurchaseGiftEvent(player, key, amount, currencyKey, playerName);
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
            val promoCode = data.readString();
            val event = new PlayerEnterPromoCodeEvent(player, promoCode);
            event.callEvent();
            new ModTransfer()
                    .writeByte(AddonsProtocolVersion.RESULT_PROMO_CODE)
                    .writeInt(event.getResult().ordinal())
                    .send(WadaChannel.PREFIX + WadaChannel.RESULT_PROMO_CODE, player);
        });
    }

    private DonateSettings getPlayerDonateSettings(Player player) {
        val playerId = player.getUniqueId();
        val donateSettings = openSettings.get(playerId);
        if (donateSettings == null) {
            throw new IllegalStateException("Donate settings for player: " + playerId + " not found");
        }

        return donateSettings;
    }

    private Stream<DonateItemData> getItemStream(DonateSettings donateSettings, String key) {
        val categoryItems = donateSettings.getCategories().stream()
                .flatMap(category -> category.getItems().stream())
                .filter(item -> key == null || item.getKey().equals(key));
        val specialItems = donateSettings.getSpecial().stream()
                .filter(item -> key == null || item.getKey().equals(key));
        return Stream.concat(categoryItems, specialItems);
    }

    private DonateItemData getItemData(DonateSettings donateSettings, String key) {
        return getItemStream(donateSettings, key)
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
        if (itemAmount instanceof DropDownItemAmount) {
            val dropDown = (DropDownItemAmount) itemAmount;
            return dropDown.getAmounts().contains(amount);
        } else if (itemAmount instanceof InputItemAmount) {
            val input = (InputItemAmount) itemAmount;
            return amount >= input.getMin() && amount <= input.getMax();
        }

        throw new IllegalArgumentException("Unhandled item amount for class " + itemAmount.getClass());
    }

    @Override
    public void setDonateSettings(@Nullable DonateSettings donateSettings) {
        this.donateSettings = donateSettings;

        if (donateSettings != null) {
            val duplicate = getItemStream(donateSettings, null)
                    .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()))
                    .entrySet().stream()
                    .filter(e -> e.getValue() > 1)
                    .map(e -> e.getKey().getKey())
                    .collect(Collectors.toList());
            if (!duplicate.isEmpty()) {
                throw new IllegalStateException("Duplicate items keys: " + duplicate);
            }
        }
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
        for (val player : players) {
            openSettings.put(player.getUniqueId(), donateSettings);
        }

        new ModTransfer()
                .writeByte(AddonsProtocolVersion.SETTINGS_DONATE_MENU)
                .writeJson(donateSettings)
                .send(WadaChannel.PREFIX + WadaChannel.SETTINGS_DONATE_MENU, players);
    }

    @Override
    public void updateBalance(@NotNull Player... players) {
        for (val player : players) {
            balanceProvider.apply(player.getUniqueId()).thenAccept(balanceData ->
                    new ModTransfer()
                            .writeByte(AddonsProtocolVersion.BALANCE_DONATE_MENU)
                            .writeJson(balanceData)
                            .send(WadaChannel.PREFIX + WadaChannel.BALANCE_DONATE_MENU, player)
            );
        }
    }

    private Set<DonateObject> applyCustomizer(Player player) {
        val items = donateSettings.getCategories().stream()
                .flatMap(category -> category.getItems().stream())
                .collect(Collectors.<DonateObject>toSet());
        items.addAll(donateSettings.getSpecial());
        items.addAll(donateSettings.getBanners());

        val updatedItems = new HashSet<DonateObject>();
        for (val item : items) {
            val clone = item.copy();
            val updated = objectCustomizer.customize(player, clone);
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

        for (val player : players) {
            val updatedObjects = objectCustomizer == null ?
                    Collections.EMPTY_SET : applyCustomizer(player);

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

        for (val player : players) {
            val updatedObjects = objectCustomizer == null ?
                    Collections.EMPTY_SET : applyCustomizer(player);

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
