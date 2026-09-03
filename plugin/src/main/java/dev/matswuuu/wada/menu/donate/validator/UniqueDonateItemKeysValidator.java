package dev.matswuuu.wada.menu.donate.validator;

import dev.matswuuu.wada.menu.donate.annotation.UniqueDonateItemKeys;
import dev.matswuuu.wada.menu.donate.data.DonateSettings;
import dev.matswuuu.wada.menu.donate.data.item.DonateItemData;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class UniqueDonateItemKeysValidator
        implements ConstraintValidator<UniqueDonateItemKeys, DonateSettings> {

    @Override
    public boolean isValid(DonateSettings settings, ConstraintValidatorContext context) {
        if (settings == null) {
            return true;
        }

        Stream<DonateItemData> items = Stream.concat(
                settings.getCategories().stream().flatMap(category -> category.getItems().stream()),
                settings.getSpecial().stream()
        );
        List<String> duplicateKeys = items.map(DonateItemData::getKey)
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting())).entrySet().stream()
                .filter(entry -> entry.getValue() > 1)
                .map(Map.Entry::getKey)
                .toList();
        if (duplicateKeys.isEmpty()) {
            return true;
        }

        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate(
                "Duplicate item keys: %s".formatted(duplicateKeys)).addConstraintViolation();

        return false;
    }

}