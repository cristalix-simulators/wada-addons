package dev.matswuuu.wada.menu.donate.data.price;

import lombok.*;

import java.util.*;

@ToString
@Setter
@Getter
public class StaticItemPrice extends ItemPrice {

    public static final int TYPE = 0;

    private Map<String, Integer> price;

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
        Map<String, Integer> priceMap = new HashMap<>();
        for (Map.Entry<String, Integer> e : price.entrySet()) {
            priceMap.put(e.getKey(), e.getValue() * selectedAmount);
        }
        return priceMap;
    }

    public void addPrice(String currencyKey, int price) {
        this.price.put(currencyKey, price);
    }

}