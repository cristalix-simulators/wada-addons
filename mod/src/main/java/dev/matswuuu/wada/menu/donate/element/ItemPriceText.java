package dev.matswuuu.wada.menu.donate.element;

import dev.matswuuu.wada.menu.donate.data.BalanceData;
import dev.matswuuu.wada.menu.donate.data.Currency;
import dev.matswuuu.wada.menu.donate.DonateMenu;
import dev.matswuuu.wada.menu.donate.data.DonateSettings;
import dev.matswuuu.wada.menu.donate.data.item.DonateItemData;
import dev.matswuuu.wada.menu.donate.event.BalanceDataUpdateEvent;
import dev.matswuuu.wada.util.WadaUtil;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.Text;

import java.util.ArrayList;
import java.util.List;

public class ItemPriceText extends Text {

    private final DonateMenu donateMenu;
    private final DonateItemData itemData;
    private final List<String> currencyList;

    private int currentIndex;

    private int selectedAmount;
    private BalanceData balanceData;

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
        boolean purchased = balanceData.getPurchasedItems().contains(itemData.getKey());
        if (purchased) return "§a\uE3F2 Куплено";

        Currency currency = donateSettings.getCurrency(currencyKey);
        if (currency == null) {
            throw new IllegalArgumentException("No currency found for " + currencyKey);
        }

        Integer originalPrice = itemData.getPrice().getPrice(amount).get(currencyKey);
        double discount = itemData.getDiscount();
        int price = (int) (originalPrice * (1 - discount));
        String color = balanceData.getBalance(currencyKey) >= price ? "§a" : "§c";

        String priceText;
        if (discount == 0) {
            priceText = color + WadaUtil.format(price);
        } else {
            priceText = "§7§m" + originalPrice + "§r " + color + WadaUtil.format(price);
        }

        return currency.getEmoji() + " " + priceText;
    }

    private void registerEvents() {
        registerEvent(BalanceDataUpdateEvent.class, event -> updateText(event.getBalanceData()));
    }

    public void updateText(int selectedAmount, BalanceData balanceData) {
        this.selectedAmount = selectedAmount;
        this.balanceData = balanceData;

        if (balanceData != null) {
            String currencyKey = currencyList.get(currentIndex);
            DonateSettings donateSettings = donateMenu.getDonateSettings();
            setValue(format(itemData, donateSettings, balanceData, currencyKey, selectedAmount));
        }
    }

    public void updateText(BalanceData balanceData) {
        updateText(selectedAmount, balanceData);
    }

}
