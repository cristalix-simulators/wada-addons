package dev.matswuuu.wada.menu.donate.element;

import dev.matswuuu.wada.menu.donate.DonateMenu;
import dev.matswuuu.wada.menu.donate.data.BalanceData;
import dev.matswuuu.wada.menu.donate.data.Currency;
import dev.matswuuu.wada.menu.donate.data.DonateSettings;
import dev.matswuuu.wada.menu.donate.event.BalanceDataUpdateEvent;
import dev.matswuuu.wada.util.WadaUtil;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;

public class BalanceLayout extends HorizontalLayout {

    private final DonateMenu donateMenu;

    public BalanceLayout(DonateMenu donateMenu) {
        this.donateMenu = donateMenu;
        setSpacing(14);
        registerEvents();
    }

    private void registerEvents() {
        registerEvent(BalanceDataUpdateEvent.class, event -> update(event.getBalanceData()));
    }

    public void update(BalanceData balanceData) {
        clearChildren();
        DonateSettings donateSettings = donateMenu.getDonateSettings();
        for (Currency currency : donateSettings.getCurrencies()) {
            if (currency.isHidden()) continue;

            String balance = WadaUtil.format(balanceData.getBalance(currency.getKey()));
            Text text = new Text(currency.getEmoji() + " " + balance)
                    .setTooltip(currency.getTooltip());
            addChild(text);
        }
    }

}
