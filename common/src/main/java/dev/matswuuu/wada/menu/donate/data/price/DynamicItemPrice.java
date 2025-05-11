package dev.matswuuu.wada.menu.donate.data.price;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

@ToString
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DynamicItemPrice extends ItemPrice {

    public static final int TYPE = 1;

    Map<String, Map<Integer, Integer>> price;

    /**
     * key - количество предмета
     * value - его цена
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
        val priceMap = new HashMap<String, Integer>();
        for (val e : price.entrySet()) {
            priceMap.put(e.getKey(), e.getValue().get(selectedAmount));
        }
        return priceMap;
    }

    public void addPrice(String currencyKey, int amount, int price) {
        this.price.computeIfAbsent(currencyKey, k -> new HashMap<>()).put(amount, price);
    }

}