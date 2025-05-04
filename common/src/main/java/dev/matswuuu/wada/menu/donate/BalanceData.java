package dev.matswuuu.wada.menu.donate;

import lombok.Builder;
import lombok.Value;

import java.util.ArrayList;
import java.util.List;

@Builder
@Value
public class BalanceData {

    /**
     * Кристаллики, бонусы и прочая валюта.
     * Используется на моде для проверки достаточно ли у игрока
     * денег на покупку чего-то. Необходимо для анимаций
     */
    int total;
    @Builder.Default
    List<Currency> currencies = new ArrayList<>();

    @Builder
    @Value
    public static class Currency {

        String emoji;
        int amount;
        String tooltip;

    }

}
