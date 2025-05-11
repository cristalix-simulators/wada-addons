package dev.matswuuu.wada.menu.donate.data;

import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@Accessors(chain = true)
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@NoArgsConstructor
@AllArgsConstructor
public class BalanceData {

    /**
     * Ключ - ID валюты, значение - сумма
     */
    @NonNull
    Map<String, Integer> balanceMap = new HashMap<>();
    /**
     * Предметы, которые больше нельзя купить. Отмечаются
     * как "Куплено"
     */
    @NonNull
    Set<String> purchasedItems = new HashSet<>();

    public BalanceData(@NonNull Map<String, Integer> balanceMap) {
        this.balanceMap = balanceMap;
    }

    public int getBalance(String currencyKey) {
        if (currencyKey.equals("donate")) {
            return getBalance("crystals") + getBalance("coins");
        } else {
            return balanceMap.getOrDefault(currencyKey, 0);
        }
    }

    public BalanceData setBalance(Map<String, Integer> balanceMap) {
        this.balanceMap = balanceMap;
        return this;
    }

    public BalanceData setBalance(String currencyKey, int balance) {
        this.balanceMap.put(currencyKey, balance);
        return this;
    }

}
