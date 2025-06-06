package dev.matswuuu.wada.menu.donate.data;

import dev.matswuuu.wada.menu.donate.data.item.DonateItemData;
import dev.matswuuu.wada.menu.donate.data.item.SpecialItemData;
import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Accessors(chain = true)
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@NoArgsConstructor
public class DonateSettings {

    String title = "\uE215\uE216 Донат-магазин";
    List<Currency> currencies = new ArrayList<>();
    @NonNull
    List<BannerData> banners = new ArrayList<>();
    @NonNull
    List<DonateCategoryData> categories = new ArrayList<>();
    @NonNull
    List<SpecialItemData> special = new ArrayList<>();
    boolean promoCode;
    /**
     * Скидка от 0 до 1. Работает на предмете, если у
     * него не установлена ({@link DonateItemData#getDiscount()} == 0) своя скидка
     */
    double discount;

    public DonateSettings(String title, List<Currency> currencies, List<BannerData> banners, List<DonateCategoryData> categories, List<SpecialItemData> special, boolean promoCode, double discount) {
        this.title = title;
        this.currencies = currencies;
        this.banners = banners;
        this.categories = categories;
        this.special = special;
        this.promoCode = promoCode;
        this.discount = discount;
    }

    public DonateSettings() {
    }

    private void applyGlobalDiscount() {
        categories.stream()
                .flatMap(category -> category.getItems().stream())
                .filter(item -> item.getDiscount() == 0)
                .forEach(item -> item.setDiscount(discount));
    }

    public DonateSettings setCurrencies(List<Currency> currencies) {
        this.currencies = currencies;
        return this;
    }

    public DonateSettings setCurrencies(Currency... currencies) {
        return setCurrencies(Arrays.asList(currencies));
    }

    public DonateSettings setBanners(List<BannerData> banners) {
        this.banners = banners;
        return this;
    }

    public DonateSettings setBanners(BannerData... banners) {
        return setBanners(Arrays.asList(banners));
    }

    public DonateSettings setCategories(List<DonateCategoryData> categories) {
        this.categories = categories;
        applyGlobalDiscount();
        return this;
    }

    public DonateSettings setCategories(DonateCategoryData... categories) {
        return setCategories(Arrays.asList(categories));
    }

    public DonateSettings setSpecial(List<SpecialItemData> special) {
        this.special = special;
        return this;
    }

    public DonateSettings setSpecial(SpecialItemData... special) {
        return setSpecial(Arrays.asList(special));
    }

    public DonateSettings setDiscount(double discount) {
        this.discount = discount;
        applyGlobalDiscount();
        return this;
    }

}
