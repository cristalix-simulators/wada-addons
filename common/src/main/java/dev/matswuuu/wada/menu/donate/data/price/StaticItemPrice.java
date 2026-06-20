package dev.matswuuu.wada.menu.donate.data.price;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.*;

@ToString
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class StaticItemPrice extends ItemPrice {

    public static final int TYPE = 0;

    Map<String, Integer> price;

    /**
     * key - currency key
     * value - price in that currency
     *
     * @param price map of currency key to price
     */
    public StaticItemPrice(Map<String, Integer> price) {
        super(TYPE);
        this.price = price;
    }

    public StaticItemPrice() {
        this(new LinkedHashMap<>());
    }

    @Override
    public Collection<String> getCurrencies() {
        return price.keySet();
    }

    @Override
    public Map<String, Integer> getPrice(int selectedAmount) {
        val priceMap = new HashMap<String, Integer>();
        for (val e : price.entrySet()) {
            priceMap.put(e.getKey(), e.getValue() * selectedAmount);
        }
        return priceMap;
    }

    public void addPrice(String currencyKey, int price) {
        this.price.put(currencyKey, price);
    }

}