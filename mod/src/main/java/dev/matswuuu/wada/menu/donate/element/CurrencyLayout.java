package dev.matswuuu.wada.menu.donate.element;

import dev.matswuuu.wada.menu.donate.BalanceData;
import lombok.val;
import ru.cristalix.enginex.element.HorizontalLayout;
import ru.cristalix.enginex.element.Text;

public class CurrencyLayout extends HorizontalLayout {

    public CurrencyLayout() {
        setSpacing(14);
    }

    public void update(BalanceData balanceData) {
        clearChildren();
        for (val currency : balanceData.getCurrencies()) {
            val text = new Text(currency.getEmoji() + " " + currency.getAmount())
                    .setTooltip(currency.getTooltip());
            addChild(text);
        }
    }

}
