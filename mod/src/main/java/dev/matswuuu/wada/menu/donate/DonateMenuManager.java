package dev.matswuuu.wada.menu.donate;

import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import dev.matswuuu.wada.AbstractModule;
import dev.matswuuu.wada.AddonsProtocolVersion;
import dev.matswuuu.wada.WadaChannel;
import dev.matswuuu.wada.menu.donate.data.*;
import dev.matswuuu.wada.menu.donate.data.amount.DropDownItemAmount;
import dev.matswuuu.wada.menu.donate.data.amount.InputItemAmount;
import dev.matswuuu.wada.menu.donate.data.amount.ItemAmount;
import dev.matswuuu.wada.menu.donate.data.item.DonateItemData;
import dev.matswuuu.wada.menu.donate.data.item.SpecialItemData;
import dev.matswuuu.wada.menu.donate.event.BalanceDataUpdateEvent;
import dev.matswuuu.wada.menu.donate.data.price.DynamicItemPrice;
import dev.matswuuu.wada.menu.donate.data.price.ItemPrice;
import dev.matswuuu.wada.menu.donate.data.price.StaticItemPrice;
import dev.matswuuu.wada.util.GsonUtil;
import gg.cristalix.enginex.sound.Sound;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.element.button.AbstractButton;
import gg.cristalix.enginex.sound.SoundPlayer;

