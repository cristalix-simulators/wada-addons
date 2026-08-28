package dev.matswuuu.wada.menu.donate.data.price;

import lombok.*;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

@ToString
@Setter
@Getter
public class DynamicItemPrice extends ItemPrice {

    public static final int TYPE = 1;

    private Map<String, Map<Integer, Integer>> price;

    /**
     * key - item amount
     * value - its price
     *
     * @param price map of currency key to amount/price mapping
     */
    public DynamicItemPrice(Map<String, Map<Integer, Integer>> price) {
        super(TYPE);
        this.price = price;
    }

    public DynamicItemPrice() {
        this(new HashMap<>());
    }

    @Override
    public Collection<String> getCurrencies() {
        return price.keySet();
    }

    @Override
    public Map<String, Integer> getPrice(int selectedAmount) {
        Map<String, Integer> priceMap = new HashMap<>();
        for (Map.Entry<String, Map<Integer, Integer>> e : price.entrySet()) {
            priceMap.put(e.getKey(), e.getValue().get(selectedAmount));
        }
        return priceMap;
    }

    public void addPrice(String currencyKey, int amount, int price) {
        this.price.computeIfAbsent(currencyKey, k -> new HashMap<>()).put(amount, price);
    }

}