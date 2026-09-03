package dev.matswuuu.wada.menu.donate.validator;

import dev.matswuuu.wada.menu.donate.annotation.DynamicPriceAmountsValid;
import dev.matswuuu.wada.menu.donate.data.amount.DropDownItemAmount;
import dev.matswuuu.wada.menu.donate.data.amount.InputItemAmount;
import dev.matswuuu.wada.menu.donate.data.amount.ItemAmount;
import dev.matswuuu.wada.menu.donate.data.item.DonateItemData;
import dev.matswuuu.wada.menu.donate.data.price.DynamicItemPrice;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class DynamicPriceAmountsValidator
        implements ConstraintValidator<DynamicPriceAmountsValid, DonateItemData> {

    @Override
    public boolean isValid(DonateItemData item, ConstraintValidatorContext context) {
        if (item == null || item.getPrice() == null || item.getAmount() == null
                || !(item.getPrice() instanceof DynamicItemPrice price)) {
            return true;
        }

        Set<Integer> possibleAmounts = possibleAmounts(item.getAmount());
        if (possibleAmounts.isEmpty()) {
            return true;
        }

        Map<String, Set<Integer>> missingAmounts = new LinkedHashMap<>();
        for (Map.Entry<String, Map<Integer, Integer>> entry : price.getPrice().entrySet()) {
            String currencyKey = entry.getKey();
            Map<Integer, Integer> currencyPrices = entry.getValue() == null ? Map.of() : entry.getValue();
            Set<Integer> missing = possibleAmounts.stream()
                    .filter(amount -> !currencyPrices.containsKey(amount))
                    .collect(Collectors.toCollection(HashSet::new));
            if (!missing.isEmpty()) {
                missingAmounts.put(currencyKey, missing);
            }
        }

        if (missingAmounts.isEmpty()) {
            return true;
        }

        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate(
                "Missing amount prices: %s".formatted(missingAmounts)).addConstraintViolation();
        return false;
    }

    private Set<Integer> possibleAmounts(ItemAmount amount) {
        if (amount instanceof DropDownItemAmount) {
            return new HashSet<>(((DropDownItemAmount) amount).getAmounts());
        }
        if (amount instanceof InputItemAmount input) {
            Set<Integer> amounts = new HashSet<>();
            for (int i = input.getMin(); i <= input.getMax(); i++) {
                amounts.add(i);
            }
            return amounts;
        }
        return Set.of();
    }

}
