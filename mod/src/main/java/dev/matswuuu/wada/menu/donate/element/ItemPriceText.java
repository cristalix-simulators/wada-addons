package dev.matswuuu.wada.menu.donate.element;

import dev.matswuuu.wada.menu.donate.data.BalanceData;
import dev.matswuuu.wada.menu.donate.DonateMenu;
import dev.matswuuu.wada.menu.donate.data.DonateSettings;
import dev.matswuuu.wada.menu.donate.data.item.DonateItemData;
import dev.matswuuu.wada.menu.donate.event.BalanceDataUpdateEvent;
import dev.matswuuu.wada.util.WadaUtil;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.Text;

import java.util.ArrayList;
import java.util.List;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ItemPriceText extends Text {

    DonateMenu donateMenu;
    DonateItemData itemData;
    List<String> currencyList;

    @NonFinal
    int currentIndex;

    @NonFinal
    int selectedAmount;
    @NonFinal
    BalanceData balanceData;

    public ItemPriceText(DonateMenu donateMenu, DonateItemData itemData) {
        this.donateMenu = donateMenu;
        this.itemData = itemData;
        this.currencyList = new ArrayList<>(itemData.getPrice().getCurrencies());

        updateText(itemData.getAmount().getMin(), null);
        registerEvents();

        Enginex.getTimerManager().every(5, self -> {
            currentIndex++;
            if (currentIndex >= currencyList.size()) {
                currentIndex = 0;
            }

            if (currencyList.size() != 1) {
                Animation.play(this, "alpha", 0.26, (e, progress) -> e.setAlpha(1 - progress))
                        .playAfter(0, (e, progress) -> updateText(selectedAmount, balanceData))
                        .playAfter(0.26, AbstractElement::setAlpha);
            }
        });
    }

    public static String format(DonateItemData itemData,
                                DonateSettings donateSettings,
                                BalanceData balanceData,
                                String currencyKey,
                                int amount) {
        val purchased = balanceData.getPurchasedItems().contains(itemData.getKey());
        if (purchased) return "§a\uE3F2 Куплено";

        val currency = donateSettings.getCurrency(currencyKey);
        if (currency == null) {
            throw new IllegalArgumentException("No currency found for " + currencyKey);
        }

        val originalPrice = itemData.getPrice().getPrice(amount).get(currencyKey);
        val discount = itemData.getDiscount();
        val price = (int) (originalPrice * (1 - discount));
        val color = balanceData.getBalance(currencyKey) >= price ? "§a" : "§c";

        String priceText;
        if (discount == 0) {
            priceText = color + WadaUtil.format(price);
        } else {
            priceText = "§7§m" + originalPrice + "§r " + color + WadaUtil.format(price);
        }

        return currency.getEmoji() + " " + priceText;
    }

    private void registerEvents() {
        registerEvent(BalanceDataUpdateEvent.class,
                event -> updateText(event.getBalanceData()));
    }

    public void updateText(int selectedAmount, BalanceData balanceData) {
        this.selectedAmount = selectedAmount;
        this.balanceData = balanceData;

        if (balanceData != null) {
            val currencyKey = currencyList.get(currentIndex);
            val donateSettings = donateMenu.getDonateSettings();
            setValue(format(itemData, donateSettings, balanceData, currencyKey, selectedAmount));
        }
    }

    public void updateText(BalanceData balanceData) {
        updateText(selectedAmount, balanceData);
    }

}
