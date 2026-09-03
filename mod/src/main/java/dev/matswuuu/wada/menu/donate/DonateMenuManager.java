package dev.matswuuu.wada.menu.donate;

import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.matswuuu.wada.AbstractModule;
import dev.matswuuu.wada.AddonsProtocolVersion;
import dev.matswuuu.wada.WadaChannel;
import dev.matswuuu.wada.menu.donate.data.*;
import dev.matswuuu.wada.menu.donate.data.amount.DropDownItemAmount;
import dev.matswuuu.wada.menu.donate.data.amount.InputItemAmount;
import dev.matswuuu.wada.menu.donate.data.amount.ItemAmount;
import dev.matswuuu.wada.menu.donate.data.item.DonateItemData;
import dev.matswuuu.wada.menu.donate.data.item.SpecialItemData;
import dev.matswuuu.wada.menu.donate.data.price.DynamicItemPrice;
import dev.matswuuu.wada.menu.donate.data.price.ItemPrice;
import dev.matswuuu.wada.menu.donate.data.price.StaticItemPrice;
import dev.matswuuu.wada.menu.donate.event.BalanceDataUpdateEvent;
import dev.matswuuu.wada.menu.donate.modal.BuyItemModal;
import dev.matswuuu.wada.menu.donate.modal.GiftItemModal;
import dev.matswuuu.wada.menu.donate.modal.PromoCodeModal;
import dev.matswuuu.wada.util.GsonUtil;
import dev.matswuuu.wada.visual.display.Display;
import dev.matswuuu.wada.visual.display.item.ClientItemDisplay;
import dev.xdark.clientapi.item.ItemStack;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.element.button.AbstractButton;
import gg.cristalix.enginex.sound.Sound;
import gg.cristalix.enginex.sound.SoundPlayer;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class DonateMenuManager extends AbstractModule {

    private DonateMenu donateMenu;
    @Getter
    private DonateSettings donateSettings;
    @Getter
    private BalanceData balanceData = new BalanceData();

    private void setDonateSettings(DonateSettings donateSettings) {
        this.donateSettings = donateSettings;
        donateMenu = new DonateMenu(wada.getMenuManager(), this, donateSettings);
    }

    @Override
    public void init() {
        GsonUtil.configure(gsonBuilder -> {
            gsonBuilder.registerTypeAdapter(ItemPrice.class, (JsonDeserializer<ItemPrice>) (jsonElement, type, context) -> {
                JsonObject jsonObject = jsonElement.getAsJsonObject();
                int classType = jsonObject.get("type").getAsInt();
                JsonElement jsonPrice = jsonObject.get("price");
                if (classType == StaticItemPrice.TYPE) {
                    StaticItemPrice price = new StaticItemPrice();
                    for (Map.Entry<String, JsonElement> e : jsonPrice.getAsJsonObject().entrySet()) {
                        String currency = e.getKey();
                        int itemPrice = e.getValue().getAsInt();
                        price.addPrice(currency, itemPrice);
                    }
                    return price;
                } else if (classType == DynamicItemPrice.TYPE) {
                    DynamicItemPrice price = new DynamicItemPrice();
                    for (Map.Entry<String, JsonElement> e : jsonPrice.getAsJsonObject().entrySet()) {
                        String currency = e.getKey();
                        for (Map.Entry<String, JsonElement> e2 : e.getValue().getAsJsonObject().entrySet()) {
                            int amount = Integer.parseInt(e2.getKey());
                            int itemPrice = e2.getValue().getAsInt();
                            price.addPrice(currency, amount, itemPrice);
                        }
                    }
                    return price;
                }

                throw new IllegalArgumentException("Unknown class type: " + classType);
            });
            gsonBuilder.registerTypeAdapter(ItemAmount.class, (JsonDeserializer<ItemAmount>) (jsonElement, type, context) -> {
                JsonObject jsonObject = jsonElement.getAsJsonObject();
                if (jsonObject.has("amounts")) {
                    List<Integer> amounts = jsonObject.get("amounts").getAsJsonArray().asList().stream()
                            .map(JsonElement::getAsInt)
                            .collect(Collectors.toList());
                    return new DropDownItemAmount(amounts);
                } else {
                    int min = jsonObject.get("min").getAsInt();
                    int max = jsonObject.get("max").getAsInt();
                    return new InputItemAmount(min, max);
                }
            });
            gsonBuilder.registerTypeAdapter(DonateObject.class, (JsonDeserializer<DonateObject>) (jsonElement, type, context) -> {
                JsonObject jsonObject = jsonElement.getAsJsonObject();
                String classType = jsonObject.get("clazz").getAsString();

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
            gsonBuilder.registerTypeAdapter(Display.class, (JsonDeserializer<Display>) (jsonElement, type, context) -> {
                JsonObject jsonObject = jsonElement.getAsJsonObject();
                String typeValue = jsonObject.get("type").getAsString();
                Class<? extends Display> subclass = Display.REGISTRY.getSubclass(typeValue);
                if (subclass == null) {
                    throw new IllegalArgumentException("Unknown display type: " + typeValue);
                }
                return context.deserialize(jsonObject, subclass);
            });
        });

        registerChannel(WadaChannel.SETTINGS_DONATE_MENU, data -> {
            byte protocolVersion = data.readByte();
            if (protocolVersion == AddonsProtocolVersion.SETTINGS_DONATE_MENU) {
                String json = data.readString();
                DonateSettings settings = GsonUtil.fromJson(json, DonateSettings.class);
                setDonateSettings(settings);
            }
        });
        registerChannel(WadaChannel.OPEN_DONATE_MENU, data -> {
            byte protocolVersion = data.readByte();
            if (protocolVersion == AddonsProtocolVersion.OPEN_DONATE_MENU ||
                    protocolVersion == AddonsProtocolVersion.OPEN_DONATE_MENU_ITEM) {
                String json = data.readString();
                JsonArray array = GsonUtil.fromJson(json, JsonArray.class);
                Map<String, DonateObject> items = array.asList().stream()
                        .map(jsonElement -> GsonUtil.fromJson(jsonElement, DonateObject.class))
                        .collect(Collectors.toMap(DonateObject::getKey, v -> v));

                String itemKey = null;
                if (protocolVersion == AddonsProtocolVersion.OPEN_DONATE_MENU_ITEM) {
                    itemKey = data.readString();
                }

                for (DonateCategoryData category : donateSettings.getCategories()) {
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
            byte protocolVersion = data.readByte();
            if (protocolVersion == AddonsProtocolVersion.BALANCE_DONATE_MENU) {
                String json = data.readString();
                this.balanceData = GsonUtil.fromJson(json, BalanceData.class);
                Enginex.getComponentManager().fireComponentEvent(new BalanceDataUpdateEvent(balanceData));
            }
        });
        registerChannel(WadaChannel.ITEM_DONATE_MENU, data -> {
            byte protocolVersion = data.readByte();
            if (protocolVersion == AddonsProtocolVersion.ITEM_DONATE_MENU) {
                List<ContentItem> content = data.readCollection(ArrayList::new, receivedData -> {
                    Color rarityColor = receivedData.readColor();
                    String displayJson = receivedData.readString();
                    Display display = GsonUtil.fromJson(displayJson, Display.class);
                    return new ContentItem()
                            .setRarityColor(rarityColor)
                            .setDisplay(display)
                            .setTitle(receivedData.readString())
                            .setDescription(receivedData.readString())
                            .setAmount(receivedData.readInt());
                });
                BuyItemModal modal = donateMenu.getBuyItemModal();
                modal.setContent(content);
            }
        });
        registerChannel(WadaChannel.RESULT_BUY_DONATE_MENU, data -> {
            byte protocolVersion = data.readByte();
            if (protocolVersion == AddonsProtocolVersion.RESULT_BUY) {
                boolean success = data.readInt() == 0;

                BuyItemModal modal = donateMenu.getBuyItemModal();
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
            byte protocolVersion = data.readByte();
            if (protocolVersion == AddonsProtocolVersion.RESULT_GIFT) {
                boolean success = data.readInt() == 0;

                GiftItemModal modal = donateMenu.getGiftItemModal();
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
            byte protocolVersion = data.readByte();
            if (protocolVersion == AddonsProtocolVersion.RESULT_PROMO_CODE) {
                boolean success = data.readInt() == 0;

                PromoCodeModal modal = donateMenu.getPromoCodeModal();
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
