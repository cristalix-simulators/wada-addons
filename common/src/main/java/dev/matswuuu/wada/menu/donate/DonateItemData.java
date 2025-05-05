package dev.matswuuu.wada.menu.donate;

import lombok.Builder;
import lombok.Value;

import java.util.*;

@Builder
@Value
public class DonateItemData {

    @Builder.Default
    List<TagData> tags = new ArrayList<>();
    /**
     * URL или ResourceLocation
     */
    String image;
    String key;
    String name;
    String description;
    int price;
    ItemAmount amount;
    /**
     * Если true - будет кнопка "Подарить", при нажатии которой
     * откроется модальное окно с выбором игрока
     * Если false - кнопки не будет
     */
    boolean gift;

    public static class DonateItemDataBuilder {

        public DonateItemDataBuilder amount(ItemAmount amount) {
            this.amount = amount;
            return this;
        }

        public DonateItemDataBuilder amount(int amount) {
            return amount(Collections.singletonList(amount));
        }

        public DonateItemDataBuilder amount(List<Integer> amounts) {
            return amount(new ItemAmount.DropDown(amounts));
        }

        public DonateItemDataBuilder amount(int minAmount, int maxAmount) {
            return amount(new ItemAmount.Input(minAmount, maxAmount));
        }

    }

}