import java.util.ArrayList;
import java.util.stream.Collectors;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class DonateMenuManager extends AbstractModule {

    DonateMenu donateMenu;
    @Getter
    DonateSettings donateSettings;
    @Getter
    BalanceData balanceData = new BalanceData();

    private void setDonateSettings(DonateSettings donateSettings) {
        this.donateSettings = donateSettings;
        donateMenu = new DonateMenu(wada.getMenuManager(), this, donateSettings);
    }

    @Override
    public void init() {
        GsonUtil.configure(gsonBuilder -> {
            gsonBuilder.registerTypeAdapter(ItemPrice.class, (JsonDeserializer<ItemPrice>) (jsonElement, type, context) -> {
                val jsonObject = jsonElement.getAsJsonObject();
                val classType = jsonObject.get("type").getAsInt();
                val jsonPrice = jsonObject.get("price");
                if (classType == StaticItemPrice.TYPE) {
                    val price = new StaticItemPrice();
                    for (val e : jsonPrice.getAsJsonObject().entrySet()) {
                        val currency = e.getKey();
                        val itemPrice = e.getValue().getAsInt();
                        price.addPrice(currency, itemPrice);
                    }
                    return price;
                } else if (classType == DynamicItemPrice.TYPE) {
                    val price = new DynamicItemPrice();
                    for (val e : jsonPrice.getAsJsonObject().entrySet()) {
                        val currency = e.getKey();
                        for (val e2 : e.getValue().getAsJsonObject().entrySet()) {
                            val amount = Integer.parseInt(e2.getKey());
                            val itemPrice = e2.getValue().getAsInt();
                            price.addPrice(currency, amount, itemPrice);
                        }
                    }
                    return price;
                }

                throw new IllegalArgumentException("Unknown class type: " + classType);
            });
            gsonBuilder.registerTypeAdapter(ItemAmount.class, (JsonDeserializer<ItemAmount>) (jsonElement, type, context) -> {
                val jsonObject = jsonElement.getAsJsonObject();
                if (jsonObject.has("amounts")) {
                    val amounts = jsonObject.get("amounts").getAsJsonArray().asList().stream()
                            .map(JsonElement::getAsInt)
                            .collect(Collectors.toList());
                    return new DropDownItemAmount(amounts);
                } else {
                    val min = jsonObject.get("min").getAsInt();
                    val max = jsonObject.get("max").getAsInt();
                    return new InputItemAmount(min, max);
                }
            });
            gsonBuilder.registerTypeAdapter(DonateObject.class, (JsonDeserializer<DonateObject>) (jsonElement, type, context) -> {
                val jsonObject = jsonElement.getAsJsonObject();
                val classType = jsonObject.get("clazz").getAsString();

                switch (classType) {
                    case "item":
                        return context.deserialize(jsonObject, DonateItemData.class);
                    case "special":
                        return context.deserialize(jsonObject, SpecialItemData.class);
                    case "banner":
                        return context.deserialize(jsonObject, BannerData.class);
                    default:
                        throw new IllegalArgumentException("Unknown class type: " + classType);
                }
            });
        });

        registerChannel(WadaChannel.SETTINGS_DONATE_MENU, data -> {
            val protocolVersion = data.readByte();
            if (protocolVersion == AddonsProtocolVersion.SETTINGS_DONATE_MENU) {
                val json = data.readString();
                val settings = GsonUtil.fromJson(json, DonateSettings.class);
                setDonateSettings(settings);
            }
        });
        registerChannel(WadaChannel.OPEN_DONATE_MENU, data -> {
            val protocolVersion = data.readByte();
            if (protocolVersion == AddonsProtocolVersion.OPEN_DONATE_MENU ||
                    protocolVersion == AddonsProtocolVersion.OPEN_DONATE_MENU_ITEM) {
                val json = data.readString();
                val array = GsonUtil.fromJson(json, JsonArray.class);
                val items = array.asList().stream()
                        .map(jsonElement -> GsonUtil.fromJson(jsonElement, DonateObject.class))
                        .collect(Collectors.toMap(DonateObject::getKey, v -> v));

                String itemKey = null;
                if (protocolVersion == AddonsProtocolVersion.OPEN_DONATE_MENU_ITEM) {
                    itemKey = data.readString();
                }

                for (val category : donateSettings.getCategories()) {
                    category.getItems().replaceAll(existing ->
                            (DonateItemData) items.getOrDefault(existing.getKey(), existing));
                }
                donateSettings.getSpecial().replaceAll(existing ->
                        (SpecialItemData) items.getOrDefault(existing.getKey(), existing));
                donateSettings.getBanners().replaceAll(existing ->
                        (BannerData) items.getOrDefault(existing.getKey(), existing));

                setDonateSettings(donateSettings);
                Enginex.getComponentManager().fireComponentEvent(new BalanceDataUpdateEvent(balanceData));
                donateMenu.open();
                if (itemKey != null) {
                    donateMenu.openItem(itemKey);
                }
            }
        });
        registerChannel(WadaChannel.BALANCE_DONATE_MENU, data -> {
            val protocolVersion = data.readByte();
            if (protocolVersion == AddonsProtocolVersion.BALANCE_DONATE_MENU) {
                val json = data.readString();
                this.balanceData = GsonUtil.fromJson(json, BalanceData.class);
                Enginex.getComponentManager().fireComponentEvent(new BalanceDataUpdateEvent(balanceData));
            }
        });
        registerChannel(WadaChannel.ITEM_DONATE_MENU, data -> {
            val protocolVersion = data.readByte();
            if (protocolVersion == AddonsProtocolVersion.ITEM_DONATE_MENU) {
                val content = data.readCollection(ArrayList::new, receivedData -> {
                    val isItemStack = receivedData.readBoolean();
                    val rarityColor = receivedData.readColor();

                    if (isItemStack) {
                        val itemStack = receivedData.readItem();
                        return new ContentItem()
                                .setItemStack(itemStack)
                                .setRarityColor(rarityColor);
                    } else {
                        val image = receivedData.readString();
                        val title = receivedData.readString();
                        val description = receivedData.readString();
                        val amount = receivedData.readInt();
                        return new ContentItem()
                                .setImage(image)
                                .setTitle(title)
                                .setDescription(description)
                                .setAmount(amount)
                                .setRarityColor(rarityColor);
                    }
                });
                val modal = donateMenu.getBuyItemModal();
                modal.setContent(content);
            }
        });
        registerChannel(WadaChannel.RESULT_BUY_DONATE_MENU, data -> {
            val protocolVersion = data.readByte();
            if (protocolVersion == AddonsProtocolVersion.RESULT_BUY) {
                val success = data.readInt() == 0;

                val modal = donateMenu.getBuyItemModal();
                modal.getElementById("buy-topUp-button", AbstractButton.class).setActive(true);
                if (success) {
                    SoundPlayer.play(DonateMenu.SUCCESS);
                    modal.close();
                } else {
                    SoundPlayer.play(Sound.NOTE_BASS);
                }
            }
        });
        registerChannel(WadaChannel.RESULT_GIFT_DONATE_MENU, data -> {
            val protocolVersion = data.readByte();
            if (protocolVersion == AddonsProtocolVersion.RESULT_GIFT) {
                val success = data.readInt() == 0;

                val modal = donateMenu.getGiftItemModal();
                modal.getElementById("gift-topUp-button", AbstractButton.class).setActive(true);
                if (success) {
                    SoundPlayer.play(DonateMenu.SUCCESS);
                    modal.close();
                } else {
                    SoundPlayer.play(Sound.NOTE_BASS);
                }
            }
        });
        registerChannel(WadaChannel.RESULT_PROMO_CODE, data -> {
            val protocolVersion = data.readByte();
            if (protocolVersion == AddonsProtocolVersion.RESULT_PROMO_CODE) {
                val success = data.readInt() == 0;

                val modal = donateMenu.getPromoCodeModal();
                modal.getElementById("apply-button", AbstractButton.class).setActive(true);
                if (success) {
                    SoundPlayer.play(DonateMenu.SUCCESS);
                    modal.close();
                } else {
                    SoundPlayer.play(Sound.NOTE_BASS);
                    donateMenu.getPromoCodeModal().getInput().playFailAnimation();
                }
            }
        });
    }

    @Override
    public void load() {
    }

    @Override
    public void unload() {
        donateMenu = null;
    }

}
