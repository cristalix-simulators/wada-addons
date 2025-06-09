package dev.matswuuu.wada.menu.donate.element;

import dev.matswuuu.wada.menu.donate.data.BalanceData;
import dev.matswuuu.wada.menu.donate.DonateMenu;
import dev.matswuuu.wada.menu.donate.event.BalanceDataUpdateEvent;
import dev.matswuuu.wada.util.WadaUtil;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.Text;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BalanceLayout extends HorizontalLayout {

    DonateMenu donateMenu;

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
        val donateSettings = donateMenu.getDonateSettings();
        for (val currency : donateSettings.getCurrencies()) {
            if (currency.isHidden()) continue;

            val balance = WadaUtil.format(balanceData.getBalance(currency.getKey()));
            val text = new Text(currency.getEmoji() + " " + balance)
                    .setTooltip(currency.getTooltip());
            addChild(text);
        }
    }

}
