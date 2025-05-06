package dev.matswuuu.wada.menu.donate;

import lombok.EqualsAndHashCode;
import lombok.Value;

import java.util.List;
import java.util.Map;

public abstract class ItemPrice {

    abstract int getPrice(int selectedAmount);

    @EqualsAndHashCode(callSuper = true)
    @Value
    public static class Static extends ItemPrice {

        int price;

        @Override
        int getPrice(int selectedAmount) {
            return price * selectedAmount;
        }

    }

    @EqualsAndHashCode(callSuper = true)
    @Value
    public static class Scalable extends ItemPrice {

        /**
         * key - количество предмета
         * value - его цена
         */
        Map<Integer, Integer> price;

        @Override
        int getPrice(int selectedAmount) {
            return price.get(selectedAmount);
        }

    }

}