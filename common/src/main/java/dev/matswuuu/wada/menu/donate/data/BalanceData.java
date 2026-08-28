package dev.matswuuu.wada.menu.donate.data;

import lombok.*;
import lombok.experimental.Accessors;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Range;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@Builder
@Accessors(chain = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BalanceData {

    /**
     * Ключ - ID валюты, значение - сумма
     */
    @NotNull
    private Map<String, Integer> balanceMap = new HashMap<>();
    /**
     * Предметы, которые больше нельзя купить. Отмечаются
     * как "Куплено"
     */
    @NotNull
    private Set<String> purchasedItems = new HashSet<>();
    @NotNull
    private Map<String, Map<DonateItemMetadataKey, String>> itemsMetadataMap = new HashMap<>();

    public BalanceData(@NotNull Map<String, Integer> balanceMap) {
        this.balanceMap = balanceMap;
    }

    public int getBalance(String currencyKey) {
        if (currencyKey.equals("donate")) {
            return getBalance("crystals") + getBalance("coins");
        } else {
            return balanceMap.getOrDefault(currencyKey, 0);
        }
    }

    public BalanceData setBalance(@NotNull Map<String, Integer> balanceMap) {
        this.balanceMap = balanceMap;
        return this;
    }

    public BalanceData setBalance(@NotNull String currencyKey,
                                  @Range(from = 0, to = Integer.MAX_VALUE) int balance) {
        this.balanceMap.put(currencyKey, balance);
        return this;
    }

}
