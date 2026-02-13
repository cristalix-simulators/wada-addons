package dev.matswuuu.wada.menu.donate.data;

import java.awt.print.Printable;
import java.math.BigDecimal;
import java.util.Currency;

class ExchangeRate {

    private final String fromCurrency;
    private final String toCurrency;
    private final BigDecimal rate;

    public ExchangeRate(String fromCurrency, String toCurrency, BigDecimal rate) {
        if (rate.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Rate must be greater than zero");
        }

        this.fromCurrency = fromCurrency;
        this.toCurrency = toCurrency;
        this.rate = rate;
    }

    public int convert(int amount) {
        return new BigDecimal(amount).multiply(rate).intValue();
    }

}
